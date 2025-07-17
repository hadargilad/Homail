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

const { getUserByEmail, getUser } = require('../models/users');
const { checkUrlInBlacklistInText } = require('../utils/UrlChecker');
const { getLabelIdByNameForUser } = require('../models/labels');
const { addToBlacklist, removeFromBlacklist } = require('../models/blacklist');
const mongoose = require('mongoose');

// Get all messages (incoming + outgoing)
exports.getAllMessages = async (req, res) => {
  const userId = req.user.id;
  if (!userId) {
    return res.status(401).json({ error: 'Unauthorized: invalid token payload' });
  }

  
  const all = await getAllMessages();

  
  const userIdStr = userId.toString();


  const filtered = all.filter(m => {
    const senderIdStr = m.sender.toString();
    const recipientIdsStr = m.recipients.map(r => r.toString());
    return senderIdStr === userIdStr || recipientIdsStr.includes(userIdStr);
  });

  return res.status(200).json(filtered);
};

// Get specific message by ID
exports.getMessageById = async (req, res) => {
  const userId = req.user.id;
  if (!userId) {
    return res.status(401).json({ error: 'Unauthorized: invalid token payload' });
  }

  const id = req.params.id;
  if (!mongoose.Types.ObjectId.isValid(id)) {
    return res.status(400).json({ error: 'Invalid message ID' });
  }

  const message = await getMessageById(id);
  if (!message) {
    return res.status(404).json({ error: 'Message not found' });
  }

  const userIdStr = userId.toString();
  const senderIdStr = message.sender.toString();
  const recipientIdsStr = message.recipients.map(r => r.toString());

  if (senderIdStr !== userIdStr && !recipientIdsStr.includes(userIdStr)) {
    return res.status(404).json({ error: 'Message not found' });
  }

  return res.status(200).json(message);
};

// Create new message
exports.createMessage = async (req, res) => {
  const userId = req.user.id;
  if (!userId) {
    return res.status(401).json({ error: 'Unauthorized: invalid token payload' });
  }

  const { recipient, subject, body, saveAsDraft } = req.body;
  if (!recipient || !subject || !subject.trim()) {
    return res.status(400).json({ error: 'Recipient and subject are required and cannot be empty' });
  }

  const bodyText = typeof body === 'string' ? body : '';

  // parse recipients, convert emails to user IDs asynchronously
  const emailList = recipient.trim().split(/\s+/);

  // קבלת כל המשתמשים לפי מיילים במקביל
  const users = await Promise.all(emailList.map(email => getUserByEmail(email)));
  const invalid = [];
  const recipientIds = [];
  users.forEach((user, idx) => {
    if (!user) invalid.push(emailList[idx]);
    else recipientIds.push(user._id);
  });

  if (invalid.length) {
    return res.status(400).json({
      code: 'RECIPIENT_NOT_FOUND',
      message: `One or more of the recipients don't exist: ${invalid.join(', ')}`
    });
  }

  const senderUser = await getUser(userId);
  const senderName = `${senderUser.firstName} ${senderUser.lastName}`;

  const isClean = await checkUrlInBlacklistInText(subject + ' ' + bodyText);

  const labels = {};

  if (saveAsDraft) {
    labels[userId] = [6]; // Draft
  } else {
    labels[userId] = [5]; // Sent

    recipientIds.forEach(rid => {
      const ridStr = rid.toString();
      if (!labels[ridStr]) labels[ridStr] = [];
      labels[ridStr].push(isClean ? 1 : 8);

      if (ridStr === userId.toString() && !labels[userId].includes(isClean ? 1 : 8)) {
        labels[userId].push(isClean ? 1 : 8);
      }
    });
  }

  const newMessage = await createMessage({
    sender: userId,
    senderName,
    recipients: recipientIds,
    subject,
    body: bodyText,
    labels
  });

  return res.status(201).location(`/api/inbox/${newMessage._id}`).end();
};

