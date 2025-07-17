const User = require('../models/User');

const getUser = async (id) => {
  return await User.findById(id);
}

const getUserByEmail = async (email) => {
  return await User.findOne({ email: email.toLowerCase() });
}

const createUser = async ({ email, password, firstName, dateOfBirth, lastName = '', gender = 'Unspecified', phoneNumber = '', profilePicUrl = null }) => {
  const newUser = new User({ email, password, firstName, dateOfBirth, lastName, gender, phoneNumber, profilePicUrl });
  return await newUser.save();
}

const updateUser = async (id, updates) => {
  return await User.findByIdAndUpdate(id, updates, { new: true });
}

const deleteUser = async (id) => {
  const result = await User.findByIdAndDelete(id);
  return result != null;
}

const loginUser = async (email, password) => {
  return await User.findOne({ email: email.toLowerCase(), password });
}

module.exports = {
  getUser,
  getUserByEmail,
  createUser,
  updateUser,
  deleteUser,
  loginUser
};
