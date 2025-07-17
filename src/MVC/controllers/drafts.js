const { getMessageById, editMessage, getAllMessages } = require('../models/mails');
const { checkUrlInBlacklistInText } = require('../utils/UrlChecker');
const { getUserByEmail } = require('../models/users');

const DRAFT_LABEL = 6;

exports.getAllDrafts = async (req, res) => {
  const userId = req.user.id;

  if (!userId) {
    return res.status(401).json({ error: 'Unauthorized: invalid token payload' });
  }


  const allMessages = await getAllMessages();
  const drafts = allMessages.filter(
    m => String(m.sender) === String(userId) && (m.labels?.[String(userId)] ?? []).includes(DRAFT_LABEL)
  );

  return res.status(200).json(drafts);
};

exports.getDraftById = async (req, res) => {
  const userId = req.user.id;
  const id = req.params.id; 

  if (!userId) {
    return res.status(401).json({ error: 'Unauthorized: invalid token payload' });
  }

  const message = await getMessageById(id);

  if (
    !message ||
    String(message.sender) !== String(userId) ||
    !(message.labels?.[String(userId)] ?? []).includes(DRAFT_LABEL)
  ) {
    return res.status(404).json({ error: 'Draft not found' });
  }

  return res.status(200).json(message);
};

exports.updateDraft = async (req, res) => {
  const userId = req.user.id;
  const id = req.params.id;

  if (!userId) {
    return res.status(401).json({ error: 'Unauthorized: invalid token payload' });
  }

  const message = await getMessageById(id);

  if (
    !message ||
    String(message.sender) !== String(userId) ||
    !(message.labels?.[String(userId)] ?? []).includes(DRAFT_LABEL)
  ) {
    return res.status(404).json({ error: 'Draft not found' });
  }

  const { subject, body, recipients } = req.body;

  let updatedRecipients = message.recipients;

  if (recipients !== undefined) {
    const emails = recipients.trim().split(/\s+/);

    
    const invalid = [];
    const recipientIds = [];

    for (const email of emails) {
      const user = await getUserByEmail(email);
      if (!user) invalid.push(email);
      else recipientIds.push(user._id);
    }

    if (invalid.length) {
      return res.status(400).json({
        code: 'RECIPIENT_NOT_FOUND',
        message: `One or more of the recipients don't exist: ${invalid.join(', ')}`,
      });
    }

    updatedRecipients = recipientIds;
  }

  if (subject !== undefined && !subject.trim()) {
    return res.status(400).json({ error: 'Subject cannot be empty' });
  }

  const textToCheck = (subject ?? message.subject) + ' ' + (body ?? message.body);
  const isClean = await checkUrlInBlacklistInText(textToCheck);

  if (!isClean) {
    return res.status(400).json({ error: 'Draft contains blacklisted URL(s)' });
  }

  const updates = { subject, body, recipients: updatedRecipients };

  const updated = await editMessage(id, updates);

  return updated ? res.status(204).end() : res.status(500).json({ error: 'Failed to update draft' });
};

exports.sendDraft = async (req, res) => {
  const userId = req.user.id;
  const id = req.params.id;

  if (!userId) {
    return res.status(401).json({ error: 'Unauthorized: invalid token payload' });
  }

  const message = await getMessageById(id);

  if (
    !message ||
    String(message.sender) !== String(userId) ||
    !(message.labels?.[String(userId)] ?? []).includes(DRAFT_LABEL)
  ) {
    return res.status(404).json({ error: 'Draft not found' });
  }

  const subject = message.subject || '';
  const body = message.body || '';
  const isClean = await checkUrlInBlacklistInText(subject + ' ' + body);

  
  let userLabels = message.labels.get(String(userId)) || [];
  userLabels = userLabels.filter(l => l !== DRAFT_LABEL);
  if (!userLabels.includes(5)) userLabels.push(5);
  message.labels.set(String(userId), userLabels);

  
  for (const rid of message.recipients) {
    let recipientLabels = message.labels.get(String(rid)) || [];
    if (!recipientLabels.includes(isClean ? 1 : 8)) {
      recipientLabels.push(isClean ? 1 : 8);
    }
    message.labels.set(String(rid), recipientLabels);
  }

  await message.save();

  return res.status(204).end();
};
