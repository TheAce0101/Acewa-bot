const fs = require('fs');
const path = require('path');
const settings = require('../settings');
const store = require('../lib/store');
const { normalizeJid } = require('../lib/permissions');

function loadAssetImageBuffer(relPath) {
  const target = relPath || settings.menuImage || './assets/pp.png';
  const fullPath = path.resolve(__dirname, '..', target);
  try {
    if (fs.existsSync(fullPath)) {
      return fs.readFileSync(fullPath);
    }
  } catch {}
  return null;
}

function formatUptime(seconds) {
  const d = Math.floor(seconds / 86400);
  const h = Math.floor((seconds % 86400) / 3600);
  const m = Math.floor((seconds % 3600) / 60);
  const s = Math.floor(seconds % 60);
  const parts = [];
  if (d) parts.push(`${d}d`);
  if (h) parts.push(`${h}h`);
  if (m) parts.push(`${m}m`);
  parts.push(`${s}s`);
  return parts.join(' ');
}

const WHEEL_SEGMENTS = [
  { label: '💎 Diamond Jackpot (+300)', delta: 300, weight: 8 },
  { label: '⚡ Surge Bonus (+120)', delta: 120, weight: 16 },
  { label: '👑 Royal Coin (+75)', delta: 75, weight: 22 },
  { label: '🎟️ Free Spin Ticket (+1 Spin)', delta: 0, freeSpin: true, weight: 14 },
  { label: '🎁 Mystery Chest (+50..200)', delta: 'mystery', weight: 14 },
  { label: '🪙 Small Spark (+35)', delta: 35, weight: 14 },
  { label: '🌪️ Tax Slip (-40)', delta: -40, weight: 8 },
  { label: '💀 Bankrupt (-50% Balance)', delta: 'bankrupt', weight: 4 },
];

function pickWeightedSegment() {
  const totalWeight = WHEEL_SEGMENTS.reduce((sum, seg) => sum + seg.weight, 0);
  let roll = Math.random() * totalWeight;
  for (const seg of WHEEL_SEGMENTS) {
    roll -= seg.weight;
    if (roll <= 0) return seg;
  }
  return WHEEL_SEGMENTS[0];
}

const sleep = (ms) => new Promise((resolve) => setTimeout(resolve, ms));

