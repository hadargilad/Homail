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

  const emailLower = email.toLowerCase();

  const user = await loginUser(emailLower, password); // כאן הוספנו await
  if (!user) {
    return res.status(401).json({ error: 'Email or password incorrect' });
  }

  const token = jwt.sign({ id: user._id, email: user.email }, key); // user._id ולא user.id
  return res.status(200).json({ token });
};

exports.logoutUser = (req, res) => {
  return res.status(200).json({ Ok: true });
};
