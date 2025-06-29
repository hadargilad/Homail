const express = require('express');
const router = express.Router();

const blacklistController = require('../controllers/blacklist');

//POST api/blacklist
router.post('/', blacklistController.createBlacklistEntry);

//DELETE api/blacklist/:id

router.delete('/:id', blacklistController.deleteBlacklistEntry);

module.exports = router;