// Edit message
exports.editMessage = async (req, res) => {
  const userId = req.user.id;
  if (!userId) {
    return res.status(401).json({ error: 'Unauthorized: invalid token payload' });
  }

  const id = req.params.id;
  if (!mongoose.Types.ObjectId.isValid(id)) {
    return res.status(400).json({ error: 'Invalid message ID' });
  }

  const message = await getMessageById(id);
  if (!message) {
    return res.status(404).json({ error: 'Message not found' });
  }

  if (message.sender.toString() !== userId.toString()) {
    return res.status(403).json({ error: 'Only sender can edit the message' });
  }

  const updates = {};

  if (req.body.recipients !== undefined) {
    const recipientEmails = req.body.recipients.trim().split(/\s+/).filter(e => e.length > 0);
    const users = await Promise.all(recipientEmails.map(email => getUserByEmail(email)));
    const recipientIds = users.filter(u => u).map(u => u._id);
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

  await editMessage(id, updates);
  return res.status(204).end();
};

// Search messages
exports.searchMessages = async (req, res) => {
  const userId = req.user.id;
  if (!userId) {
    return res.status(401).json({ error: 'Unauthorized: invalid token payload' });
  }

  const query = req.params.query;
  if (!query) {
    return res.status(400).json({ error: 'Missing search query' });
  }

  const allResults = await searchMessages(query);

  const userIdStr = userId.toString();

  const results = allResults.filter(m => {
    const senderIdStr = m.sender.toString();
    const recipientsStr = m.recipients.map(r => r.toString());
    return senderIdStr === userIdStr || recipientsStr.includes(userIdStr);
  });

  return res.status(200).json(results);
};

// Delete message
exports.deleteMessage = async (req, res) => {
  const userId = req.user.id;
  if (!userId) {
    return res.status(401).json({ error: 'Unauthorized: invalid token payload' });
  }

  const id = req.params.id;
  if (!mongoose.Types.ObjectId.isValid(id)) {
    return res.status(400).json({ error: 'Invalid message ID' });
  }

  const message = await getMessageById(id);
  if (!message || message.sender.toString() !== userId.toString()) {
    return res.status(404).json({ error: 'Message not found' });
  }

  const success = await deleteMessage(id);
  if (success) return res.status(204).end();
  return res.status(500).json({ error: 'Failed to delete message' });
};

// Add label
exports.addLabel = async (req, res) => {
  const userId = req.user.id;
  if (!userId) {
    return res.status(401).json({ error: 'Unauthorized: invalid token payload' });
  }

  const messageId = req.params.id;
  if (!mongoose.Types.ObjectId.isValid(messageId)) {
    return res.status(400).json({ error: 'Invalid message ID' });
  }

  const { labelId } = req.body;
  if (typeof labelId !== 'number') {
    return res.status(400).json({ error: 'labelId must be a number' });
  }

  const message = await getMessageById(messageId);
  if (!message) {
    return res.status(404).json({ error: 'Message not found' });
  }

  if (labelId === 8 || labelId === 7) {
    if (message.labels && message.labels[userId]) {
      message.labels[userId] = message.labels[userId].filter(lid => lid !== 1);
    }
  }

  if (labelId === 8) {
    const urlRegex = /\b((?:https?:\/\/)?(?:www\.)?(?:[A-Za-z0-9-]+\.)+[A-Za-z]{2,}(?::\d{1,5})?(?:\/[^\s]*)?)\b/gi;
    const text = (message.subject || '') + ' ' + (message.body || '');
    const urls = text.match(urlRegex) || [];
    urls.forEach(url => addToBlacklist(url));
  }

  const success = await addLabelToMessageForUser(messageId, userId, labelId);
  if (!success) {
    return res.status(404).json({ error: 'Message not found' });
  }

  return res.status(204).end();
};

// Remove label
exports.removeLabel = async (req, res) => {
  const userId = req.user.id;
  if (!userId) {
    return res.status(401).json({ error: 'Unauthorized: invalid token payload' });
  }

  const messageId = req.params.id;
  if (!mongoose.Types.ObjectId.isValid(messageId)) {
    return res.status(400).json({ error: 'Invalid message ID' });
  }

  const { labelId } = req.body;
  if (typeof labelId !== 'number') {
    return res.status(400).json({ error: 'labelId must be a number' });
  }

  const message = await getMessageById(messageId);
  if (!message) {
    return res.status(404).json({ error: 'Message not found' });
  }

  if (labelId === 8) {
    const urlRegex = /\b((?:https?:\/\/)?(?:www\.)?(?:[A-Za-z0-9-]+\.)+[A-Za-z]{2,}(?::\d{1,5})?(?:\/[^\s]*)?)\b/gi;
    const text = (message.subject || '') + ' ' + (message.body || '');
    const urls = text.match(urlRegex) || [];
    urls.forEach(url => removeFromBlacklist(url));
  }

  const success = await removeLabelFromMessageForUser(messageId, userId, labelId);
  if (!success) {
    return res.status(404).json({ error: 'Message not found or label not present' });
  }

  return res.status(204).end();
};

// Get messages by label per user
exports.getMessagesByLabel = async (req, res) => {
  const userId = req.user.id;
  if (!userId) {
    return res.status(401).json({ error: 'Unauthorized: invalid token payload' });
  }

  const labelName = req.params.labelName;
  if (!labelName) {
    return res.status(400).json({ error: 'Missing label name' });
  }

  const labelId = await getLabelIdByNameForUser(userId, labelName);
  if (!labelId) {
    return res.status(404).json({ error: `Label '${labelName}' not found for user` });
  }

  try {
    const filtered = await getMessagesByLabel(userId, labelId);
    return res.status(200).json(filtered);
  } catch (err) {
    console.error(err);
    return res.status(500).json({ error: 'Server error' });
  }
};
