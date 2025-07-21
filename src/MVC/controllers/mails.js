const { Types } = require('mongoose');
const {
  getAllMessages,
  getMessageById,
  createMessage,
  editMessage,
  deleteMessage,
  searchMessages,
  addLabelToMessageForUser,
  removeLabelFromMessageForUser
} = require('../services/mails');

const { getUserByEmail, getUser } = require('../services/users');
const { checkUrlInBlacklistInText } = require('../utils/UrlChecker');
const { getLabelIdByNameForUser, getLabel } = require('../services/labels');
const { addToBlacklist, removeFromBlacklist } = require('../services/blacklist');

exports.getAllMessages = async (req, res) => {
  const userId = req.user.id;
  if (!userId) return res.status(401).json({ error: 'Unauthorized' });

  const all = await getAllMessages();
  const filtered = all.filter(m =>
    m.sender.toString() === userId ||
    m.recipients.map(r => r.toString()).includes(userId)
  );
  return res.status(200).json(filtered);
};

exports.getMessageById = async (req, res) => {
  const userId = req.user.id;
  const id = req.params.id;

  if (!userId) return res.status(401).json({ error: 'Unauthorized' });

  const message = await getMessageById(id);
  if (!message || (
    message.sender.toString() !== userId &&
    !message.recipients.map(r => r.toString()).includes(userId)
  )) {
    return res.status(404).json({ error: 'Message not found' });
  }

  return res.status(200).json(message);
};

exports.createMessage = async (req, res) => {
  const userId = req.user.id;
  if (!userId) return res.status(401).json({ error: 'Unauthorized' });

  const { recipient, subject, body, saveAsDraft } = req.body;
  if (!recipient || !subject || !subject.trim()) {
    return res.status(400).json({ error: 'Recipient and subject are required' });
  }

  const bodyText = typeof body === 'string' ? body : '';
  const emailList = recipient.trim().split(/\s+/);
  const users = await Promise.all(emailList.map(email => getUserByEmail(email)));
  const invalidEmails = users
    .map((user, i) => ({ user, email: emailList[i] }))
    .filter(({ user }) => !user)
    .map(({ email }) => email);

  if (invalidEmails.length) {
    return res.status(400).json({
      code: 'RECIPIENT_NOT_FOUND',
      message: `Invalid recipients: ${invalidEmails.join(', ')}`
    });
  }

  const recipientIds = users.map(u => u._id);
  const sender = await getUser(userId);
  const senderName = `${sender.firstName} ${sender.lastName}`;
  const isClean = await checkUrlInBlacklistInText(subject + ' ' + bodyText);

  const labels = {};
  if (saveAsDraft) {
    const draftId = await getLabelIdByNameForUser(userId, 'Drafts');
    labels[userId] = [draftId];
  } else {
    const sentId = await getLabelIdByNameForUser(userId, 'Sent');
    labels[userId] = [sentId];

    const inboxOrSpam = isClean ? 'Inbox' : 'Spam';
    for (const rid of recipientIds) {
      const lid = await getLabelIdByNameForUser(rid, inboxOrSpam);
      if (!labels[rid]) labels[rid] = [];
      labels[rid].push(lid);
      if (rid.toString() === userId && !labels[userId].includes(lid)) {
        labels[userId].push(lid);
      }
    }
  }

  const message = await createMessage({
    sender: userId,
    senderName,
    recipients: recipientIds,
    subject,
    body: bodyText,
    labels
  });

  return res.status(201).location(`/api/inbox/${message._id}`).end();
};

exports.editMessage = async (req, res) => {
  const userId = req.user.id;
  if (!userId) return res.status(401).json({ error: 'Unauthorized' });

  const message = await getMessageById(req.params.id);
  if (!message || message.sender.toString() !== userId) {
    return res.status(404).json({ error: 'Message not found or permission denied' });
  }

  const updates = {};
  if (req.body.recipients) {
    const emails = req.body.recipients.trim().split(/\s+/);
    const users = await Promise.all(emails.map(getUserByEmail));
    updates.recipients = users.filter(Boolean).map(u => u._id);
  }

  if (req.body.subject !== undefined) {
    if (!req.body.subject.trim()) return res.status(400).json({ error: 'Empty subject' });
    updates.subject = req.body.subject;
  }

  if (typeof req.body.body === 'string') updates.body = req.body.body;

  await editMessage(req.params.id, updates);
  return res.status(204).end();
};

exports.deleteMessage = async (req, res) => {
  const userId = req.user.id;
  if (!userId) return res.status(401).json({ error: 'Unauthorized' });

  const message = await getMessageById(req.params.id);
  if (!message || message.sender.toString() !== userId) {
    return res.status(404).json({ error: 'Message not found' });
  }

  const success = await deleteMessage(req.params.id);
  return success ? res.status(204).end() : res.status(500).json({ error: 'Deletion failed' });
};

