const {
  getAllLabels,
  labelExistsByName,
  getLabel,
  createLabel,
  patchLabel,
  deleteLabel
} = require('../models/labels');

exports.getAllLabels = (req, res) => {
  const userId = req.user.id;
  if (!userId) {
  return res.status(401).json({ error: 'Unauthorized: invalid token payload' });
  }
  const all = getAllLabels();
  const filtered = all.filter(l => String(l.userId) === String(userId));
  return res.status(200).json(filtered);
  
};

exports.getLabel = (req, res) => {
  const userId = req.user.id;
  if (!userId) {
  return res.status(401).json({ error: 'Unauthorized: invalid token payload' });
  }
  const label = getLabel(parseInt(req.params.id));
  if (!label || String(label.userId) !== String(userId)) {
    return res.status(404).json({ error: 'Label not found' });
  }
  res.status(200).json(label);
};

exports.createLabel = (req, res) => {
  const userId = req.user.id;
  if (!userId) {
  return res.status(401).json({ error: 'Unauthorized: invalid token payload' });
  }

  const { name } = req.body;
  if (!name) {
    return res.status(400).json({ error: 'Name required' });
  }

  // Check if label with same name (case-insensitive) already exists
  if (labelExistsByName(name, parseInt(userId))) {
    return res.status(409).json({ error: 'Label name already exists' });
  }

  const newLabel = createLabel(name, userId);
  res.status(201).json(newLabel);
};


exports.patchLabel = (req, res) => {
  const userId = req.user.id;
  if (!userId) {
  return res.status(401).json({ error: 'Unauthorized: invalid token payload' });
  }

  const id = parseInt(req.params.id);
  const { name } = req.body;

  const label = getLabel(id);

  if(!label || label.userId !== userId) {
    return res.status(404).json({ error: 'Label not found' });
  }


  // Check if label with same name (case-insensitive) already exists
  if (name && labelExistsByName(name)) {
    return res.status(409).json({ error: 'Label name already exists' });
  }

  const updated = patchLabel(id, name);
  if (!updated) {
    return res.status(404).json({ error: 'Label not found' });
  }

  res.status(204).json(updated);
};


exports.deleteLabel = (req, res) => {
  const userId = req.user.id;
  if (!userId) {
  return res.status(401).json({ error: 'Unauthorized: invalid token payload' });
  }

  const id = parseInt(req.params.id);
  const label = getLabel(id);

  if(!label || label.userId !== userId) {
    return res.status(404).json({ error: 'Label not found' });
  }

  const success = deleteLabel(id);
  return success
    ? res.status(204).end()
    : res.status(500).json({ error: 'Failed to delete label' });
};