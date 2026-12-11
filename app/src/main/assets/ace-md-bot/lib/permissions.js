const settings = require('../settings');
const store = require('./store');

/**
 * Strip device suffixes and normalize Zimbabwe local (077...) or international numbers.
 */
function extractDigits(input = '') {
  const base = String(input).split('@')[0].split(':')[0];
  let digits = base.replace(/\D/g, '');
  if (digits.startsWith('0') && digits.length === 10) {
    // Convert local 0776911186 -> 263776911186
    digits = '263' + digits.slice(1);
  }
  return digits;
}

function normalizeJid(input = '') {
  if (!input) return '';
  if (input.endsWith('@g.us') || input.endsWith('@newsletter') || input === 'status@broadcast') {
    return input;
  }
  const digits = extractDigits(input);
  return digits ? `${digits}@s.whatsapp.net` : input;
}

function getOwnerDigitsSet() {
  const set = new Set();
  if (settings.ownerNumber) set.add(extractDigits(settings.ownerNumber));
  if (settings.ownerLocalNumber) set.add(extractDigits(settings.ownerLocalNumber));
  if (settings.botNumber) set.add(extractDigits(settings.botNumber));
  for (const jid of settings.ownerJids || []) {
    const d = extractDigits(jid);
    if (d) set.add(d);
  }
  return set;
}

function isOwner(senderJid, sock = null) {
  if (!senderJid) return false;
  const senderDigits = extractDigits(senderJid);
  if (!senderDigits) return false;
  if (getOwnerDigitsSet().has(senderDigits)) return true;
  if (sock?.user?.id && extractDigits(sock.user.id) === senderDigits) return true;
  return false;
}

function isAuthorized(senderJid, sock = null) {
  if (isOwner(senderJid, sock)) return true;
  const normalized = normalizeJid(senderJid);
  const state = store.getState();
  const authList = [
    ...(settings.authorizedJids || []),
    ...(state.authorizedJids || []),
  ].map(normalizeJid);
  return authList.includes(normalized);
}

/**
 * Resolve a target user JID from mentions, quoted reply, or raw number argument.
 */
function resolveTargetJid(mek, args = []) {
  const ctx = mek.message?.extendedTextMessage?.contextInfo;
  if (ctx?.mentionedJid?.length) {
    return normalizeJid(ctx.mentionedJid[0]);
  }
  if (ctx?.participant) {
    return normalizeJid(ctx.participant);
  }
  if (args.length > 0) {
    const digits = extractDigits(args[0]);
    if (digits.length >= 9) {
      return `${digits}@s.whatsapp.net`;
    }
  }
  return null;
}

/**
 * Centralized permission & .private mode middleware.
 * Returns { allowed: boolean, reason?: string, silent?: boolean }
 */
function checkAccess({ senderJid, isGroup, isGroupAdmin, isBotAdmin, command, sock }) {
  const owner = isOwner(senderJid, sock);
  const authorized = isAuthorized(senderJid, sock);
  const normalizedSender = normalizeJid(senderJid);

  // 1. Banned users are silently blocked (owners cannot be banned)
  if (!owner && store.isBanned(normalizedSender)) {
    return { allowed: false, silent: true, reason: 'banned' };
  }

  // 2. Private Mode Enforcement (.private on)
  // Only bot owner and explicitly authorized users can run ANY command
  if (store.isPrivateMode() && !owner && !authorized) {
    return { allowed: false, silent: true, reason: 'private_mode' };
  }

  // 3. Owner-only command guard
  if (command.ownerOnly && !owner) {
    return {
      allowed: false,
      silent: false,
      reason: `👑 *Access Denied:* Only *${settings.ownerName}* (${settings.ownerLocalNumber}) can use *.${command.name}*.`,
    };
  }

  // 4. Group-only command guard
  if (command.groupOnly && !isGroup) {
    return {
      allowed: false,
      silent: false,
      reason: `👥 *Group Only:* *.${command.name}* can only be used inside a WhatsApp group.`,
    };
  }

  // 5. Group Admin guard
  if (command.adminOnly && isGroup && !isGroupAdmin && !owner) {
    return {
      allowed: false,
      silent: false,
      reason: `🛡️ *Admin Required:* You must be a group admin to run *.${command.name}*.`,
    };
  }

  // 6. Bot Admin guard
  if (command.botAdminRequired && isGroup && !isBotAdmin) {
    return {
      allowed: false,
      silent: false,
      reason: `⚙️ *Bot Admin Required:* Promote *${settings.botName}* to group admin first.`,
    };
  }

  return { allowed: true };
}

module.exports = {
  extractDigits,
  normalizeJid,
  isOwner,
  isAuthorized,
  resolveTargetJid,
  checkAccess,
};
