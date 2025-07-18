const Label = require('../models/mongooseLabel');

const createLabel = async (name, userId) => {
  const newLabel = new Label({ name, userId });
  await newLabel.save();
  return newLabel.toObject();
};

const getAllLabels = async () => await Label.find().lean();

const getLabel = async (id) => await Label.findById(id).lean();

const patchLabel = async (id, newName) => {
  return await Label.findByIdAndUpdate(id, { name: newName }, { new: true }).lean();
};

const deleteLabel = async (id) => {
  const res = await Label.deleteOne({ _id: id });
  return res.deletedCount > 0;
};

const labelExistsByName = async (name, userId) => {
  const label = await Label.findOne({
    name: { $regex: new RegExp(`^${name}$`, 'i') },
    userId
  }).lean();
  return !!label;
};

const getLabelIdByNameForUser = async (userId, name) => {
  const label = await Label.findOne({
    name: { $regex: new RegExp(`^${name}$`, 'i') },
    userId
  }).lean();
  return label ? label._id.toString() : null;
};

const getAllLabelsByUser = async (userId) => {
  return await Label.find({ userId }).lean();
};

const getLabelById = async (id) => {
  return await Label.findById(id).lean();
};



module.exports = {
  getAllLabels,
  labelExistsByName,
  getLabel,
  createLabel,
  patchLabel,
  deleteLabel,
  getLabelIdByNameForUser,
  getAllLabelsByUser,
  getLabelById
};
