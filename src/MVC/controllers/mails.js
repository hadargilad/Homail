const {
  getAllMessages,
  getMessageById,
  createMessage,
  editMessage,
  deleteMessage,
  searchMessages,
  addLabelToMessageForUser,
  removeLabelFromMessageForUser
} = require('../models/mails');

const { getUserByEmail ,getUser} = require('../models/users');
const { checkUrlInBlacklistInText } = require('../utils/UrlChecker'); // import the utils function
const { getLabelIdByNameForUser } = require('../models/labels');
const { addToBlacklist, removeFromBlacklist } = require('../models/blacklist');


// Get all messages (incoming + outgoing)
exports.getAllMessages = (req, res) => {
const userId = req.user.id; //recive user id from jwt
  if (!userId) {
  return res.status(401).json({ error: 'Unauthorized: invalid token payload' });
}
  const all = getAllMessages();
  const filtered = all.filter(m => m.sender === userId || m.recipients.includes(userId));
  return res.status(200).json(filtered);
};

// Get specific message by ID
exports.getMessageById = (req, res) => {
  const userId = req.user.id; //recive user id from jwt
  if (!userId) {
  return res.status(401).json({ error: 'Unauthorized: invalid token payload' });
}
  const id = parseInt(req.params.id);
  const message = getMessageById(id);

  if (!message || (message.sender !== userId && !message.recipients.includes(userId))) {
    return res.status(404).json({ error: 'Message not found' });
  }
  return res.status(200).json(message);
};

exports.createMessage = async (req, res) => {
  const userId = req.user.id; // receive user id from JWT
  if (!userId) {
    return res.status(401).json({ error: 'Unauthorized: invalid token payload' });
  }

  const { recipient, subject, body, saveAsDraft } = req.body;

  // Validate required fields
  if (!recipient || !subject || !subject.trim()) {
    return res.status(400).json({ error: 'Recipient and subject are required and cannot be empty' });
  }

  const bodyText = typeof body === 'string' ? body : '';

  // Parse recipient string and convert emails to user IDs (ignoring invalid ones)
  const emailList = recipient.trim().split(/\s+/); // Split by spaces
  const invalid = emailList.filter(email => !getUserByEmail(email));
  if (invalid.length) {
    return res.status(400).json({
      code: 'RECIPIENT_NOT_FOUND',
      message: `One or more of the recipients don't exist: ${invalid.join(', ')}`
    });
  }
  // all valid → map to IDs
  const recipientIds = emailList.map(email => getUserByEmail(email).id);

  const senderUser = getUser(userId);
  const senderName = `${senderUser.firstName} ${senderUser.lastName}`;

  // Check for blacklisted URLs in subject and body
  const isClean = await checkUrlInBlacklistInText(subject + ' ' + bodyText);

  const labels = {};

  if (saveAsDraft) {
    labels[userId] = [6]; // Draft
  } else {
    // Add Sent label to sender
    labels[userId] = [5];

    recipientIds.forEach(rid => {
      if (!labels[rid]) labels[rid] = [];

      // Add Inbox or Spam label
      labels[rid].push(isClean ? 1 : 8);

      // If user sent message to themselves, keep both labels
      if (rid === userId && !labels[userId].includes(isClean ? 1 : 8)) {
        labels[userId].push(isClean ? 1 : 8);
      }
    });
  }

  const newMessage = createMessage({
    sender: userId,
    senderName,
    recipients: recipientIds,
    subject,
    body: bodyText,
    labels
  });

  return res.status(201).location(`/api/inbox/${newMessage.id}`).end();
};
exports.editMessage = async (req, res) => {
  const userId = req.user.id;
  if (!userId) {
    return res.status(401).json({ error: 'Unauthorized: invalid token payload' });
  }

  const id = parseInt(req.params.id);
  const message = getMessageById(id);

  if (!message || message.sender !== userId) {
    return res.status(404).json({ error: 'Only sender can edit the message' });
  }

  const updates = {};

  if (req.body.recipients !== undefined) {
    const recipientEmails = req.body.recipients.trim().split(/\s+/).filter(e => e.length > 0);

    const recipientIds = recipientEmails
      .map(email => getUserByEmail(email))
      .filter(user => user) // רק נמענים קיימים
      .map(user => user.id);

    updates.recipients = recipientIds;
  }

  if (req.body.subject !== undefined) {
    if (!req.body.subject.trim()) {
      return res.status(400).json({ error: 'Subject cannot be empty' });
    }
    updates.subject = req.body.subject;
  }

  if (req.body.body !== undefined && typeof req.body.body === 'string') {
    updates.body = req.body.body;
  }

  const updated = editMessage(id, updates);
  return res.status(204).end();
};

