const settings = require('../settings');
const store = require('../lib/store');
const { normalizeJid, extractDigits, resolveTargetJid } = require('../lib/permissions');
const { extractMediaPayload, downloadMediaBuffer, makeFullSquarePhoto } = require('../lib/media');

function parseToggleArg(args, current) {
  const arg = (args[0] || '').toLowerCase();
  if (arg === 'on' || arg === 'enable' || arg === 'true') return true;
  if (arg === 'off' || arg === 'disable' || arg === 'false') return false;
  return !current;
}

function makeToggleCommand(name, toggleKey, description, onChange = null) {
  return {
    name,
    category: 'OWNER',
    description,
    ownerOnly: true,
    async execute(ctx) {
      const { sock, mek, args, reply } = ctx;
      const next = parseToggleArg(args, store.getToggle(toggleKey));
      store.setToggle(toggleKey, next);
      if (onChange) {
        await onChange(ctx, next);
      }
      return reply(`💎 *${settings.botName}* — *.${name}* is now *${next ? 'ON ✅' : 'OFF ❌'}*`);
    },
  };
}

const ownerCommands = [
  makeToggleCommand(
    'alwaysonline',
    'alwaysOnline',
    '[on/off] Keep presence permanently "Online" (turns off alwaysoffline when enabled)',
    async ({ sock, mek }, next) => {
      try {
        await sock.sendPresenceUpdate(next ? 'available' : 'unavailable', mek.key.remoteJid);
      } catch {}
    }
  ),
  makeToggleCommand(
    'alwaysoffline',
    'alwaysOffline',
    '[on/off] Hide online status, last seen, blue ticks & status-view receipts (turns off alwaysonline)',
    async ({ sock, mek }, next) => {
      try {
        await sock.sendPresenceUpdate(next ? 'unavailable' : 'available', mek.key.remoteJid);
      } catch {}
    }
  ),
  makeToggleCommand('autocrown', 'autoCrown', '[on/off] Auto-react with 👑 on owner messages in connected chats'),
  makeToggleCommand('autostatus', 'autoStatus', '[on/off] Toggle automatic WhatsApp status viewing'),
  makeToggleCommand('autotyping', 'autoTyping', '[on/off] Toggle fake typing ("composing") presence in chat'),
  makeToggleCommand('autorecording', 'autoRecording', '[on/off] Toggle fake recording ("recording") presence in chat'),
  makeToggleCommand('autoblue', 'autoBlue', '[on/off] Auto-send blue ticks (read receipts) on incoming messages'),
  makeToggleCommand('autoreact', 'autoReact', '[on/off] Toggle automatic emoji reactions on incoming messages'),
  makeToggleCommand(
    'autochannelreact',
    'autoChannelReact',
    '[on/off] Auto-follow configured channel JID & react to new posts (❤️/⚡/👍)',
    async ({ sock, reply }, next) => {
      if (next && settings.channelJid && !settings.channelJid.includes('XXXXXXXX')) {
        try {
          if (typeof sock.newsletterFollow === 'function') {
            await sock.newsletterFollow(settings.channelJid);
          }
        } catch (err) {
          await reply(`⚠️ Could not auto-follow channel right now: ${err.message}`);
        }
      }
    }
  ),
  makeToggleCommand('anticall', 'antiCall', '[on/off] Toggle automatic call rejection/handling'),
  makeToggleCommand('antidelete', 'antiDelete', '[on/off] Forward deleted messages cleanly to owner DM'),
  makeToggleCommand('antichannelfwd', 'antiChannelFwd', '[on/off] Toggle channel forward protection/handling'),
  makeToggleCommand('antideletestatus', 'antiDeleteStatus', '[on/off] Toggle recovery/alert for deleted statuses'),
  makeToggleCommand('antiblock', 'antiBlock', '[on/off] Track and handle block/unblock interaction state'),

  {
    name: 'silentsavestatus',
    category: 'OWNER',
    description: 'Reply to a status in any form to silently save/forward it to owner DM',
    ownerOnly: true,
    async execute({ sock, mek, ownerJid, reply }) {
      const ctxInfo = mek.message?.extendedTextMessage?.contextInfo;
      const quoted = ctxInfo?.quotedMessage;
      const stanzaId = ctxInfo?.stanzaId;
      const cachedStatus = stanzaId ? store.getCachedStatus(stanzaId) : null;
      const payload = extractMediaPayload(quoted || cachedStatus?.message);

      if (!payload && !quoted?.conversation && !quoted?.extendedTextMessage?.text) {
        return reply('💎 Reply to a WhatsApp status message to silently save it to your DM.');
      }

      if (payload) {
        const buffer = await downloadMediaBuffer(payload.media, payload.type);
        const caption = `💎 *Silent Status Saved*\n${payload.caption || ''}`.trim();
        if (payload.type === 'image') {
          await sock.sendMessage(ownerJid, { image: buffer, caption });
        } else if (payload.type === 'video') {
          await sock.sendMessage(ownerJid, { video: buffer, caption });
        } else if (payload.type === 'audio') {
          await sock.sendMessage(ownerJid, { audio: buffer, mimetype: 'audio/mp4' });
        } else {
          await sock.sendMessage(ownerJid, { document: buffer, mimetype: 'application/octet-stream', fileName: 'status-file' });
        }
      } else {
        const text = quoted?.conversation || quoted?.extendedTextMessage?.text || '';
        await sock.sendMessage(ownerJid, { text: `💎 *Silent Status Text Saved:*\n\n${text}` });
      }
    },
  },

  {
    name: 'vv',
    category: 'OWNER',
    description: 'Reply to View-Once media to unlock and reveal it publicly in the chat',
    ownerOnly: true,
    async execute({ sock, mek, reply }) {
      const quoted = mek.message?.extendedTextMessage?.contextInfo?.quotedMessage;
      const payload = extractMediaPayload(quoted);
      if (!payload || !payload.isViewOnce) {
        return reply('💎 Reply to a *View-Once* photo, video, or audio message with *.vv*.');
      }
      const buffer = await downloadMediaBuffer(payload.media, payload.type);
      const caption = `💎 *View-Once Unlocked*\n${payload.caption || ''}`.trim();
      if (payload.type === 'image') {
        await sock.sendMessage(mek.key.remoteJid, { image: buffer, caption }, { quoted: mek });
      } else if (payload.type === 'video') {
        await sock.sendMessage(mek.key.remoteJid, { video: buffer, caption }, { quoted: mek });
      } else if (payload.type === 'audio') {
        await sock.sendMessage(mek.key.remoteJid, { audio: buffer, mimetype: 'audio/mp4', ptt: true }, { quoted: mek });
      }
    },
  },

  {
    name: 'silentsavevv',
    category: 'OWNER',
    description: 'Reply to View-Once media to silently unlock & send to owner DM without read receipts',
    ownerOnly: true,
    async execute({ sock, mek, ownerJid, reply }) {
      const quoted = mek.message?.extendedTextMessage?.contextInfo?.quotedMessage;
      const payload = extractMediaPayload(quoted);
      if (!payload || !payload.isViewOnce) {
        return reply('💎 Reply to a *View-Once* media message with *.silentsavevv*.');
      }
      const buffer = await downloadMediaBuffer(payload.media, payload.type);
      const caption = `💎 *Silent View-Once Saved*\n${payload.caption || ''}`.trim();
      if (payload.type === 'image') {
        await sock.sendMessage(ownerJid, { image: buffer, caption });
      } else if (payload.type === 'video') {
        await sock.sendMessage(ownerJid, { video: buffer, caption });
      } else if (payload.type === 'audio') {
        await sock.sendMessage(ownerJid, { audio: buffer, mimetype: 'audio/mp4', ptt: true });
      }
    },
  },

  {
    name: 'ban',
    category: 'OWNER',
    description: 'Ban a user from using the bot (.ban @user|number)',
    ownerOnly: true,
    async execute({ mek, args, reply }) {
      const target = resolveTargetJid(mek, args);
      if (!target) return reply('💎 Usage: *.ban @user* or *.ban 26377XXXXXXX*');
      store.banJid(normalizeJid(target));
      return reply(`🚫 Banned *${target.split('@')[0]}* from using *${settings.botName}*.`);
    },
  },

  {
    name: 'unban',
    category: 'OWNER',
    description: 'Unban a user from using the bot (.unban @user|number)',
    ownerOnly: true,
    async execute({ mek, args, reply }) {
      const target = resolveTargetJid(mek, args);
      if (!target) return reply('💎 Usage: *.unban @user* or *.unban 26377XXXXXXX*');
      store.unbanJid(normalizeJid(target));
      return reply(`✅ Unbanned *${target.split('@')[0]}*. They can use commands again (subject to .private mode).`);
    },
  },

  {
    name: 'private',
    category: 'OWNER',
    description: '[on/off] Switch bot mode between Private (owner/authorized only) and Public',
    ownerOnly: true,
    async execute({ args, reply }) {
      const next = parseToggleArg(args, store.isPrivateMode());
      store.setPrivateMode(next);
      return reply(
        next
          ? `🔒 *Private Mode ON* — Only *${settings.ownerName}* & authorized users can run commands.`
          : `🌐 *Public Mode ON* — Everyone (except banned users) can now use *${settings.botName}*.`
      );
    },
  },

  {
    name: 'pair',
    category: 'OWNER',
    description: 'Generate a WhatsApp pairing code for session linking (.pair <phone_number>)',
    ownerOnly: true,
    async execute({ sock, args, reply }) {
      const digits = extractDigits(args[0] || '');
      if (digits.length < 9) {
        return reply('💎 Usage: *.pair 263789421909* (include country code without +).');
      }
      try {
        const code = await sock.requestPairingCode(digits);
        const formatted = code?.match(/.{1,4}/g)?.join('-') || code;
        return reply(`🔑 *${settings.botName} Pairing Code* for *+${digits}*:\n\n*${formatted}*\n\nOpen WhatsApp > Linked Devices > Link with phone number.`);
      } catch (err) {
        return reply(`⚠️ Pairing code request failed: ${err.message}`);
      }
    },
  },

  {
    name: 'fullphoto',
    category: 'OWNER',
    description: 'Reply to an image to set a full uncropped profile picture for the bot',
    ownerOnly: true,
    async execute({ sock, mek, reply }) {
      const quoted = mek.message?.extendedTextMessage?.contextInfo?.quotedMessage;
      const payload = extractMediaPayload(quoted || mek.message);
      if (!payload || payload.type !== 'image') {
        return reply('💎 Reply to an image with *.fullphoto* to update the bot profile picture.');
      }
      const rawBuffer = await downloadMediaBuffer(payload.media, 'image');
      const squareBuffer = await makeFullSquarePhoto(rawBuffer);
      const botJid = normalizeJid(sock.user?.id || settings.botNumber);
      await sock.updateProfilePicture(botJid, squareBuffer);
      return reply('💎 Bot profile picture updated (full uncropped square).');
    },
  },

  {
    name: 'lastseen',
    category: 'OWNER',
    description: '[on/off|status] Check or toggle last-seen visibility behavior',
    ownerOnly: true,
    async execute({ sock, args, reply }) {
      const arg = (args[0] || 'status').toLowerCase();
      if (arg === 'status') {
        const enabled = store.getToggle('lastSeen');
        const offline = store.getToggle('alwaysOffline');
        return reply(
          `👁️ *Last Seen Status*\n• Visibility: *${enabled ? 'Visible (All)' : 'Hidden (None)'}*\n• Always Offline Stealth: *${offline ? 'ON' : 'OFF'}*`
        );
      }
      const next = parseToggleArg(args, store.getToggle('lastSeen'));
      store.setToggle('lastSeen', next);
      try {
        if (typeof sock.updateLastSeenPrivacy === 'function') {
          await sock.updateLastSeenPrivacy(next ? 'all' : 'none');
        }
      } catch {}
      return reply(`👁️ *Last Seen* privacy set to *${next ? 'Visible (All)' : 'Hidden (None)'}*.`);
    },
  },
];

module.exports = ownerCommands;
