const express = require('express');
const router = express.Router();
const authenticateJWT = require('../middlewares/auth');
const draftsController = require('../controllers/drafts');

router.use(authenticateJWT);

router.get('/', draftsController.getAllDrafts);
router.get('/:id', draftsController.getDraftById);
router.put('/:id', draftsController.updateDraft);
router.put('/:id/send', draftsController.sendDraft);


module.exports = router;
