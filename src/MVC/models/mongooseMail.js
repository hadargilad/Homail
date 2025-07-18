const mongoose = require('mongoose');
const Schema = mongoose.Schema;

const mailSchema = new Schema({
  sender: { type: Schema.Types.ObjectId, ref: 'User', required: true },
  senderName: { type: String, required: true },
  recipients: [{ type: Schema.Types.ObjectId, ref: 'User', required: true }],
  subject: { type: String, required: true },
  body: { type: String, required: true },
  createdAt: { type: Date, default: Date.now },
  labels: {
  type: Map,
  of: [{ type: mongoose.Schema.Types.ObjectId, ref: 'Label' }]
}
});

module.exports = mongoose.model('Mail', mailSchema);
