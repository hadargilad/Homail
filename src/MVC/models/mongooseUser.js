const mongoose = require('mongoose');

const userSchema = new mongoose.Schema({
  email: { type: String, required: true, unique: true, lowercase: true },
  password: { type: String, required: true },
  firstName: { type: String, required: true },
  lastName: String,
  dateOfBirth: { type: String, required: true },
  gender: { type: String, default: 'Unspecified' },
  phoneNumber: String,
  profilePicUrl: String,
}, {
  timestamps: true,
  toObject: { virtuals: true },
  toJSON: { virtuals: true }
});


userSchema.virtual('id').get(function () {
  return this._id.toString();
});

const User = mongoose.model('User', userSchema);
module.exports = User;
