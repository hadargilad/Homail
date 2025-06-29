let idCounter = 8;
const FIXED_LABEL_IDS = {
  "inbox": 1,
  "starred": 2,
  "for further treatment": 3,
  "important": 4,
  "sent": 5,
  "drafts": 6,
  "trash": 7,
  "spam":8
};

const labels = []

const getAllLabels = () => labels

const getLabel = (id) => labels.find(a => a.id === id)

const createLabel = (name, userId) => {
  const lowerName = name.toLowerCase();
  const fixedId = FIXED_LABEL_IDS[lowerName] ?? null;

  const id = fixedId !== null ? fixedId : ++idCounter;
  const newLabel = { id, name, userId };

  labels.push(newLabel);

  if (fixedId === null) {
    idCounter = Math.max(idCounter, id); 
  }

  return newLabel;
}

const labelExistsByName = (name, userId) => {
  return labels.some(
    (label) =>
      label.userId === userId &&
      label.name.toLowerCase() === name.toLowerCase()
  );
};

function deleteLabel(id) {
  const index = labels.findIndex(label => label.id === id);
  if (index !== -1) {
    labels.splice(index, 1); // remove 1 item at that index
    return true;
  }
  return false; // not found
}

function patchLabel(id, newName) {
  const index = labels.findIndex(label => label.id === id);
  if (index !== -1) {
    labels[index].name = newName;
    return labels[index];
  }
  return null; 
}

const getLabelIdByNameForUser = (userId, name) => {
  const lower = name.toLowerCase();
  const label = labels.find(l =>
    String(l.userId) === String(userId) && l.name.toLowerCase() === lower
  );
  return label ? label.id : null;
};

module.exports = {
  getAllLabels,
  labelExistsByName,
  getLabel,
  createLabel,
  patchLabel,
  deleteLabel,
  getLabelIdByNameForUser
};