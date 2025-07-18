const {
  getAllLabels,
  labelExistsByName,
  getLabel,
  createLabel,
  patchLabel,
  deleteLabel
} = require('../services/labels');

exports.getAllLabels = async (req, res) => {
  const userId = req.user.id;
  if (!userId) {
    return res.status(401).json({ error: 'Unauthorized: invalid token payload' });
  }

  const all = await getAllLabels();
  const filtered = all.filter(l => String(l.userId) === String(userId));
  return res.status(200).json(filtered);
};

exports.getLabel = async (req, res) => {
  const userId = req.user.id;
  if (!userId) {
    return res.status(401).json({ error: 'Unauthorized: invalid token payload' });
  }

  const id = req.params.id;
  const label = await getLabel(id);
  if (!label || String(label.userId) !== String(userId)) {
    return res.status(404).json({ error: 'Label not found' });
  }

  res.status(200).json(label);
};

exports.createLabel = async (req, res) => {
  const userId = req.user.id;
  if (!userId) {
    return res.status(401).json({ error: 'Unauthorized: invalid token payload' });
  }

  const { name } = req.body;
  if (!name || !name.trim()) {
    return res.status(400).json({ error: 'Name is required' });
  }

  const exists = await labelExistsByName(name, userId);
  if (exists) {
    return res.status(409).json({ error: 'Label name already exists' });
  }

  const newLabel = await createLabel(name, userId);
  res.status(201).json(newLabel);
};

exports.patchLabel = async (req, res) => {
  const userId = req.user.id;
  if (!userId) {
    return res.status(401).json({ error: 'Unauthorized: invalid token payload' });
  }

  const id = req.params.id;
  const { name } = req.body;

  const label = await getLabel(id);
  if (!label || String(label.userId) !== String(userId)) {
    return res.status(404).json({ error: 'Label not found' });
  }

  if (name) {
    const nameExists = await labelExistsByName(name, userId);
    if (nameExists) {
      return res.status(409).json({ error: 'Label name already exists' });
    }
  }

  const updated = await patchLabel(id, name);
  if (!updated) {
    return res.status(404).json({ error: 'Label not found' });
  }

  res.status(200).json(updated);
};

exports.deleteLabel = async (req, res) => {
  const userId = req.user.id;
  if (!userId) {
    return res.status(401).json({ error: 'Unauthorized: invalid token payload' });
  }

  const id = req.params.id;
  const label = await getLabel(id);

  if (!label || String(label.userId) !== String(userId)) {
    return res.status(404).json({ error: 'Label not found' });
  }

  const success = await deleteLabel(id);
  return success
    ? res.status(204).end()
    : res.status(500).json({ error: 'Failed to delete label' });
};
