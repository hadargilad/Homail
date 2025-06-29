const { checkUrlInBlacklist } = require('./bloomFilterClient');

// URL regex to find URLs in text
const urlRegex = /\b((?:https?:\/\/)?(?:www\.)?(?:[A-Za-z0-9-]+\.)+[A-Za-z]{2,}(?::\d{1,5})?(?:\/[^\s]*)?)\b/gi;

// checking if a url is blacklisted 
async function checkUrlInBlacklistInText(text) {
  const urls = text.match(urlRegex) || [];

  for (const url of urls) {
    try {
      const blacklisted = await checkUrlInBlacklist(url);
      if (blacklisted) {
        return false; // a blacklisted url was found
      }
    } catch (error) {
      console.error('Error checking URL blacklist:', error);
      return true; // returning false to be safe
    }
  }

  return true; // no blacklisted url was found
}

module.exports = {
  checkUrlInBlacklistInText
};
