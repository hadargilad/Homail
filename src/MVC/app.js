const express = require('express');
const app = express();
const path = require('path');

const authenticateJWT = require('./middlewares/auth');
const mongoose = require('mongoose');
const mongoUri = process.env.MONGO_URI || 'mongodb://localhost:27017/homail';
mongoose.connect(mongoUri)
  .then(() => console.log('MongoDB connected'))
  .catch(err => console.error('MongoDB connection error:', err));

app.use(express.json({ limit: '10mb' }));

app.use('/uploads', express.static(path.join(__dirname, 'public/uploads')));

const usersRoutes = require('./routes/users');
app.use('/api/users', usersRoutes);

const tokensRoutes = require('./routes/tokens');
app.use('/api/tokens', tokensRoutes);

const blacklistRoutes = require('./routes/blacklist');
app.use('/api/blacklist', blacklistRoutes);

const labelsRoutes = require('./routes/labels');
app.use('/api/labels', authenticateJWT, labelsRoutes);

const mailsRoutes = require('./routes/mails'); 
app.use('/api/mails', authenticateJWT, mailsRoutes);  

const draftsRoutes = require('./routes/drafts');
app.use('/api/drafts', authenticateJWT, draftsRoutes);


// Static files (Frontend)
app.use(express.static(path.join(__dirname, 'public')));
app.get(/^\/(?!api).*/, (req, res) => {
  res.sendFile(path.join(__dirname, 'public', 'index.html'));
});

app.listen(3000);
