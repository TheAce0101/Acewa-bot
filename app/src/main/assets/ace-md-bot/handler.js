const settings = require('./settings');
const store = require('./lib/store');
const { checkAccess, normalizeJid } = require('./lib/permissions');

const ownerCommands = require('./commands/owner');
const botCommands = require('./commands/bot');
const groupCommands = require('./commands/group');
const aiCommands = require('./commands/ai');
const downloaderCommands = require('./commands/downloader');

const commandList = [
  ...ownerCommands,
  ...botCommands,
  ...groupCommands,
  ...aiCommands,
  ...downloaderCommands,
];

const commandMap = new Map();
for (const cmd of commandList) {
  commandMap.set(cmd.name.toLowerCase(), cmd);
  if (Array.isArray(cmd.aliases)) {
    for (const alias of cmd.aliases) {
      commandMap.set(alias.toLowerCase(), cmd);
    }
  }
}

const PRE_REPLY_REACTIONS = {
  ai: '🤖',
  song: '🎼',
  wallpaper: '🤡',
  angel: '💎',
  video: '🎬',
};

function extractMessageText(message) {
  if (!message) return '';
  return (
    message.conversation ||
    message.extendedTextMessage?.text ||
    message.imageMessage?.caption ||
    message.videoMessage?.caption ||
    message.documentMessage?.caption ||
    message.buttonsResponseMessage?.selectedButtonId ||
    message.listResponseMessage?.singleSelectReply?.selectedRowId ||
    ''
  );
}

async function handleCommandMessage({ sock, mek, body, startTime }) {
  const prefix = settings.prefix || '.';
  if (!body || !body.startsWith(prefix)) return false;

  const trimmed = body.slice(prefix.length).trim();
  if (!trimmed) return false;

  const parts = trimmed.split(/\s+/);
  const cmdName = parts[0].toLowerCase();
  const args = parts.slice(1);
  const text = trimmed.slice(parts[0].length).trim();

  const command = commandMap.get(cmdName);
  if (!command) return false;

  const chatJid = mek.key.remoteJid;
  const isGroup = chatJid.endsWith('@g.us');
  const senderJid = mek.key.fromMe
    ? normalizeJid(sock.user?.id || settings.botNumber)
    : normalizeJid(mek.key.participant || chatJid);
  const pushname = mek.pushName || 'User';
  const ownerJid = `${settings.ownerNumber}@s.whatsapp.net`;

  let isGroupAdmin = false;
  let isBotAdmin = false;
  if (isGroup && (command.adminOnly || command.botAdminRequired)) {
    try {
      const meta = await sock.groupMetadata(chatJid);
      const botNorm = normalizeJid(sock.user?.id || settings.botNumber);
      for (const p of meta.participants || []) {
        const pNorm = normalizeJid(p.id);
        const admin = p.admin === 'admin' || p.admin === 'superadmin';
        if (pNorm === senderJid && admin) isGroupAdmin = true;
        if (pNorm === botNorm && admin) isBotAdmin = true;
      }
    } catch {}
  }

  // Centralized access & .private mode enforcement BEFORE reactions or execution
  const access = checkAccess({
    senderJid,
    isGroup,
    isGroupAdmin,
    isBotAdmin,
    command,
    sock,
  });

  if (!access.allowed) {
    if (!access.silent && access.reason) {
      await sock.sendMessage(chatJid, { text: access.reason }, { quoted: mek });
    }
    return true;
  }

  // Pre-Reply Command Reaction
  const reactEmoji =
    PRE_REPLY_REACTIONS[command.name] ||
    command.reaction ||
    (store.getToggle('autoReact') ? '🤖' : '⚡');
  try {
    await sock.sendMessage(chatJid, { react: { text: reactEmoji, key: mek.key } });
  } catch {}

  const reply = (content) =>
    sock.sendMessage(
      chatJid,
      typeof content === 'string' ? { text: content } : content,
      { quoted: mek }
    );

  try {
    await command.execute({
      sock,
      mek,
      args,
      text,
      body,
      senderJid,
      ownerJid,
      pushname,
      isGroup,
      isGroupAdmin,
      isBotAdmin,
      startTime,
      commandList,
      reply,
    });
  } catch (err) {
    console.error(`[Command Error] .${command.name}:`, err);
    await reply(`⚠️ Command *.${command.name}* encountered an error: ${err.message}`);
  }

  return true;
}

module.exports = {
  commandList,
  commandMap,
  extractMessageText,
  handleCommandMessage,
};
