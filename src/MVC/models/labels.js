const { Label, FIXED_LABEL_IDS } = require('../schemas/labelsSchema');

async function getAllLabels(userId) {
  return await Label.find({ userId }).lean();
}

async function getLabel(id, userId) {
  return await Label.findOne({ id, userId }).lean();
}

async function createLabel(name, userId) {
  const lowerName = name.toLowerCase();
  const fixedId = FIXED_LABEL_IDS[lowerName] ?? null;

  let id;

  if (fixedId !== null) {
    id = fixedId;
    const exists = await Label.findOne({ id, userId });
    if (exists) return exists.toObject();
  } else {
    const maxLabel = await Label.find({ userId }).sort({ id: -1 }).limit(1);
    const currentMax = maxLabel.length > 0 ? maxLabel[0].id : 8;
    id = currentMax + 1;
  }

  const existsByName = await labelExistsByName(name, userId);
  if (existsByName) {
    throw new Error('Label with this name already exists for the user');
  }

  const newLabel = new Label({ id, name, userId });
  await newLabel.save();

  return newLabel.toObject();
}

async function labelExistsByName(name, userId) {
  return await Label.exists({
    userId,
    name: { $regex: new RegExp(`^${name}$`, 'i') }
  });
}

async function deleteLabel(id, userId) {
  const result = await Label.deleteOne({ id, userId });
  return result.deletedCount > 0;
}

async function patchLabel(id, userId, newName) {
  const label = await Label.findOne({ id, userId });
  if (!label) return null;

  label.name = newName;
  await label.save();
  return label.toObject();
}

async function getLabelIdByNameForUser(userId, name) {
  const label = await Label.findOne({
    userId,
    name: { $regex: new RegExp(`^${name}$`, 'i') }
  });
  return label ? label.id : null;
}

module.exports = {
  getAllLabels,
  labelExistsByName,
  getLabel,
  createLabel,
  patchLabel,
  deleteLabel,
  getLabelIdByNameForUser
};
