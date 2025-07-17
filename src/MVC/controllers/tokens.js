const jwt = require("jsonwebtoken");
const { loginUser } = require('../models/users');

const key = process.env.SECRET_KEY;

exports.loginUser = async (req, res) => {
  const { email, password } = req.body;

  if (!email) {
    return res.status(400).json({ error: 'Email is required' });
  }
  if (!password) {
    return res.status(400).json({ error: 'Password is required' });
  }
  
  try {
    const emailLower = email.toLowerCase();
    const user = await loginUser(emailLower, password);

    if (!user) {
      return res.status(401).json({ error: 'Email or password incorrect' });
    }

    const token = jwt.sign({ id: user._id, email: user.email }, key);
    return res.status(200).json({ token });
  } catch (err) {
    return res.status(500).json({ error: 'Server error' });
  }
};

exports.logoutUser = (req, res) => {
  return res.status(200).json({ Ok: true });
};
