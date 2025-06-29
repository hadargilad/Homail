let idCounter = 0;
const messages = [];
const { getUser } = require('../models/users');


//get all messages
const getAllMessages = () => {
  return messages
    .slice()
    .sort((a, b) => b.createdAt - a.createdAt)
    .map((m) => {
      const senderUser = getUser(m.sender);
      return {
        ...m,
        senderEmail: senderUser?.email || '',
      };
    });
};

const getMessageById = (id) => messages.find(m => m.id === id);

const createMessage = ({ sender, senderName, recipients, subject, body, labels }) => {
    const newMessage = {
        id: ++idCounter,
        sender,
        senderName,
        recipients,
        subject,
        body,
        createdAt: new Date(),
        labels
    };
    messages.push(newMessage);
    return newMessage;
};

const editMessage = (id, updates) => {
    const message = messages.find(m => m.id === id); 
    if (!message) return null;

    if (updates.subject !== undefined) message.subject = updates.subject;
if (updates.body !== undefined) message.body = updates.body;
if (updates.recipients !== undefined) message.recipients = updates.recipients;

    return message;
};

const searchMessages = (query) => {
  const lowerQuery = query.toLowerCase();
  return messages.filter(m => {
    if (m.subject.toLowerCase().includes(lowerQuery)) return true;
    if (m.body.toLowerCase().includes(lowerQuery)) return true;
    if (m.sender.toString().includes(lowerQuery)) return true;
    if (m.senderName.toString().includes(lowerQuery)) return true;

    const recipientEmails = m.recipients
      .map(id => {
        const user = getUser(id);
        return user ? user.email.toLowerCase() : '';
      });
    
    return recipientEmails.some(email => email.includes(lowerQuery));
  });
};

const deleteMessage = (id) => {
    const index = messages.findIndex(m => m.id === id);
    if (index !== -1) {
        messages.splice(index, 1);
        return true;
    }
    return false;
};

//add a label to message per user
const addLabelToMessageForUser = (messageId, userId, labelId) => {
    const message = getMessageById(messageId);
    if (!message) return false;

    if (!message.labels[userId]) {
        message.labels[userId] = [];
    }

    if (!message.labels[userId].includes(labelId)) {
        message.labels[userId].push(labelId);
    }

    return true;
};

// remove a label from message per user
const removeLabelFromMessageForUser = (messageId, userId, labelId) => {
    const message = getMessageById(messageId);
    if (!message) return false;

    if (!message.labels[userId]) {
        return false;
    }

    const index = message.labels[userId].indexOf(labelId);
    if (index === -1) {
        // the message isnt labeled at this label
        return false;
    }

    // removing a label from message
    message.labels[userId].splice(index, 1);

    return true;
};

module.exports = {
    getAllMessages,
    getMessageById,
    createMessage,
    editMessage,
    deleteMessage,
    searchMessages,
    addLabelToMessageForUser,
    removeLabelFromMessageForUser
};
