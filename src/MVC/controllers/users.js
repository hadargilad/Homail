const path = require('path');
const fs = require('fs');
const DEFAULT_LABELS = ["Inbox", "Starred", "For further treatment", "Important", "Sent","Drafts","Trash", "Spam"];
const { createLabel,
  getAllLabelsByUser,
 } = require('../services/labels');
const jwt = require('jsonwebtoken');
const multer = require('multer');
const { createMessage } = require('../services/mails'); 

const key = process.env.SECRET_KEY;

const {
  getUser,
  getUserByEmail,
  createUser,
  updateUser,
  deleteUser,
} = require('../services/users');

exports.getUser = async (req, res) => {
  const id = req.params.id;
  const user = await getUser(id);
  if (!user) {
    return res.status(404).json({ error: 'User not found' });
  }
  res.status(200).json(user);
};

exports.createUser = async (req, res) => {
  let { email, password, firstName, dateOfBirth, lastName, gender, phoneNumber } = req.body;
  if (!email || !password || !firstName || !dateOfBirth) {
    return res.status(400).json({ error: 'Missing required fields' });
  }
  const existingUser = await getUserByEmail(email);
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
  const newUser = await createUser({
    email,
    password,
    firstName: firstNameFormatted,
    dateOfBirth,
    lastName: lastNameFormatted,
    gender,
    phoneNumber,
    profilePicUrl
  });

  const userLabels = {};
for (const labelName of DEFAULT_LABELS) {
  const label = await createLabel(labelName, newUser.id);
  userLabels[labelName] = label._id;
}
 let systemUser = await getUserByEmail('system@homail.com');
let systemLabels = {};

if (!systemUser) {
  systemUser = await createUser({
    email: 'system@homail.com',
    password: 'System123!',
    firstName: 'System',
    lastName: 'Bot',
    dateOfBirth: '2000-01-01',
    gender: 'Other'
  });

  for (const labelName of DEFAULT_LABELS) {
    const label = await createLabel(labelName, systemUser.id);
    systemLabels[labelName] = label._id;
  }
} else {
  const labels = await getAllLabelsByUser(systemUser.id);
  labels.forEach(label => {
    systemLabels[label.name] = label._id;
  });


}
if (!systemUser || (!systemUser._id && !systemUser.id)) {
  return res.status(500).json({ error: 'System user not initialized properly' });
}

  await createMessage({
  sender: systemUser._id, 
  senderName: "Homail Team",
  recipients: [newUser._id], 
  subject: `Welcome!`,
  body: `Hello ${firstNameFormatted},\n\nWelcome to Homail – we’re thrilled to have you with us!\n\nYour new email address is ${newUser.email}.\n
  Homail is built to give you a clean, efficient, and secure way to manage your emails. From powerful label organization to a distraction-free interface, everything is designed to help you stay focused and in control of your inbox.

Whether you're sending important messages, sorting through conversations, or just keeping in touch, we’re here to make the experience smooth and intuitive.

If you have any questions, feedback, or need support at any point, our team is always happy to help.

Thanks for joining us — we’re excited to be part of your digital day-to-day.

Warm regards,
The Homail Team.`,
  labels: {
  [newUser._id]: [userLabels["Inbox"]],
  [systemUser._id]: [systemLabels["Sent"]]
}
});

  const token = jwt.sign({ id: newUser._id, email: newUser.email }, key);
  return res.status(201).json({ token });
};

exports.updateUser = async (req, res) => {
  const userId = req.user.id;
  if (!userId) {
    return res.status(401).json({ error: 'Unauthorized: invalid token payload' });
  }
  const id = req.params.id;
  const updates = {};
  ['firstName', 'lastName', 'password', 'phoneNumber', 'profilePicUrl'].forEach(field => {
    if (req.body[field] !== undefined) {
      updates[field] = req.body[field];
    }
  });
  const updated = await updateUser(id, updates);
  if (!updated) {
    return res.status(404).json({ error: 'User not found' });
  }
  return res.status(200).json(updated);
};

exports.deleteUser = async (req, res) => {
  const userId = req.user.id;
  if (!userId) {
    return res.status(401).json({ error: 'Unauthorized: invalid token payload' });
  }
  const id = req.params.id;
  const success = await deleteUser(id);
  if (!success) {
    return res.status(404).json({ error: 'User not found' });
  }
  return res.status(204).end();
};

exports.updateProfilePic = async (req, res) => {
  const userId = req.user.id;
  if (!userId) {
    return res.status(401).json({ error: 'Unauthorized: invalid token payload' });
  }
  const id = req.params.id;
  const user = await getUser(id);
  if (!req.body.profilePicBase64) {
    return res.status(400).json({ error: 'Missing profilePicBase64 in body' });
  }
  if (user.profilePicUrl) {
    const oldPath = path.join(__dirname, '../public', user.profilePicUrl);
    if (fs.existsSync(oldPath)) {
      fs.unlinkSync(oldPath);
    }
  }
  const matches = req.body.profilePicBase64.match(/^data:(.+);base64,(.+)$/);
  if (!matches) {
    return res.status(400).json({ error: 'Invalid profilePicBase64 format' });
  }
  const mimeType = matches[1];
  const base64Data = matches[2];
  const buffer = Buffer.from(base64Data, 'base64');
  let ext = '';
  if (mimeType === 'image/png') ext = 'png';
  else if (mimeType === 'image/jpeg' || mimeType === 'image/jpg') ext = 'jpg';
  else if (mimeType === 'image/gif') ext = 'gif';
  else return res.status(400).json({ error: 'Unsupported image MIME type.' });

  const uploadsDir = path.join(__dirname, '../public/uploads/profile-pics');
  fs.mkdirSync(uploadsDir, { recursive: true });

  const fileName = `user-${Date.now()}.${ext}`;
  const filepath = path.join(uploadsDir, fileName);
  fs.writeFileSync(filepath, buffer);

  const profilePicUrl = `/uploads/profile-pics/${fileName}`;
  const updatedUser = await updateUser(id, { profilePicUrl });
  return res.status(200).json(updatedUser);
};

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