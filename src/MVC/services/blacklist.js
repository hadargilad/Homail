const net = require('net');
const HOST = process.env.BLOOM_HOST || 'bloom_server';
const PORT = process.env.BLOOM_PORT || 8080;

let nextId = 1;
const entries = []; 

function sendBloomCommand(command, url) {
    return new Promise((resolve, reject) => {
        const client = new net.Socket();
        let responseData = '';

        client.connect(PORT, HOST, () => {
            client.write(`${command} ${url}\n`);
        });

        client.on('data', (data) => {
            responseData += data.toString();

            if (responseData.endsWith('\n')) {
                client.destroy();

                const full = responseData.trim();
                return resolve(full);
            }
        });

        client.on('error', (err) => {
            return reject(err);
        });

        client.on('close', () => {

        });
    });
}

async function addToBlacklist(url) {
    const bloomStatus  = await sendBloomCommand('POST', url);
    if (!bloomStatus .startsWith('201')) {
        throw new Error(`BloomError: POST returned "${bloomStatus }"`);   
      }

    const id = nextId++;
    entries.push({ id, url });
    return { id, url };
}

async function removeFromBlacklist(url) {
  const idx = entries.findIndex((e) => e.url === url);
  if (idx === -1) {
    console.warn(`removeFromBlacklist: URL ${url} not found in entries`);
    return;
  }

  const getResponse = await sendBloomCommand('GET', url);
  const body = getResponse.split("\n").slice(2).join("\n").trim();
  const urlExists = body === "true true";

  if (!urlExists) {
    console.warn(`URL "${url}" is already absent in Bloom filter. Skipping Bloom DELETE.`);
  } else {
    const delStatus = await sendBloomCommand('DELETE', url);

    if (!delStatus.startsWith('204')) {
      throw new Error(`BloomError: DELETE returned "${delStatus}"`);
    }
  }

  entries.splice(idx, 1);
  return { url };
}


module.exports = {
  addToBlacklist,
  removeFromBlacklist,
};