const {
  getAllLabels,
  labelExistsByName,
  getLabel,
  createLabel,
  patchLabel,
  deleteLabel
} = require('../models/labels');

exports.getAllLabels = async (req, res) => {
  const userId = req.user.id;
  if (!userId) return res.status(401).json({ error: 'Unauthorized: invalid token payload' });

  const all = await getAllLabels(userId);
  return res.status(200).json(all);
};

exports.getLabel = async (req, res) => {
  const userId = req.user.id;
  if (!userId) return res.status(401).json({ error: 'Unauthorized: invalid token payload' });

  const id = parseInt(req.params.id);
  const label = await getLabel(id, userId);
  if (!label) return res.status(404).json({ error: 'Label not found' });

  res.status(200).json(label);
};

exports.createLabel = async (req, res) => {
  const userId = req.user.id;
  if (!userId) return res.status(401).json({ error: 'Unauthorized: invalid token payload' });

  const { name } = req.body;
  if (!name) return res.status(400).json({ error: 'Name required' });

  try {
    const newLabel = await createLabel(name, userId);
    res.status(201).json(newLabel);
  } catch (err) {
    if (err.message.includes('exists')) {
      res.status(409).json({ error: err.message });
    } else {
      res.status(500).json({ error: err.message || 'Failed to create label' });
    }
  }
};

exports.patchLabel = async (req, res) => {
  const userId = req.user.id;
  if (!userId) return res.status(401).json({ error: 'Unauthorized: invalid token payload' });

  const id = parseInt(req.params.id);
  const { name } = req.body;

  const label = await getLabel(id, userId);
  if (!label) return res.status(404).json({ error: 'Label not found' });

  if (name) {
    const exists = await labelExistsByName(name, userId);
    if (exists) {
      return res.status(409).json({ error: 'Label name already exists' });
    }
  }

  const updated = await patchLabel(id, userId, name);
  if (!updated) return res.status(404).json({ error: 'Label not found' });

  res.status(200).json(updated);
};

exports.deleteLabel = async (req, res) => {
  const userId = req.user.id;
  if (!userId) return res.status(401).json({ error: 'Unauthorized: invalid token payload' });

  const id = parseInt(req.params.id);
  const label = await getLabel(id, userId);
  if (!label) return res.status(404).json({ error: 'Label not found' });

  const success = await deleteLabel(id, userId);
  if (success) return res.status(204).end();

  res.status(500).json({ error: 'Failed to delete label' });
};
