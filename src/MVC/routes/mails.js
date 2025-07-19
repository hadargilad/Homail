const express = require('express');
const router = express.Router();
const controller = require('../controllers/mails');
const { checkUrlInBlacklistInText } = require('../utils/UrlChecker');

// GET all messages for a user (both sent and received)
router.get('/', controller.getAllMessages);

// GET messages matching a search query in any field
router.get('/search/:query', controller.searchMessages);

//GET all messages for user under his label
router.get('/label/:labelName', controller.getMessagesByLabel);

// GET a specific message by ID
router.get('/:id', controller.getMessageById);



// POST a new message
router.post('/', controller.createMessage);

// POST a new label per message 
router.post('/:id/labels', controller.addLabel);

// DELETE to remove a label from message 
router.delete('/:id/labels', controller.removeLabel);

// PATCH to update an existing message
router.patch('/:id', controller.editMessage);

// DELETE a message
router.delete('/:id', controller.deleteMessage);

module.exports = router;
