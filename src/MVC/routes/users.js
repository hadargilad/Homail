const express = require('express');
const router = express.Router();
const authenticateJWT = require('../middlewares/auth');
const controller = require('../controllers/users');

// Password validation regex
const passwordRegex = /^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d]{8,16}$/;

// --- SIGNUP route (no auth) ---
router.post(
  '/',
  controller.uploadProfilePic, // multer for file upload
  (req, res, next) => {
    const { password } = req.body;
    if (!passwordRegex.test(password)) {
      return res.status(400).json({
        error: 'Password must be 8-16 long and include at least one English letter and one digit.'
      });
    }
    next();
  },
  controller.createUser
);

// --- Routes that require auth ---
router.use('/:id', authenticateJWT);

// Password validation on PATCH
router.patch('/:id', (req, res, next) => {
  if (req.body.password !== undefined) {
    const { password } = req.body;
    if (!passwordRegex.test(password)) {
      return res.status(400).json({
        error: 'Password must be 8-16 long and include at least one English letter and one digit.'
      });
    }
  }
  next();
}, controller.updateUser);

router.get('/:id', controller.getUser);
router.delete('/:id', controller.deleteUser);

router.post('/:id/profile-pic', (req, res, next) => {
  if (!req.body.profilePicBase64) {
    return res.status(400).json({ error: 'Missing profilePicBase64 in body' });
  }
  next();
}, controller.updateProfilePic);

module.exports = router;
