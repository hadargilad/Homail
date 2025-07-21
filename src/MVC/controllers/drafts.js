const { getMessageById, editMessage, getAllMessages } = require('../services/mails');
const { checkUrlInBlacklistInText } = require('../utils/UrlChecker');
const { getUserByEmail, getUser } = require('../services/users');
const { getLabelIdByNameForUser } = require('../services/labels');




exports.getAllDrafts = async (req, res) => {
  const userId = req.user.id;
  const draftLabelId = await getLabelIdByNameForUser(userId, 'Drafts');
  const drafts = getAllMessages().filter(
    m => m.sender === userId && (m.labels?.[userId] || []).some(id => id.toString() === draftLabelId.toString())
  );
  return res.status(200).json(drafts);
};


exports.getDraftById = async (req, res) => {
  const userId = req.user.id;
  const id = req.params.id;
  const draftLabelId = await getLabelIdByNameForUser(userId, 'Drafts');
  const message = getMessageById(id);

  if (!message || message.sender !== userId || !(message.labels?.[userId] || []).some(l => l.toString() === draftLabelId.toString())) {
    return res.status(404).json({ error: 'Draft not found' });
  }

  return res.status(200).json(message);
};

exports.updateDraft = async (req, res) => {
  const userId = req.user.id;
  const id = req.params.id;

    console.log('📨 updateDraft called');
  console.log('🔍 req.params.id =', id);
  console.log('🔍 req.body =', req.body);

  const draftLabelId = await getLabelIdByNameForUser(userId, 'Drafts');
  const message = await getMessageById(id);
  
  console.log('📦 getMessageById result =', message);

  if (!message) {
    console.log("❌ message not found");
    return res.status(404).json({ error: 'Draft not found (no message)' });
  }

  if (message.sender?.toString() !== userId.toString()) {
    console.log("❌ sender mismatch");
    console.log("message.sender =", message.sender?.toString());
    console.log("userId =", userId.toString());
    return res.status(404).json({ error: 'Draft not found (wrong sender)' });
  }

  if (!message.labels?.[userId]) {
    console.log("❌ labels missing for user");
    console.log("message.labels =", message.labels);
    console.log("userId =", userId);
    return res.status(404).json({ error: 'Draft not found (no labels for user)' });
  }

  const labelList = message.labels[userId].map(l => l.toString());
  const draftLabelStr = draftLabelId?.toString();

  if (!labelList.includes(draftLabelStr)) {
    console.log("❌ draft label not found");
    console.log("labels[userId] =", labelList);
    console.log("expected draftLabelId =", draftLabelStr);
    return res.status(404).json({ error: 'Draft not found (not marked as draft)' });
  }

  const { subject, body, recipients } = req.body;
  let updatedRecipients = message.recipients;

  if (recipients !== undefined) {
    const emails = recipients.trim().split(/\s+/);
    const users = await Promise.all(emails.map(email => getUserByEmail(email)));

    const invalid = users
      .map((user, i) => ({ user, email: emails[i] }))
      .filter(({ user }) => !user)
      .map(({ email }) => email);

    if (invalid.length) {
      return res.status(400).json({
        code: 'RECIPIENT_NOT_FOUND',
        message: `One or more of the recipients don't exist: ${invalid.join(', ')}`
      });
    }

    updatedRecipients = users.map(u => u._id);
  }

  if (subject !== undefined && !subject.trim()) {
    return res.status(400).json({ error: 'Subject cannot be empty' });
  }

  const textToCheck = (subject ?? message.subject) + ' ' + (body ?? message.body);
  const isClean = await checkUrlInBlacklistInText(textToCheck);
  if (!isClean) {
    return res.status(400).json({ error: 'Draft contains blacklisted URL(s)' });
  }

  const updated = await editMessage(id, {
    subject: subject ?? message.subject,
    body: body ?? message.body,
    recipients: updatedRecipients
  });

  return updated
    ? res.status(204).end()
    : res.status(500).json({ error: 'Failed to update draft' });
};

exports.sendDraft = async (req, res) => {
  const userId = req.user.id;
  const id = req.params.id;

  console.log("📨 sendDraft called");
  console.log("🔍 req.params.id =", id);
  console.log("🔍 req.user.id =", userId);

  const message = await getMessageById(id);
  console.log("📬 message =", message);

  const draftLabelId = await getLabelIdByNameForUser(userId, 'Drafts');
  const sentLabelId = await getLabelIdByNameForUser(userId, 'Sent');
  const inboxLabelId = await getLabelIdByNameForUser(userId, 'Inbox');
  const spamLabelId = await getLabelIdByNameForUser(userId, 'Spam');

  if (!message) return res.status(404).json({ error: 'Draft not found (no message)' });
  if (message.sender?.toString() !== userId.toString()) return res.status(404).json({ error: 'Draft not found (wrong sender)' });

  const userLabels = message.labels.get(userId.toString());
  if (!userLabels) return res.status(404).json({ error: 'Draft not found (no labels for user)' });

  const labelList = userLabels.map(l => l.toString());
  const draftLabelStr = draftLabelId?.toString();
  if (!labelList.includes(draftLabelStr)) return res.status(404).json({ error: 'Draft not found (not marked as draft)' });

  const subject = message.subject || '';
  const body = message.body || '';
  const isClean = await checkUrlInBlacklistInText(subject + ' ' + body);

  // שליחת הטיוטה: הסרת Draft והוספת Sent
  const updatedUserLabels = userLabels.filter(l => l.toString() !== draftLabelStr);
  if (!updatedUserLabels.some(l => l.toString() === sentLabelId.toString())) {
    updatedUserLabels.push(sentLabelId);
  }
  message.labels.set(userId.toString(), updatedUserLabels);

  // הוספת Inbox או Spam לכל נמען
  for (const rid of message.recipients) {
    const labelToAdd = isClean ? inboxLabelId : spamLabelId;
    const recipientLabels = message.labels.get(rid.toString()) || [];

    if (!recipientLabels.some(l => l.toString() === labelToAdd.toString())) {
      recipientLabels.push(labelToAdd);
      message.labels.set(rid.toString(), recipientLabels);
    }
  }

  // שמירת העדכונים
  await editMessage(message._id, { labels: message.labels });

  return res.status(204).end();
};


