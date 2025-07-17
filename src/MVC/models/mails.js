const Message = require('../schemas/mailsSchema');
const User = require('../schemas/usersSchema');

// Get all messages
const getAllMessages = async () => {
    const messages = await Message.find().sort({ createdAt: -1 }).lean();

    return await Promise.all(messages.map(async (m) => {
        const senderUser = await User.findById(m.sender);
        return {
            ...m,
            senderEmail: senderUser?.email || ''
        };
    }));
};

// Get message by ID
const getMessageById = async (id) => {
    return await Message.findById(id).lean();
};

// Create a message
const createMessage = async ({ sender, senderName, recipients, subject, body, labels = {} }) => {
    const newMessage = new Message({
        sender,
        senderName,
        recipients,
        subject,
        body,
        labels
    });
    return await newMessage.save();
};

// Edit a message
const editMessage = async (id, updates) => {
    return await Message.findByIdAndUpdate(id, updates, { new: true });
};

// Search messages
const searchMessages = async (query) => {
    const lowerQuery = query.toLowerCase();

    const messages = await Message.find({
        $or: [
            { subject: { $regex: lowerQuery, $options: 'i' } },
            { body: { $regex: lowerQuery, $options: 'i' } },
            { senderName: { $regex: lowerQuery, $options: 'i' } }
        ]
    }).lean();

    const users = await User.find({}).lean();
    const userMap = {};
    users.forEach(user => userMap[user._id.toString()] = user.email.toLowerCase());

    return messages.filter(m => {
        if (m.sender.toString().includes(lowerQuery)) return true;

        const recipientEmails = m.recipients.map(id => userMap[id.toString()] || '');
        return recipientEmails.some(email => email.includes(lowerQuery));
    });
};

// Delete a message
const deleteMessage = async (id) => {
    const result = await Message.findByIdAndDelete(id);
    return result != null;
};

// Add a label to a message for a user
const addLabelToMessageForUser = async (messageId, userId, labelId) => {
    const message = await Message.findById(messageId);
    if (!message) return false;

    const userLabels = message.labels.get(userId.toString()) || [];

    if (!userLabels.includes(labelId)) {
        userLabels.push(labelId);
        message.labels.set(userId.toString(), userLabels);
        await message.save();
    }

    return true;
};

// Remove a label from a message for a user
const removeLabelFromMessageForUser = async (messageId, userId, labelId) => {
    const message = await Message.findById(messageId);
    if (!message) return false;

    const userLabels = message.labels.get(userId.toString());
    if (!userLabels) return false;

    const index = userLabels.indexOf(labelId);
    if (index === -1) return false;

    userLabels.splice(index, 1);
    message.labels.set(userId.toString(), userLabels);
    await message.save();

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
