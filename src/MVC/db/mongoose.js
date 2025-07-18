const mongoose = require('mongoose');

const connectToMongo = async () => {
  try {
    const mongoUrl = process.env.MONGO_URL || 'mongodb://localhost:27017/homail';
    await mongoose.connect(mongoUrl, {
      useNewUrlParser: true,
      useUnifiedTopology: true,
    });
    console.log('✅ Connected to MongoDB');
  } catch (err) {
    console.error('❌ Mongo connection failed:', err);
    process.exit(1);
  }
};

module.exports = connectToMongo;