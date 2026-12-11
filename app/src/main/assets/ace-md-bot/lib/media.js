const { downloadContentFromMessage } = require('@whiskeysockets/baileys');
const axios = require('axios');

/**
 * Unwrap View-Once containers (v1, v2, v2Extension) to get the inner media message.
 */
function unwrapViewOnce(msg) {
  if (!msg) return null;
  const container =
    msg.viewOnceMessage?.message ||
    msg.viewOnceMessageV2?.message ||
    msg.viewOnceMessageV2Extension?.message ||
    null;
  if (!container) return null;

  if (container.imageMessage) {
    return { type: 'image', media: container.imageMessage, caption: container.imageMessage.caption || '' };
  }
  if (container.videoMessage) {
    return { type: 'video', media: container.videoMessage, caption: container.videoMessage.caption || '' };
  }
  if (container.audioMessage) {
    return { type: 'audio', media: container.audioMessage, caption: '' };
  }
  return null;
}

/**
 * Extract downloadable media metadata from any standard or quoted message object.
 */
function extractMediaPayload(msg) {
  if (!msg) return null;
  const viewOnce = unwrapViewOnce(msg);
  if (viewOnce) return { ...viewOnce, isViewOnce: true };

  if (msg.imageMessage) {
    return { type: 'image', media: msg.imageMessage, caption: msg.imageMessage.caption || '', isViewOnce: false };
  }
  if (msg.videoMessage) {
    return { type: 'video', media: msg.videoMessage, caption: msg.videoMessage.caption || '', isViewOnce: false };
  }
  if (msg.audioMessage) {
    return { type: 'audio', media: msg.audioMessage, caption: '', isViewOnce: false };
  }
  if (msg.stickerMessage) {
    return { type: 'sticker', media: msg.stickerMessage, caption: '', isViewOnce: false };
  }
  if (msg.documentMessage) {
    return { type: 'document', media: msg.documentMessage, caption: msg.documentMessage.caption || '', isViewOnce: false };
  }
  return null;
}

async function downloadMediaBuffer(mediaObject, mediaType) {
  const stream = await downloadContentFromMessage(mediaObject, mediaType);
  const chunks = [];
  for await (const chunk of stream) {
    chunks.push(chunk);
  }
  return Buffer.concat(chunks);
}

/**
 * Attempt to resize/pad an image into a clean square for full uncropped profile photos.
 * Falls back gracefully to the original buffer if optional `sharp` is not installed.
 */
async function makeFullSquarePhoto(buffer) {
  try {
    const sharp = require('sharp');
    return await sharp(buffer)
      .resize(640, 640, {
        fit: 'contain',
        background: { r: 10, g: 13, b: 20, alpha: 1 },
      })
      .jpeg({ quality: 92 })
      .toBuffer();
  } catch {
    return buffer;
  }
}

async function fetchJson(url, options = {}) {
  const response = await axios.get(url, {
    timeout: options.timeout || 12000,
    headers: {
      'User-Agent': 'ACE-MD-DiamondTechCore/1.0',
      ...(options.headers || {}),
    },
  });
  return response.data;
}

async function fetchBuffer(url, options = {}) {
  const response = await axios.get(url, {
    responseType: 'arraybuffer',
    timeout: options.timeout || 20000,
    headers: {
      'User-Agent': 'ACE-MD-DiamondTechCore/1.0',
      ...(options.headers || {}),
    },
  });
  return Buffer.from(response.data);
}

module.exports = {
  unwrapViewOnce,
  extractMediaPayload,
  downloadMediaBuffer,
  makeFullSquarePhoto,
  fetchJson,
  fetchBuffer,
};