exports.searchMessages = (req, res) => {
  const userId = req.user.id; //recive user id from jwt
  if (!userId) {
  return res.status(401).json({ error: 'Unauthorized: invalid token payload' });
}

  const query = req.params.query;
  if (!query) {
    // Return error if query is missing
    return res.status(400).json({ error: 'Missing search query' });
  }

  const allResults = searchMessages(query);
  // Filter results to include only messages where user is sender or a recipient
  const results = allResults.filter(
    (m) => m.sender === userId || m.recipients.includes(userId)
  );
  return res.status(200).json(results);
};


// Delete message
exports.deleteMessage = (req, res) => {
  const userId = req.user.id; //recive user id from jwt
  if (!userId) {
  return res.status(401).json({ error: 'Unauthorized: invalid token payload' });
}
  const id = parseInt(req.params.id);
  const message = getMessageById(id);

  if (!message || message.sender !== userId) {
    return res.status(404).json({ error: 'Message not found' });
  }

  const success = deleteMessage(id);
  return success
    ? res.status(204).end()
    : res.status(500).json({ error: 'Failed to delete message' });
};

//add label per message and user
exports.addLabel = (req, res) => {
  
  const userId = req.user.id; //recive user id from jwt
  if (!userId) {
  return res.status(401).json({ error: 'Unauthorized: invalid token payload' });
 }

  const messageId = parseInt(req.params.id);
  const { labelId } = req.body;
  const message = getMessageById(messageId);

  if (typeof labelId !== 'number') {
    return res.status(400).json({ error: 'labelId must be a number' });
  }

  if (labelId === 8 || labelId === 7) {
    if (message && message.labels && message.labels[userId]) {
      message.labels[userId] = message.labels[userId].filter(lid => lid !== 1);
    }
  }

  if (labelId === 8) {
    const urlRegex = /\b((?:https?:\/\/)?(?:www\.)?(?:[A-Za-z0-9-]+\.)+[A-Za-z]{2,}(?::\d{1,5})?(?:\/[^\s]*)?)\b/gi;
    const text = (message.subject || '') + ' ' + (message.body || '');
    const urls = text.match(urlRegex) || [];
    urls.forEach(url => addToBlacklist(url));
  }

  const success = addLabelToMessageForUser(messageId, userId, labelId);
  if (!success) {
    return res.status(404).json({ error: 'Message not found' });
  }

  return res.status(204).end();
};

exports.removeLabel = (req, res) => {
  const userId = req.user.id;
  if (!userId) {
    return res.status(401).json({ error: 'Unauthorized: invalid token payload' });
  }

  const messageId = parseInt(req.params.id);
  const { labelId } = req.body;
  const message = getMessageById(messageId);

  if (typeof labelId !== 'number') {
    return res.status(400).json({ error: 'labelId must be a number' });
  }

    if (labelId === 8) {
    const urlRegex = /\b((?:https?:\/\/)?(?:www\.)?(?:[A-Za-z0-9-]+\.)+[A-Za-z]{2,}(?::\d{1,5})?(?:\/[^\s]*)?)\b/gi;
    const text = (message.subject || '') + ' ' + (message.body || '');
    const urls = text.match(urlRegex) || [];
    urls.forEach(url => removeFromBlacklist(url));
  }
  const success = removeLabelFromMessageForUser(messageId, userId, labelId);
  if (!success) {
    return res.status(404).json({ error: 'Message not found or label not present' });
  }

  return res.status(204).end();
};

//get messages by label per user
exports.getMessagesByLabel = (req, res) => {
  const userId = req.user.id; //recive user id from jwt
  if (!userId) {
  return res.status(401).json({ error: 'Unauthorized: invalid token payload' });
  }
  const labelName = req.params.labelName;

  if (!userId || !labelName) {
    return res.status(400).json({ error: 'Missing label name or user ID' });
  }

  const labelId = getLabelIdByNameForUser(userId, labelName);
  if (!labelId) {
    return res.status(404).json({ error: `Label '${labelName}' not found for user` });
  }

  const all = getAllMessages();
  const filtered = all.filter(m =>
    (m.labels?.[String(userId)] ?? []).includes(labelId)
  );

  return res.status(200).json(filtered);
};