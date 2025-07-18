const express = require('express');
const router = express.Router();
const jwt = require('jsonwebtoken');
const { loginUser } = require('../services/users');

router.post('/', async (req, res) => {
  const { email, password } = req.body;

const user = await loginUser(email, password);
if (!user) {
  return res.status(401).json({ error: 'Invalid email or password' });
}

  const token = jwt.sign({ id: user._id, email: user.email }, process.env.SECRET_KEY);

  return res.status(200).json({ token });
});

router.post('/logout', (req, res) => {
  res.status(200).json({ message: 'Logged out' });
});

module.exports = router;
