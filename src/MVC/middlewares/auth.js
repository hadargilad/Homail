const jwt = require("jsonwebtoken");
const key = process.env.SECRET_KEY;


function authenticateJWT(req, res, next) {
  const authHeader = req.headers.authorization;

  if (!authHeader || !authHeader.startsWith('Bearer ')) {
    return res.status(403).json({ error: "Token required" });
  }

  const token = authHeader.split(" ")[1];

  try {
    const userData = jwt.verify(token, key);
    req.user = userData;
    next();
  } catch (err) {
    return res.status(401).json({ error: "Invalid Token" });
  }
}

module.exports = authenticateJWT;
