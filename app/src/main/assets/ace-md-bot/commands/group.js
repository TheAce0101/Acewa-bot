const settings = require('../settings');
const store = require('../lib/store');
const { resolveTargetJid } = require('../lib/permissions');
const { extractMediaPayload, downloadMediaBuffer, makeFullSquarePhoto } = require('../lib/media');

function parseToggleArg(args, current) {
  const arg = (args[0] || '').toLowerCase();
  if (arg === 'on' || arg === 'enable') return true;
  if (arg === 'off' || arg === 'disable') return false;
  return !current;
}

function makeGroupToggle(name, flagKey, description) {
  return {
    name,
    category: 'GROUP',
    description,
    groupOnly: true,
    adminOnly: true,
    async execute({ mek, args, reply }) {
      const groupJid = mek.key.remoteJid;
      const cfg = store.getGroupConfig(groupJid);
      const next = parseToggleArg(args, cfg[flagKey]);
      store.setGroupFlag(groupJid, flagKey, next);
      return reply(`👥 *Group Setting Updated:* *.${name}* is now *${next ? 'ON ✅' : 'OFF ❌'}*`);
    },
  };
}

const groupCommands = [
  makeGroupToggle('goodbye', 'goodbye', '[on/off] Toggle goodbye messages when members leave'),
  makeGroupToggle('antilink', 'antilink', '[on/off] Toggle anti-link detection/moderation in groups'),
  makeGroupToggle('antibot', 'antibot', '[on/off] Toggle protection/detection against other bots'),
  makeGroupToggle('antispam', 'antispam', '[on/off] Toggle anti-spam protection in groups'),

  {
    name: 'deletebot',
    category: 'GROUP',
    description: 'Reply to a bot/target message in a group to delete it',
    groupOnly: true,
    adminOnly: true,
    async execute({ sock, mek, reply }) {
      const ctxInfo = mek.message?.extendedTextMessage?.contextInfo;
      if (!ctxInfo?.stanzaId) {
        return reply('👥 Reply to the message you want to delete with *.deletebot*.');
      }
      const deleteKey = {
        remoteJid: mek.key.remoteJid,
        fromMe: ctxInfo.participant === sock.user?.id,
        id: ctxInfo.stanzaId,
        participant: ctxInfo.participant,
      };
      try {
        await sock.sendMessage(mek.key.remoteJid, { delete: deleteKey });
      } catch (err) {
        await reply(`⚠️ Could not delete message (ensure bot is group admin): ${err.message}`);
      }
    },
  },

  {
    name: 'warn',
    category: 'GROUP',
    description: 'Warn a group member and track warning counts (.warn @user [reason])',
    groupOnly: true,
    adminOnly: true,
    async execute({ sock, mek, args, reply }) {
      const target = resolveTargetJid(mek, args);
      if (!target) {
        return reply('👥 Usage: *.warn @user [reason]*');
      }
      const reason = args.filter((a) => !a.startsWith('@')).join(' ').trim() || 'Breaking group rules';
      const record = store.addWarning(mek.key.remoteJid, target, reason);
      const tag = `@${target.split('@')[0]}`;

      await sock.sendMessage(
        mek.key.remoteJid,
        {
          text: `⚠️ *Warning Issued*\n• User: ${tag}\n• Reason: ${reason}\n• Total Warnings: *${record.count}/3*`,
          mentions: [target],
        },
        { quoted: mek }
      );

      if (record.count >= 3) {
        try {
          await sock.groupParticipantsUpdate(mek.key.remoteJid, [target], 'remove');
          await reply(`🚫 ${tag} reached 3 warnings and was removed from the group.`);
        } catch {
          await reply(`⚠️ ${tag} reached 3 warnings. Promote the bot to admin to auto-remove.`);
        }
      }
    },
  },

  {
    name: 'fullgroupphoto',
    category: 'GROUP',
    description: 'Reply to an image in a group to set a full uncropped group icon',
    groupOnly: true,
    adminOnly: true,
    botAdminRequired: true,
    async execute({ sock, mek, reply }) {
      const quoted = mek.message?.extendedTextMessage?.contextInfo?.quotedMessage;
      const payload = extractMediaPayload(quoted || mek.message);
      if (!payload || payload.type !== 'image') {
        return reply('👥 Reply to an image with *.fullgroupphoto* to set the group icon.');
      }
      const rawBuffer = await downloadMediaBuffer(payload.media, 'image');
      const squareBuffer = await makeFullSquarePhoto(rawBuffer);
      await sock.updateProfilePicture(mek.key.remoteJid, squareBuffer);
      return reply('💎 Group profile icon updated (full uncropped square).');
    },
  },
];

module.exports = groupCommands;
