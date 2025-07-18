const User = require('../models/mongooseUser');

const getUser = async (id) => {
  return await User.findById(id).lean();
};

const getUserByEmail = async (email) => {
  return await User.findOne({ email: email.toLowerCase() }).lean();
};

const createUser = async ({ email, password, firstName, dateOfBirth, lastName = '', gender = 'Unspecified', phoneNumber = '', profilePicUrl = null }) => {
  const user = new User({ email, password, firstName, dateOfBirth, lastName, gender, phoneNumber, profilePicUrl });
  await user.save();
  console.log("✅ User saved to MongoDB:", user)
  return user.toObject(); 
};

const updateUser = async (id, updates) => {
  return await User.findByIdAndUpdate(id, updates, { new: true }).lean();
};

const deleteUser = async (id) => {
  const res = await User.findByIdAndDelete(id);
  return !!res;
};

const loginUser = async (email, password) => {
  return await User.findOne({ email: email.toLowerCase(), password }).lean();
};

module.exports = {
  getUser,
  getUserByEmail,
  createUser,
  updateUser,
  deleteUser,
  loginUser
};