exports.addLabel = async (req, res) => {
  const userId = req.user.id;
  let { labelId, labelName } = req.body;
  const messageId = req.params.id;

  if (!labelId && labelName) {
    labelId = await getLabelIdByNameForUser(userId, labelName);
    if (!labelId) return res.status(404).json({ error: 'Label not found by name' });
  }

  if (!Types.ObjectId.isValid(labelId)) return res.status(400).json({ error: 'Invalid labelId' });

  const label = await getLabel(labelId);
  if (!label || label.userId.toString() !== userId) {
    return res.status(404).json({ error: 'Label not found for user' });
  }

  const message = await getMessageById(messageId);
  if (!message) return res.status(404).json({ error: 'Message not found' });

  const userLabels = message.labels?.[userId]?.map(id => id.toString()) || [];
  if ((label.name === 'Spam' || label.name === 'Trash') && userLabels.length > 0) {
    const inboxId = await getLabelIdByNameForUser(userId, 'Inbox');
    message.labels[userId] = userLabels.filter(id => id !== inboxId.toString());
  }

  if (label.name === 'Trash') {

    for (const existingLabel of userLabels) {
      await removeLabelFromMessageForUser(messageId, userId, existingLabel);
    }
  }

  if (label.name === 'Spam') {

    for (const existingLabel of userLabels) {
      await removeLabelFromMessageForUser(messageId, userId, existingLabel);
    }

   
    const urlRegex = /\b((?:https?:\/\/)?(?:www\.)?(?:[A-Za-z0-9-]+\.)+[A-Za-z]{2,}(?::\d{1,5})?(?:\/[^\s]*)?)\b/gi;
const text = (message.subject || '') + ' ' + (message.body || '');
const urls = text.match(urlRegex) || [];


    for (const url of urls) {
      try {
        await addToBlacklist(url);
      } catch (err) {
        console.error('Failed to add to blacklist:', url, err.message);
      }
    }


    const success = await addLabelToMessageForUser(messageId, userId, labelId);
    if (!success) return res.status(500).json({ error: 'Failed to add label' });

    return res.status(204).end();
  }

  const success = await addLabelToMessageForUser(messageId, userId, labelId);
  if (!success) return res.status(500).json({ error: 'Failed to add label' });

  return res.status(204).end();
};


exports.removeLabel = async (req, res) => {
  const userId = req.user.id;
  const { labelId } = req.body;
  const messageId = req.params.id;

  if (!Types.ObjectId.isValid(labelId)) return res.status(400).json({ error: 'Invalid labelId' });

  const message = await getMessageById(messageId);
  if (!message) return res.status(404).json({ error: 'Message not found' });

  const label = await getLabel(labelId);
  if (!label || label.userId.toString() !== userId) {
    return res.status(404).json({ error: 'Label not found for user' });
  }

  if (label.name === 'Spam') {
    const urlRegex = /\b((?:https?:\/\/)?(?:www\.)?(?:[A-Za-z0-9-]+\.)+[A-Za-z]{2,}(?::\d{1,5})?(?:\/[^\s]*)?)\b/gi;
    const text = (message.subject || '') + ' ' + (message.body || '');
    const urls = text.match(urlRegex) || [];
    for (const url of urls) {
      try {
        await removeFromBlacklist(url);
      } catch (err) {
        console.error('Failed to remove from blacklist:', url, err.message);
      }
    }
  }

  const success = await removeLabelFromMessageForUser(messageId, userId, labelId);
  return success
    ? res.status(204).end()
    : res.status(404).json({ error: 'Label not present on message' });
};

exports.searchMessages = async (req, res) => {
  const userId = req.user.id;
  const query = req.params.query;
  if (!userId || !query) return res.status(400).json({ error: 'Invalid search' });

  const all = await searchMessages(query);
  const filtered = all.filter(m =>
    m.sender.toString() === userId ||
    m.recipients.map(r => r.toString()).includes(userId)
  );
  return res.status(200).json(filtered);
};

exports.getMessagesByLabel = async (req, res) => {
  const userId = req.user.id;
  const labelName = req.params.labelName;

  if (!userId || !labelName) return res.status(400).json({ error: 'Missing label/user' });

  const labelId = await getLabelIdByNameForUser(userId, labelName);
  if (!labelId) return res.status(404).json({ error: `Label '${labelName}' not found` });

  const all = await getAllMessages();
  const filtered = all.filter(
    m => (m.labels?.[userId] ?? []).map(id => id.toString()).includes(labelId.toString())
  );
  return res.status(200).json(filtered);
};
