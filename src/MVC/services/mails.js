const Mail = require('../models/mongooseMail');
const { getUser } = require('./users');

// get all messages sorted by date desc
const getAllMessages = async () => {
  const mails = await Mail.find().sort({ createdAt: -1 }).lean();
  return mails.map(m => ({
    ...m,
    senderEmail: '' 
  }));
};

const getMessageById = async (id) => await Mail.findById(id).lean();

const createMessage = async ({ sender, senderName, recipients, subject, body, labels }) => {
  const newMessage = new Mail({ sender, senderName, recipients, subject, body, labels });
  await newMessage.save();
  return newMessage.toObject();
};

const editMessage = async (id, updates) => {
  const mail = await Mail.findByIdAndUpdate(id, updates, { new: true }).lean();
  return mail;
};

const deleteMessage = async (id) => {
  const res = await Mail.deleteOne({ _id: id });
  return res.deletedCount > 0;
};

const addLabelToMessageForUser = async (messageId, userId, labelId) => {
  const mail = await Mail.findById(messageId);
  if (!mail) return false;

  const labels = mail.labels?.get(userId.toString()) || [];
  if (!labels.includes(labelId)) {
    labels.push(labelId);
    mail.labels.set(userId.toString(), labels);
    await mail.save();
  }

  return true;
};

const removeLabelFromMessageForUser = async (messageId, userId, labelId) => {
  const mail = await Mail.findById(messageId);
  if (!mail) return false;

  const labels = mail.labels?.get(userId.toString());
  if (!labels) return false;

  const newLabels = labels.filter(id => id.toString() !== labelId.toString());
  if (newLabels.length === labels.length) return false; 

  mail.labels.set(userId.toString(), newLabels);
  await mail.save();
  return true;
};


const searchMessages = async (query) => {
  const lowerQuery = query.toLowerCase();
  const mails = await Mail.find().lean();

  const result = [];
  for (const mail of mails) {
    const senderUser = await getUser(mail.sender);
    const senderEmail = senderUser?.email?.toLowerCase() || '';
    const senderName = mail.senderName?.toLowerCase() || '';
    const subject = mail.subject?.toLowerCase() || '';
    const body = mail.body?.toLowerCase() || '';

    if (
      subject.includes(lowerQuery) ||
      body.includes(lowerQuery) ||
      senderName.includes(lowerQuery) ||
      senderEmail.includes(lowerQuery)
    ) {
      result.push(mail);
      continue;
    }

    const match = await Promise.all(
      (mail.recipients || []).map(async id => {
        const user = await getUser(id);
        return user?.email?.toLowerCase().includes(lowerQuery);
      })
    );

    if (match.includes(true)) {
      result.push(mail);
    }
  }

  return result;
};



module.exports = {
  searchMessages,
  getAllMessages,
  getMessageById,
  createMessage,
  editMessage,
  deleteMessage,
  addLabelToMessageForUser,
  removeLabelFromMessageForUser
};