const botCommands = [
  {
    name: 'owner',
    category: 'BOT',
    description: 'Display owner contact details and bot info',
    async execute({ sock, mek }) {
      const ownerCard = [
        `━━━━━━━━━━◆💎◆━━━━━━━━━━◆`,
        `💎 ${settings.styledBotName} 💎`,
        `⚡ 《${settings.tagline}》⚡`,
        `━━━━━━━━━━◆💎◆━━━━━━━━━━◆`,
        ``,
        `╔═══════════════╗`,
        `  👑 *OWNER*👑 >[ ${settings.ownerName} ]`,
        `Owener number>[${settings.ownerLocalNumber}]`,
        `╠───────────────╣`,
        `║ ➣ *Alias*   : ${settings.ownerAlias}`,
        `║ ➣ *Intl*    : +${settings.ownerNumber}`,
        `║ ➣ *Bot No*  : ${settings.botLocalNumber}`,
        `║ ➣ *Mode*    : ${store.isPrivateMode() ? '𝐏𝐫𝐢𝐯𝐚𝐭𝐞' : '𝐏𝐮𝐛𝐥𝐢𝐜'}`,
        `║ ➣ *Timezone*: ${settings.timezone}`,
        `╚═══════════════╝`,
      ].join('\n');

      const imgBuffer = loadAssetImageBuffer(settings.ownerImage);
      if (imgBuffer) {
        return sock.sendMessage(
          mek.key.remoteJid,
          { image: imgBuffer, caption: ownerCard },
          { quoted: mek }
        );
      }
      return sock.sendMessage(mek.key.remoteJid, { text: ownerCard }, { quoted: mek });
    },
  },

  {
    name: 'alive',
    category: 'BOT',
    description: 'Show bot online status, runtime, and response speed with ./assets/pp.png card',
    async execute({ sock, mek, pushname, startTime, commandList }) {
      const uptime = formatUptime(process.uptime());
      const speed = Math.max(1, Date.now() - startTime);
      const modeLabel = store.isPrivateMode() ? '𝐏𝐫𝐢𝐯𝐚𝐭𝐞' : '𝐏𝐮𝐛𝐥𝐢𝐜';
      const aliveText = `━━━━━━━━━━◆💎◆━━━━━━━━━━◆
💎 ${settings.styledBotName} 💎
⚡ 《${settings.tagline}》⚡
━━━━━━━━━━◆💎◆━━━━━━━━━━◆

»»» 𝐒𝐭𝐚𝐭𝐮𝐬   : 𝐎𝐧𝐥𝐢𝐧𝐞 & 𝐀𝐜𝐭𝐢𝐯𝐞 ✅
»»» 𝐎𝐰𝐧𝐞𝐫    : ${settings.ownerAlias}
»»» 𝐏𝐫𝐞𝐟𝐢𝐱   : ${settings.prefix}
»»» 𝐌𝐨𝐝𝐞     : ${modeLabel}
»»» 𝐒𝐩𝐞𝐞𝐝    : ${speed}ms ⚡
»»» 𝐑𝐮𝐧𝐭𝐢𝐦𝐞  : ${uptime}
»»» 𝐂𝐨𝐦𝐦𝐚𝐧𝐝𝐬 : ${commandList.length}
»»» 𝐔𝐬𝐞𝐫     : ${pushname || 'Diamond User'} 💎

╔═══════════════╗
  👑 *OWNER*👑 >[ ${settings.ownerName} ]
Owener number>[${settings.ownerLocalNumber}]
╠───────────────╣
║ ➣ Type *.menu* to open command list
╚═══════════════╝`;

      const imgBuffer = loadAssetImageBuffer(settings.aliveImage);
      if (imgBuffer) {
        return sock.sendMessage(
          mek.key.remoteJid,
          { image: imgBuffer, caption: aliveText },
          { quoted: mek }
        );
      }
      return sock.sendMessage(mek.key.remoteJid, { text: aliveText }, { quoted: mek });
    },
  },

  {
    name: 'menu',
    category: 'BOT',
    description: 'Display the exact styled A€E-MD Diamond Tech Core command menu',
    async execute({ sock, mek, pushname, startTime, commandList }) {
      const speed = Math.max(1, Date.now() - startTime);
      const uptime = formatUptime(process.uptime());
      const modeLabel = store.isPrivateMode() ? '𝐏𝐫𝐢𝐯𝐚𝐭𝐞' : '𝐏𝐮𝐛𝐥𝐢𝐜';
      const cmdCount = commandList.length;

      const byCat = (cat) =>
        commandList
          .filter((c) => c.category === cat)
          .map((c) => `║ ➣ *.${c.name}*`)
          .join('\n');

      const menuText = `━━━━━━━━━━◆💎◆━━━━━━━━━━◆
💎 ${settings.styledBotName} 💎
⚡ 《${settings.tagline}》⚡
━━━━━━━━━━◆💎◆━━━━━━━━━━◆

»»» 𝐎𝐰𝐧𝐞𝐫    : ${settings.ownerAlias}
»»» 𝐏𝐫𝐞𝐟𝐢𝐱   : ${settings.prefix}
»»» 𝐌𝐨𝐝𝐞     : ${modeLabel}
»»» 𝐒𝐩𝐞𝐞𝐝    : ${speed}ms ⚡
»»» 𝐑𝐮𝐧𝐭𝐢𝐦𝐞  : ${uptime}
»»» 𝐂𝐨𝐦𝐦𝐚𝐧𝐝𝐬 : ${cmdCount}
»»» 𝐔𝐬𝐞𝐫     : ${pushname || 'Diamond User'} 💎

╔═══════════════╗
  👑 *OWNER*👑 >[ ${settings.ownerName} ]
Owener number>[${settings.ownerLocalNumber}]
╠───────────────╣
${byCat('OWNER')}
╚═══════════════╝

╔═══════════════╗
  💻 *BOT*
╠───────────────╣
${byCat('BOT')}
╚═══════════════╝

╔═══════════════╗
  👥 *GROUP*
╠───────────────╣
${byCat('GROUP')}
╚═══════════════╝

╔═══════════════╗
  🤖 *AI*
╠───────────────╣
${byCat('AI')}
╚═══════════════╝

╔═══════════════╗
  📥 *DOWNLOADER*
╠───────────────╣
${byCat('DOWNLOADER')}
╚═══════════════╝`;

      const imgBuffer = loadAssetImageBuffer(settings.menuImage);
      if (imgBuffer) {
        return sock.sendMessage(
          mek.key.remoteJid,
          { image: imgBuffer, caption: menuText },
          { quoted: mek }
        );
      }
      return sock.sendMessage(mek.key.remoteJid, { text: menuText }, { quoted: mek });
    },
  },

  {
    name: 'love',
    category: 'BOT',
    description: '(.love Sender | Receiver) Live-edits ONE message through 5 stages and reacts ❤️',
    async execute({ sock, mek, text, pushname }) {
      const raw = text.trim();
      let sender = pushname || settings.ownerAlias;
      let receiver = 'My Love';

      if (raw.includes('|')) {
        const [sPart, rPart] = raw.split('|');
        if (sPart?.trim()) sender = sPart.trim();
        if (rPart?.trim()) receiver = rPart.trim();
      } else if (raw) {
        receiver = raw;
      }

      const stages = [
        'I am in love with you... 💓',
        'I really, really do... 💖',
        'I am yours... 💘',
        `${sender} ❤️ ${receiver}`,
        `I love you forever, ${receiver} 💞✨`,
      ];

      const chatJid = mek.key.remoteJid;
      const sentMsg = await sock.sendMessage(chatJid, { text: stages[0] }, { quoted: mek });
      if (!sentMsg?.key) return;

      for (let i = 1; i < stages.length; i++) {
        await sleep(1200);
        await sock.sendMessage(chatJid, { text: stages[i], edit: sentMsg.key });
      }

      await sleep(300);
      await sock.sendMessage(chatJid, { react: { text: '❤️', key: sentMsg.key } });
    },
  },

  {
    name: 'fortune',
    aliases: ['spin'],
    category: 'BOT',
    description: 'Wheel of Fortune game (.fortune | .fortune balance | .fortune top)',
    async execute({ sock, mek, senderJid, pushname, args, reply }) {
      const sub = (args[0] || '').toLowerCase();
      const userJid = normalizeJid(senderJid);
      const currency = settings.defaultCurrency || 'Diamonds';

      if (sub === 'balance' || sub === 'bal') {
        const profile = store.getUserFortune(userJid, pushname);
        return reply(
          `🎡 *Wheel of Fortune Balance*\n• Player: *${profile.name}*\n• Balance: *${profile.balance} ${currency}* 💎\n• Free Spins: *${profile.freeSpins || 0}*\n• Total Spins: *${profile.spins || 0}* (${profile.wins || 0} wins)`
        );
      }

      if (sub === 'top' || sub === 'leaderboard' || sub === 'lb') {
        const top = store.getFortuneLeaderboard(10);
        if (!top.length) return reply('🎡 No Wheel of Fortune players yet! Run *.fortune* to spin.');
        const lines = top.map((u, idx) => `${idx + 1}. *${u.name}* — *${u.balance} ${currency}* 💎`);
        return reply(`🏆 *${settings.botName} Fortune Leaderboard*\n\n${lines.join('\n')}`);
      }

      const spinCost = settings.spinCost || 25;
      const profile = store.getUserFortune(userJid, pushname);
      const usingFreeSpin = (profile.freeSpins || 0) > 0;

      if (!usingFreeSpin && profile.balance < spinCost) {
        store.updateUserFortune(userJid, (u) => {
          u.balance += 50;
        });
        return reply(
          `💎 Your balance was low, so Diamond Tech Core gifted you *+50 ${currency}*! Run *.fortune* again to spin (cost: ${spinCost} ${currency}).`
        );
      }

      const chatJid = mek.key.remoteJid;
      const spinMsg = await sock.sendMessage(
        chatJid,
        { text: `🎡 *Spinning the Diamond Wheel of Fortune...*\n⏳ [ 💎 | ⚡ | 👑 ]` },
        { quoted: mek }
      );

      await sleep(900);
      if (spinMsg?.key) {
        await sock.sendMessage(chatJid, {
          text: `🎡 *Wheel slowing down...*\n⏳ [ 🔥 | 🎁 | 💎 ]`,
          edit: spinMsg.key,
        });
      }
      await sleep(900);

      const segment = pickWeightedSegment();
      let delta = 0;
      let isWin = false;
      let outcomeNote = segment.label;

      const updated = store.updateUserFortune(userJid, (u) => {
        u.name = pushname || u.name;
        u.spins = (u.spins || 0) + 1;
        if (usingFreeSpin) {
          u.freeSpins -= 1;
        } else {
          u.balance -= spinCost;
        }

        if (segment.freeSpin) {
          u.freeSpins = (u.freeSpins || 0) + 1;
          isWin = true;
        } else if (segment.delta === 'mystery') {
          delta = 50 + Math.floor(Math.random() * 151);
          u.balance += delta;
          isWin = true;
          outcomeNote = `🎁 Mystery Chest (+${delta} ${currency})`;
        } else if (segment.delta === 'bankrupt') {
          delta = -Math.floor(u.balance * 0.5);
          u.balance = Math.max(0, u.balance + delta);
        } else {
          delta = segment.delta;
          u.balance = Math.max(0, u.balance + delta);
          if (delta > 0) isWin = true;
        }

        if (isWin) u.wins = (u.wins || 0) + 1;
      });

      const resultText = [
        `🎡 *${settings.styledBotName} WHEEL OF FORTUNE*`,
        `━━━━━━━━━━━━━━━━━━`,
        `• *Player:* ${updated.name}`,
        `• *Result:* ${outcomeNote}`,
        `• *Spin Cost:* ${usingFreeSpin ? '🎟️ Free Spin' : `${spinCost} ${currency}`}`,
        `• *New Balance:* *${updated.balance} ${currency}* 💎`,
        `• *Free Spins Left:* ${updated.freeSpins || 0}`,
      ].join('\n');

      if (spinMsg?.key) {
        await sock.sendMessage(chatJid, { text: resultText, edit: spinMsg.key });
      } else {
        await reply(resultText);
      }
    },
  },
];

module.exports = botCommands;
