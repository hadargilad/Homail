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
  const draftLabelId = await getLabelIdByNameForUser(userId, 'Drafts');
  const message = await getMessageById(id);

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
  const id = req.params.id;
  const message = await getMessageById(id);

  const draftLabelId = await getLabelIdByNameForUser(userId, 'Drafts');
  const sentLabelId = await getLabelIdByNameForUser(userId, 'Sent');
  const inboxLabelId = await getLabelIdByNameForUser(userId, 'Inbox');
  const spamLabelId = await getLabelIdByNameForUser(userId, 'Spam');

  console.log("🔍 Checking draft access");
console.log("userId =", userId);
console.log("id =", id);
console.log("message =", message);
console.log("message.sender =", message?.sender);
console.log("draftLabelId =", draftLabelId);
console.log("labels[userId] =", message?.labels?.[userId]);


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


  const subject = message.subject || '';
  const body = message.body || '';
  const isClean = await checkUrlInBlacklistInText(subject + ' ' + body);

  
  message.labels[userId] = message.labels[userId].filter(l => l.toString() !== draftLabelId.toString());
  if (!message.labels[userId].includes(sentLabelId)) {
    message.labels[userId].push(sentLabelId);
  }

  message.recipients.forEach(rid => {
    if (!message.labels[rid]) message.labels[rid] = [];
    const labelToAdd = isClean ? inboxLabelId : spamLabelId;
    if (!message.labels[rid].includes(labelToAdd)) {
      message.labels[rid].push(labelToAdd);
    }
  });

  return res.status(204).end();
};

