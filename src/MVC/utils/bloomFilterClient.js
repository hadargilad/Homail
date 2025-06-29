const net = require('net');
const HOST = process.env.BLOOM_HOST || 'bloom_server';
const PORT = process.env.BLOOM_PORT || 8080;


function checkUrlInBlacklist(url) {
  return new Promise((resolve, reject) => {
    const client = new net.Socket();
    let responseData = '';

    client.connect(PORT, HOST, () => {
      // Send GET command for URL check
      client.write(`GET ${url}\n`);
    });

    client.on('data', (data) => {
      responseData += data.toString();

      // Check if response ended (newline means response complete)
      if (responseData.endsWith('\n')) {
        client.destroy();

        // Response format example: "200 Ok\n\ntrue false\n"
        // We want to parse the last line to find "true" or "false"
        const lines = responseData.trim().split('\n');
        const lastLine = lines[lines.length - 1];

        // If lastLine includes "true" (meaning mightContain == true), URL is blacklisted
        // Otherwise, false means not blacklisted

        const parts = lastLine.split(' ');
        if (parts[0] === 'true' && parts[1]==='true') {
          resolve(true); // URL is blacklisted
        } else {
          resolve(false); // URL is not blacklisted
        }
      }
    });

    client.on('error', (err) => {
      reject(err);
    });

    client.on('close', () => {
      // Connection closed
    });
  });
}

module.exports = {
  checkUrlInBlacklist
};
