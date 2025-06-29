const path = require('path');
const fs = require('fs');
const DEFAULT_LABELS = ["Inbox", "Starred", "For further treatment", "Important", "Sent","Drafts","Trash", "Spam"];
const { createLabel } = require('../models/labels');
const jwt = require('jsonwebtoken');
const multer = require('multer');
const { createMessage } = require('../models/mails'); 


const key = process.env.SECRET_KEY;


const {
  getUser,
  getUserByEmail,
  createUser,
  updateUser,
  deleteUser,
} = require('../models/users');


exports.getUser = (req, res) => {
  const id = parseInt(req.params.id);
  const user = getUser(id);

  if (!user) {
    return res.status(404).json({ error: 'User not found' });
  }

  res.status(200).json(user);
};

exports.createUser = (req, res) => {
  let { email, password, firstName, dateOfBirth, lastName, gender, phoneNumber } = req.body;

  if (!email || !password || !firstName || !dateOfBirth) {
    return res.status(400).json({ error: 'Missing required fields' });
  }

  const existingUser = getUserByEmail(email);
  if (existingUser) {
    return res.status(409).json({ error: 'Email already in use' });
  }

  let profilePicUrl = null;
  if (req.file) {
    profilePicUrl = `/uploads/profile-pics/${req.file.filename}`;
  }

  const formatName = (name) => {
  if (!name) return '';
  return name.charAt(0).toUpperCase() + name.slice(1).toLowerCase();
  };

  const firstNameFormatted = formatName(firstName);
  const lastNameFormatted = formatName(lastName);
  email = email.toLowerCase();

  const newUser = createUser({
    email,
    password,
    firstName: firstNameFormatted,
    dateOfBirth,
    lastName: lastNameFormatted,
    gender,
    phoneNumber,
    profilePicUrl
  });

  DEFAULT_LABELS.forEach(labelName => {
    createLabel(labelName, newUser.id);
  });

  const welcomeMessage = createMessage({
  sender: 0, 
  senderName: "Homail Team",
  recipients: [newUser.id], 
  subject: `Welcome!`,
  body: `Hello ${firstNameFormatted},

Welcome to Homail – we’re thrilled to have you with us!

Your new email address is ${newUser.email}.

Homail is built to give you a clean, efficient, and secure way to manage your emails. From powerful label organization to a distraction-free interface, everything is designed to help you stay focused and in control of your inbox.

Whether you're sending important messages, sorting through conversations, or just keeping in touch, we’re here to make the experience smooth and intuitive.

If you have any questions, feedback, or need support at any point, our team is always happy to help.

Thanks for joining us — we’re excited to be part of your digital day-to-day.

Warm regards,
The Homail Team
  `,
  labels: {
    [newUser.id]: [1] 
  }
});

  const token = jwt.sign({ id: newUser.id, email: newUser.email }, key);
  return res.status(201).json({ token });

};


exports.updateUser = (req, res) => {
  const userId = req.user.id;
  if (!userId) {
  return res.status(401).json({ error: 'Unauthorized: invalid token payload' });
  }

  const id = parseInt(req.params.id);
  const updates = {};

  ['firstName', 'lastName', 'password', 'phoneNumber', 'profilePicUrl'].forEach(field => {
    if (req.body[field] !== undefined) {
        updates[field] = req.body[field];
    }
  });
  
  const updated = updateUser(id, updates);
  if (!updated) {
    return res.status(404).json({ error: 'User not found' });
  }

  return res.status(200).json(updated);

};

exports.deleteUser = (req, res) => {
  const userId = req.user.id;
  if (!userId) {
  return res.status(401).json({ error: 'Unauthorized: invalid token payload' });
  }

  const id = parseInt(req.params.id);
  const success = deleteUser(id);

  if (!success) {
    return res.status(404).json({error: 'User not found'});
  }

  return res.status(204).end();

};

exports.updateProfilePic = (req, res) => {
  const userId = req.user.id;
  if (!userId) {
  return res.status(401).json({ error: 'Unauthorized: invalid token payload' });
  }

  const id = parseInt(req.params.id);
  const user = getUser(id);

  if (!req.body.profilePicBase64) {
    return res.status(400).json({error: 'Missing profilePicBase64 in body'});
  }
    
  //if the user has a profile pic and wants to update to another one, delete the old pic
  if (user.profilePicUrl) {
    const oldPath = path.join(__dirname, '../public', user.profilePicUrl);
    if (fs.existsSync(oldPath)) {
      fs.unlinkSync(oldPath);
    }
  }

  const matches = req.body.profilePicBase64.match(/^data:(.+);base64,(.+)$/);
  if (!matches) {
    return res.status(400).json({error: "Invalid profilePicBase64 format"});
  }

  const mimeType = matches[1]; //image type such as jpg, png etc..
  const base64Data = matches[2];
  const buffer = Buffer.from(base64Data, 'base64');

  //save image type
  let ext = '';
  if (mimeType === 'image/png') {
    ext = 'png'; }
  else if (mimeType === 'image/jpeg' || mimeType === 'image/jpg') {
    ext = 'jpg'; }
  else if (mimeType === 'image/gif') {
    ext = 'gif'; }
  else {
    return res.status(400).json({ error: 'Unsupported image MIME type.' });
  }

  //make sure the profile-pics folder exists
  const uploadsDir = path.join(__dirname, '../public/uploads/profile-pics');
  fs.mkdirSync(uploadsDir, {recursive: true});

  //create a unigue name for the profile pic
  const fileName = `user-${Date.now()}.${ext}`;
  const filepath = path.join(uploadsDir, fileName);
  fs.writeFileSync(filepath, buffer);

  const profilePicUrl = `/uploads/profile-pics/${fileName}`;
  const updatedUser = updateUser(id, { profilePicUrl });

  return res.status(200).json(updatedUser);
}

const storage = multer.diskStorage({
  destination: function (req, file, cb) {
    const uploadPath = path.join(__dirname, '../public/uploads/profile-pics');
    fs.mkdirSync(uploadPath, { recursive: true });
    cb(null, uploadPath);
  },
  filename: function (req, file, cb) {
    const ext = path.extname(file.originalname);
    const filename = `user-${Date.now()}${ext}`;
    cb(null, filename);
  }
});

const upload = multer({ 
  storage,
  fileFilter: function (req, file, cb) {
    if (!file.mimetype.startsWith('image/')) {
      return cb(new Error('Only image files are allowed'), false);
    }
    cb(null, true);
  }
});


exports.uploadProfilePic = upload.single('profilePic');
