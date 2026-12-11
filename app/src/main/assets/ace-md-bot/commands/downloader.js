const fs = require('fs');
const path = require('path');
const yts = require('yt-search');
const ytdl = require('@distube/ytdl-core');
const settings = require('../settings');
const store = require('../lib/store');
const { resolveTargetJid, normalizeJid } = require('../lib/permissions');
const { fetchJson, fetchBuffer } = require('../lib/media');

function loadDownloadsBgBuffer() {
  const relPath = settings.downloadsBgImage || './assets/henz.jpg';
  const fullPath = path.resolve(__dirname, '..', relPath);
  try {
    if (fs.existsSync(fullPath)) {
      return fs.readFileSync(fullPath);
    }
  } catch {}
  return null;
}

function buildDownloadContext(title, subtitle) {
  const thumb = loadDownloadsBgBuffer();
  if (!thumb) return {};
  return {
    contextInfo: {
      externalAdReply: {
        title: title || `${settings.botName} Downloads`,
        body: subtitle || settings.tagline,
        thumbnail: thumb,
        mediaType: 1,
        renderLargerThumbnail: true,
      },
    },
  };
}

function streamToBuffer(stream, maxBytes = 45 * 1024 * 1024) {
  return new Promise((resolve, reject) => {
    const chunks = [];
    let total = 0;
    stream.on('data', (chunk) => {
      total += chunk.length;
      if (total > maxBytes) {
        stream.destroy();
        reject(new Error('Media exceeds WhatsApp size limit (45 MB).'));
        return;
      }
      chunks.push(chunk);
    });
    stream.on('end', () => resolve(Buffer.concat(chunks)));
    stream.on('error', reject);
  });
}

async function resolveYouTubeVideo(query) {
  if (ytdl.validateURL(query)) {
    const info = await ytdl.getBasicInfo(query);
    return {
      url: query,
      title: info.videoDetails?.title || 'Media',
      duration: info.videoDetails?.lengthSeconds || '',
      author: info.videoDetails?.author?.name || '',
    };
  }
  const searchResult = await yts(query);
  const first = searchResult?.videos?.[0];
  if (!first) return null;
  return {
    url: first.url,
    title: first.title,
    duration: first.timestamp,
    author: first.author?.name || '',
  };
}

