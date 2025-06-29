const { getMessageById, editMessage, getAllMessages } = require('../models/mails');
const { checkUrlInBlacklistInText } = require('../utils/UrlChecker');
const { getUserByEmail, getUser } = require('../models/users');

const DRAFT_LABEL = 6;

exports.getAllDrafts = (req, res) => {
  const userId = req.user.id;
  const drafts = getAllMessages().filter(
    m => m.sender === userId && (m.labels?.[userId] || []).includes(DRAFT_LABEL)
  );
  return res.status(200).json(drafts);
};

exports.getDraftById = (req, res) => {
  const userId = req.user.id;
  const id = parseInt(req.params.id);
  const message = getMessageById(id);

  if (!message || message.sender !== userId || !(message.labels?.[userId] || []).includes(DRAFT_LABEL)) {
    return res.status(404).json({ error: 'Draft not found' });
  }

  return res.status(200).json(message);
};

exports.updateDraft = async (req, res) => {
  const userId = req.user.id;
  const id = parseInt(req.params.id);
  const message = getMessageById(id);

  if (!message || message.sender !== userId || !(message.labels?.[userId] || []).includes(DRAFT_LABEL)) {
    return res.status(404).json({ error: 'Draft not found' });
  }

  const { subject, body, recipients } = req.body;

  let updatedRecipients = message.recipients;

  if (recipients !== undefined) {
    const emails = recipients.trim().split(/\s+/);
    // detect any invalid emails
    const invalid = emails.filter(email => !getUserByEmail(email));
    if (invalid.length) {
      return res.status(400).json({
        code: 'RECIPIENT_NOT_FOUND',
        message: `One or more of the recipients don't exist: ${invalid.join(', ')}`
      });
    }

    updatedRecipients = emails.map(email => getUserByEmail(email).id);
   }

  if (subject !== undefined && !subject.trim()) {
    return res.status(400).json({ error: 'Subject cannot be empty' });
  }

  const textToCheck = (subject ?? message.subject) + ' ' + (body ?? message.body);
  const isClean = await checkUrlInBlacklistInText(textToCheck);
  if (!isClean) {
    return res.status(400).json({ error: 'Draft contains blacklisted URL(s)' });
  }

  const updated = editMessage(id, { subject, body, recipients: updatedRecipients });
  return updated ? res.status(204).end() : res.status(500).json({ error: 'Failed to update draft' });
};

exports.sendDraft = async (req, res) => {
  const userId = req.user.id;
  const id = parseInt(req.params.id);
  const message = getMessageById(id);

  if (!message || message.sender !== userId || !(message.labels?.[userId] || []).includes(DRAFT_LABEL)) {
    return res.status(404).json({ error: 'Draft not found' });
  }

  const subject = message.subject || '';
  const body = message.body || '';
  const isClean = await checkUrlInBlacklistInText(subject + ' ' + body);

  // Remove label 6 (draft), add 5 (sent)
  message.labels[userId] = message.labels[userId].filter(l => l !== DRAFT_LABEL);
  if (!message.labels[userId].includes(5)) message.labels[userId].push(5); // Sent

  // Add inbox or spam label to each recipient
  message.recipients.forEach(rid => {
    if (!message.labels[rid]) message.labels[rid] = [];
    if (!message.labels[rid].includes(isClean ? 1 : 8)) {
      message.labels[rid].push(isClean ? 1 : 8); // Inbox or Spam
    }
  });

  return res.status(204).end();
};
