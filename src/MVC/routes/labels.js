const express = require('express')
var router= express.Router()
const controller = require('../controllers/labels');
router.route('/')
    .get(controller.getAllLabels)
    .post(controller.createLabel)

router.route('/:id')
   .get(controller.getLabel)
   .patch(controller.patchLabel)
   .delete(controller.deleteLabel)
module.exports = router