const downloaderCommands = [
  {
    name: 'song',
    category: 'DOWNLOADER',
    reaction: '🎼',
    description: '[🎼] Search and download audio/song without paid external AI APIs',
    async execute({ sock, mek, text, reply }) {
      const query = text.trim();
      if (!query) {
        return reply('🎼 Usage: *.song <song name or YouTube link>*');
      }
      try {
        const video = await resolveYouTubeVideo(query);
        if (!video) {
          return reply(`🎼 No song results found for *"${query}"*.`);
        }

        const henzBg = loadDownloadsBgBuffer();
        if (henzBg) {
          await sock.sendMessage(
            mek.key.remoteJid,
            {
              image: henzBg,
              caption: `🎼 *Downloading Audio...*\n• *Title:* ${video.title}\n• *Duration:* ${video.duration || 'N/A'}\n• *Core:* ${settings.botName}`,
            },
            { quoted: mek }
          );
        }

        const audioStream = ytdl(video.url, {
          filter: 'audioonly',
          quality: 'highestaudio',
        });
        const buffer = await streamToBuffer(audioStream);

        await sock.sendMessage(
          mek.key.remoteJid,
          {
            audio: buffer,
            mimetype: 'audio/mp4',
            fileName: `${video.title.replace(/[^\w\s-]/g, '')}.mp3`,
            ...buildDownloadContext(video.title, `${settings.botName} • Audio Download`),
          },
          { quoted: mek }
        );
      } catch (err) {
        return reply(`⚠️ Song download failed: ${err.message}`);
      }
    },
  },

  {
    name: 'video',
    category: 'DOWNLOADER',
    reaction: '🎬',
    description: '[🎬] Search and download video media without external AI APIs',
    async execute({ sock, mek, text, reply }) {
      const query = text.trim();
      if (!query) {
        return reply('🎬 Usage: *.video <title or YouTube link>*');
      }
      try {
        const video = await resolveYouTubeVideo(query);
        if (!video) {
          return reply(`🎬 No video results found for *"${query}"*.`);
        }

        const videoStream = ytdl(video.url, {
          filter: (fmt) => fmt.hasVideo && fmt.hasAudio && fmt.container === 'mp4',
          quality: 'lowest',
        });
        const buffer = await streamToBuffer(videoStream);

        await sock.sendMessage(
          mek.key.remoteJid,
          {
            video: buffer,
            mimetype: 'video/mp4',
            caption: `🎬 *${video.title}*\n⏱️ ${video.duration || 'N/A'} • ${settings.botName}`,
            ...buildDownloadContext(video.title, `${settings.botName} • Video Download`),
          },
          { quoted: mek }
        );
      } catch (err) {
        return reply(`⚠️ Video download failed: ${err.message}`);
      }
    },
  },

  {
    name: 'wallpaper',
    category: 'DOWNLOADER',
    reaction: '🤡',
    description: '[🤡] Fetch and download wallpaper images (.wallpaper <query>)',
    async execute({ sock, mek, text, reply }) {
      const query = text.trim() || 'diamond dark neon';
      try {
        const url = `https://wallhaven.cc/api/v1/search?q=${encodeURIComponent(query)}&sorting=random&purity=100`;
        const data = await fetchJson(url);
        const items = data?.data || [];
        if (!items.length) {
          return reply(`🤡 No wallpapers found for *"${query}"*.`);
        }
        const pick = items[Math.floor(Math.random() * Math.min(items.length, 5))];
        const imgBuffer = await fetchBuffer(pick.path);
        await sock.sendMessage(
          mek.key.remoteJid,
          {
            image: imgBuffer,
            caption: `🤡 *Wallpaper:* ${query}\n📐 ${pick.resolution || 'HD'} • ${settings.botName}`,
            ...buildDownloadContext(`Wallpaper: ${query}`, settings.tagline),
          },
          { quoted: mek }
        );
      } catch (err) {
        return reply(`⚠️ Could not fetch wallpaper right now: ${err.message}`);
      }
    },
  },

  {
    name: 'angel',
    category: 'DOWNLOADER',
    reaction: '💎',
    description: '[💎] Fetch and send anime/aesthetic wallpapers directly into the chat',
    async execute({ sock, mek, reply }) {
      try {
        let imageUrl = null;
        try {
          const waifuData = await fetchJson('https://api.waifu.pics/sfw/waifu');
          imageUrl = waifuData?.url;
        } catch {
          const nekosData = await fetchJson('https://nekos.best/api/v2/waifu');
          imageUrl = nekosData?.results?.[0]?.url;
        }

        if (!imageUrl) {
          return reply('💎 Anime wallpaper API did not return an image. Please try again.');
        }

        const buffer = await fetchBuffer(imageUrl);
        await sock.sendMessage(
          mek.key.remoteJid,
          {
            image: buffer,
            caption: `💎 *${settings.styledBotName} — Angel Aesthetic* ✨`,
            ...buildDownloadContext('Angel Aesthetic Wallpaper', settings.tagline),
          },
          { quoted: mek }
        );
      } catch (err) {
        return reply(`⚠️ Angel wallpaper fetch timed out or failed: ${err.message}`);
      }
    },
  },

  {
    name: 'give',
    category: 'DOWNLOADER',
    description: 'Give points/items/credits cleanly (.give <@user|number> <amount|item> [note])',
    async execute({ sock, mek, senderJid, pushname, args, reply }) {
      const target = resolveTargetJid(mek, args);
      if (!target || args.length < 2) {
        return reply(`🎁 Usage: *.give @user <amount|item> [note]*\nExample: *.give @user 100 Bonus!*`);
      }

      const rest = args.slice(1);
      const rawValue = rest[0];
      const note = rest.slice(1).join(' ').trim();
      const currency = settings.defaultCurrency || 'Diamonds';
      const senderNorm = normalizeJid(senderJid);
      const targetNorm = normalizeJid(target);

      const numericAmount = Number(rawValue);
      if (!Number.isNaN(numericAmount) && numericAmount > 0 && Number.isFinite(numericAmount)) {
        const senderProfile = store.getUserFortune(senderNorm, pushname);
        if (senderProfile.balance < numericAmount) {
          return reply(`💎 Insufficient *${currency}*! Your balance is *${senderProfile.balance} ${currency}*.`);
        }
        store.updateUserFortune(senderNorm, (u) => {
          u.balance -= numericAmount;
        });
        const receiverProfile = store.updateUserFortune(targetNorm, (u) => {
          u.balance += numericAmount;
        });
        return sock.sendMessage(
          mek.key.remoteJid,
          {
            text: `🎁 *Gift Sent!* 💎\n• From: *${pushname || senderNorm.split('@')[0]}*\n• To: @${targetNorm.split('@')[0]}\n• Amount: *${numericAmount} ${currency}*\n• Receiver Balance: *${receiverProfile.balance} ${currency}*${note ? `\n• Note: _${note}_` : ''}`,
            mentions: [targetNorm],
          },
          { quoted: mek }
        );
      }

      const itemName = rawValue;
      store.updateUserFortune(targetNorm, (u) => {
        u.items = u.items || [];
        u.items.push({ item: itemName, from: pushname || senderNorm.split('@')[0], at: new Date().toISOString() });
      });

      return sock.sendMessage(
        mek.key.remoteJid,
        {
          text: `🎁 *Item Gifted!* ✨\n• From: *${pushname || senderNorm.split('@')[0]}*\n• To: @${targetNorm.split('@')[0]}\n• Item: *${itemName}*${note ? `\n• Note: _${note}_` : ''}`,
          mentions: [targetNorm],
        },
        { quoted: mek }
      );
    },
  },
];

module.exports = downloaderCommands;
