const { addToBlacklist, removeFromBlacklist } = require('../services/blacklist');

exports.createBlacklistEntry = async (req, res) => {
    try {
        const {url} = req.body;
        if (!url) {
            return res.status(400).json({ error: 'Missing field: url'});
        }

        const result = await addToBlacklist(url);

        return res.status(201).json({ id: result.id, url: result.url });
    }
    catch (err) {
        if (err.message.startsWith('BloomError')) {
        return res.status(500).json({ error: 'Bloom server error' });
        }
        return res.status(500).json({ error: 'Internal server error' });
    }
};

exports.deleteBlacklistEntry = async (req, res) => {
try {
    const id = parseInt(req.params.id, 10);
    if (Number.isNaN(id)) {
      return res.status(400).json({ error: 'Invalid ID' });
    }
    await removeFromBlacklist(id);
    return res.status(204).end();
  } catch (err) {
    if (err.code === 'NotFound' || err.code === 'BloomNotFound') {
      return res.status(404).json({ error: 'Blacklist entry not found' });
    }
    return res.status(500).json({ error: 'Internal server error' });
  }
};
