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

  // חיפוש בטקסטים ישירים: subject, body, senderName
  const mails = await Mail.find({
    $or: [
      { subject: { $regex: lowerQuery, $options: 'i' } },
      { body: { $regex: lowerQuery, $options: 'i' } },
      { senderName: { $regex: lowerQuery, $options: 'i' } },
    ]
  }).lean();

  // חיפוש לפי אימייל השולח או אימייל נמען (דורש שאילתות עזר)
  const filteredMails = [];
  for (const mail of mails) {
    const senderUser = await getUser(mail.sender);
    const senderEmail = senderUser?.email?.toLowerCase() || '';

    if (senderEmail.includes(lowerQuery)) {
      filteredMails.push(mail);
      continue;
    }

    const match = await Promise.all(
      (mail.recipients || []).map(async (id) => {
        const recipientUser = await getUser(id);
        const email = recipientUser?.email?.toLowerCase() || '';
        return email.includes(lowerQuery);
      })
    );

    if (match.includes(true)) {
      filteredMails.push(mail);
    }
  }

  return filteredMails;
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