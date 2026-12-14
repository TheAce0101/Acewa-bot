const settings = require('./settings');
process.env.TZ = settings.timezone || 'Africa/Harare';

const {
  default: makeWASocket,
  useMultiFileAuthState,
  DisconnectReason,
  fetchLatestBaileysVersion,
  Browsers,
} = require('@whiskeysockets/baileys');
const { Boom } = require('@hapi/boom');
const pino = require('pino');
const qrcode = require('qrcode-terminal');

const store = require('./lib/store');
const { isOwner, extractDigits, normalizeJid } = require('./lib/permissions');
const { extractMediaPayload, downloadMediaBuffer } = require('./lib/media');
const { extractMessageText, handleCommandMessage } = require('./handler');

const logger = pino({ level: process.env.LOG_LEVEL || 'warn' });

async function startBot() {
  const sessionDir = process.env.SESSION_DIR || './auth_info';
  const { state, saveCreds } = await useMultiFileAuthState(sessionDir);
  const { version } = await fetchLatestBaileysVersion();

  const sock = makeWASocket({
    version,
    logger,
    auth: state,
    browser: Browsers.macOS('Desktop'),
    printQRInTerminal: false,
    markOnlineOnConnect: store.getToggle('alwaysOnline') && !store.getToggle('alwaysOffline'),
  });

  sock.ev.on('creds.update', saveCreds);

  // Optional Pairing Code on first run via PAIRING_NUMBER env
  if (!sock.authState.creds.registered && process.env.PAIRING_NUMBER) {
    const digits = extractDigits(process.env.PAIRING_NUMBER);
    if (digits.length >= 9) {
      setTimeout(async () => {
        try {
          const code = await sock.requestPairingCode(digits);
          console.log(`\n🔑 [A€E-MD] Pairing Code for +${digits}: ${code}\n`);
        } catch (err) {
          console.error('[Pairing Error]:', err.message);
        }
      }, 3000);
    }
  }

  sock.ev.on('connection.update', async (update) => {
    const { connection, lastDisconnect, qr } = update;

    if (qr && !process.env.PAIRING_NUMBER) {
      console.log('\n💎 Scan this QR code to connect A€E-MD (Diamond Tech Core):');
      qrcode.generate(qr, { small: true });
    }

    if (connection === 'open') {
      console.log(`💎 ${settings.botName} (${settings.tagline}) connected successfully!`);

      // Apply startup presence mode
      try {
        if (store.getToggle('alwaysOffline')) {
          await sock.sendPresenceUpdate('unavailable');
        } else if (store.getToggle('alwaysOnline')) {
          await sock.sendPresenceUpdate('available');
        }
      } catch {}

      // Auto-follow configured WhatsApp channel when autoChannelReact is ON
      if (
        store.getToggle('autoChannelReact') &&
        settings.channelJid &&
        !settings.channelJid.includes('XXXXXXXX')
      ) {
        try {
          if (typeof sock.newsletterFollow === 'function') {
            await sock.newsletterFollow(settings.channelJid);
          }
        } catch (err) {
          console.warn('[Channel Follow]:', err.message);
        }
      }
    }

    if (connection === 'close') {
      const statusCode = new Boom(lastDisconnect?.error)?.output?.statusCode;
      const shouldReconnect = statusCode !== DisconnectReason.loggedOut;
      console.log(`[Connection Closed] Code: ${statusCode}. Reconnecting: ${shouldReconnect}`);
      if (shouldReconnect) {
        setTimeout(() => startBot(), 2500);
      } else {
        console.log('⚠️ Logged out. Delete ./auth_info and restart to link again.');
      }
    }
  });

  // --- Incoming Messages, Stealth Automations, Anti-Delete & Commands ---
  sock.ev.on('messages.upsert', async ({ messages, type }) => {
    if (type !== 'notify' && type !== 'append') return;

    for (const mek of messages) {
      try {
        if (!mek?.message) continue;
        const startTime = Date.now();
        const chatJid = mek.key.remoteJid;
        if (!chatJid) continue;

        // 1. Handle Channel Newsletter Posts (.autochannelreact)
        if (chatJid.endsWith('@newsletter')) {
          if (
            store.getToggle('autoChannelReact') &&
            (!settings.channelJid || settings.channelJid.includes('XXXXXXXX') || chatJid === settings.channelJid)
          ) {
            const emojis = settings.autoChannelReactEmojis || ['❤️', '⚡', '👍'];
            const emoji = emojis[Math.floor(Math.random() * emojis.length)];
            try {
              if (typeof sock.newsletterReactMessage === 'function' && mek.key.server_id) {
                await sock.newsletterReactMessage(chatJid, mek.key.server_id, emoji);
              } else {
                await sock.sendMessage(chatJid, { react: { text: emoji, key: mek.key } });
              }
            } catch {}
          }
          continue;
        }

        // 2. Handle Status Broadcasts (.autostatus & cache for .antideletestatus / .silentsavestatus)
        if (chatJid === 'status@broadcast') {
          store.cacheMessage(mek);
          if (store.getToggle('autoStatus') && !store.getToggle('alwaysOffline')) {
            try {
              await sock.readMessages([mek.key]);
            } catch {}
          }
          continue;
        }

        // 3. Handle Deleted Message Revocations (.antidelete / .antideletestatus)
        const proto = mek.message.protocolMessage;
        if (proto && proto.type === 0 && proto.key?.id) {
          const ownerDm = `${settings.ownerNumber}@s.whatsapp.net`;
          const deletedId = proto.key.id;

          if (proto.key.remoteJid === 'status@broadcast' && store.getToggle('antiDeleteStatus')) {
            const cachedSt = store.getCachedStatus(deletedId);
            if (cachedSt) {
              const payload = extractMediaPayload(cachedSt.message);
              if (payload) {
                const buf = await downloadMediaBuffer(payload.media, payload.type);
                await sock.sendMessage(ownerDm, {
                  [payload.type === 'video' ? 'video' : 'image']: buf,
                  caption: `💎 *Recovered Deleted Status*\n${payload.caption || ''}`.trim(),
                });
              } else {
                const txt = extractMessageText(cachedSt.message);
                if (txt) {
                  await sock.sendMessage(ownerDm, { text: `💎 *Recovered Deleted Status:*\n\n${txt}` });
                }
              }
            }
          } else if (store.getToggle('antiDelete')) {
            const cached = store.getCachedMessage(deletedId);
            if (cached) {
              // Forward cleanly to owner DM without exposing original chat/group metadata
              const payload = extractMediaPayload(cached.message);
              if (payload && (payload.type === 'image' || payload.type === 'video' || payload.type === 'audio')) {
                const buf = await downloadMediaBuffer(payload.media, payload.type);
                if (payload.type === 'audio') {
                  await sock.sendMessage(ownerDm, { audio: buf, mimetype: 'audio/mp4' });
                } else {
                  await sock.sendMessage(ownerDm, {
                    [payload.type]: buf,
                    caption: `💎 *Recovered Deleted Message*\n${payload.caption || ''}`.trim(),
                  });
                }
              } else {
                const recoveredText = extractMessageText(cached.message);
                if (recoveredText) {
                  await sock.sendMessage(ownerDm, {
                    text: `💎 *Recovered Deleted Message:*\n\n${recoveredText}`,
                  });
                }
              }
            }
          }
          continue;
        }

        // Cache normal messages for antidelete recovery
        store.cacheMessage(mek);

        const isGroup = chatJid.endsWith('@g.us');
        const senderJid = mek.key.fromMe
          ? normalizeJid(sock.user?.id || settings.botNumber)
          : normalizeJid(mek.key.participant || chatJid);
        const ownerDm = `${settings.ownerNumber}@s.whatsapp.net`;
        const senderIsOwner = isOwner(senderJid, sock);
        const body = extractMessageText(mek.message);

        // 4. Stealth Mode Presence & Read Receipts
        const offline = store.getToggle('alwaysOffline');
        if (offline) {
          try {
            await sock.sendPresenceUpdate('unavailable', chatJid);
          } catch {}
        } else {
          if (store.getToggle('alwaysOnline')) {
            try {
              await sock.sendPresenceUpdate('available', chatJid);
            } catch {}
          }
          if (store.getToggle('autoBlue') && !mek.key.fromMe) {
            try {
              await sock.readMessages([mek.key]);
            } catch {}
          }
        }

        if (store.getToggle('autoTyping') && !offline && !mek.key.fromMe) {
          try {
            await sock.sendPresenceUpdate('composing', chatJid);
          } catch {}
        } else if (store.getToggle('autoRecording') && !offline && !mek.key.fromMe) {
          try {
            await sock.sendPresenceUpdate('recording', chatJid);
          } catch {}
        }

        // 5. AutoCrown (👑 reaction on owner messages in connected chats)
        if (store.getToggle('autoCrown') && senderIsOwner) {
          try {
            await sock.sendMessage(chatJid, { react: { text: '👑', key: mek.key } });
          } catch {}
        } else if (store.getToggle('autoReact') && !mek.key.fromMe && !body.startsWith(settings.prefix)) {
          const pool = settings.autoReactEmojis || ['💎', '⚡', '👑'];
          const pick = pool[Math.floor(Math.random() * pool.length)];
          try {
            await sock.sendMessage(chatJid, { react: { text: pick, key: mek.key } });
          } catch {}
        }

        // 6. Silent View-Once Save on Owner Reply (with any text/emoji excluding .vv)
        const ctxInfo = mek.message?.extendedTextMessage?.contextInfo;
        const quoted = ctxInfo?.quotedMessage;
        if (senderIsOwner && quoted && body.trim().toLowerCase() !== `${settings.prefix}vv`) {
          const quotedPayload = extractMediaPayload(quoted);
          if (quotedPayload?.isViewOnce) {
            try {
              const buffer = await downloadMediaBuffer(quotedPayload.media, quotedPayload.type);
              const caption = `💎 *Silent View-Once Saved*\n${quotedPayload.caption || ''}`.trim();
              if (quotedPayload.type === 'image') {
                await sock.sendMessage(ownerDm, { image: buffer, caption });
              } else if (quotedPayload.type === 'video') {
                await sock.sendMessage(ownerDm, { video: buffer, caption });
              } else if (quotedPayload.type === 'audio') {
                await sock.sendMessage(ownerDm, { audio: buffer, mimetype: 'audio/mp4', ptt: true });
              }
            } catch (err) {
              console.warn('[Silent VV]:', err.message);
            }
          }
        }

        // 7. Silent Status Save when Owner replies directly to a status@broadcast item
        if (senderIsOwner && ctxInfo?.remoteJid === 'status@broadcast' && quoted && !body.startsWith(settings.prefix)) {
          const stPayload = extractMediaPayload(quoted);
          if (stPayload) {
            try {
              const buf = await downloadMediaBuffer(stPayload.media, stPayload.type);
              await sock.sendMessage(ownerDm, {
                [stPayload.type === 'video' ? 'video' : 'image']: buf,
                caption: `💎 *Silent Status Saved*\n${stPayload.caption || ''}`.trim(),
              });
            } catch {}
          }
        }

        // 8. Channel Forward Protection (.antichannelfwd)
        if (
          store.getToggle('antiChannelFwd') &&
          !senderIsOwner &&
          ctxInfo?.forwardedNewsletterMessageInfo &&
          isGroup
        ) {
          try {
            await sock.sendMessage(chatJid, { delete: mek.key });
          } catch {}
          continue;
        }

        // 9. Group Moderation (Anti-Link, Anti-Spam, Anti-Bot)
        if (isGroup && !mek.key.fromMe && !senderIsOwner) {
          const groupCfg = store.getGroupConfig(chatJid);

          if (groupCfg.antilink && /(https?:\/\/|chat\.whatsapp\.com\/)/i.test(body)) {
            try {
              await sock.sendMessage(chatJid, { delete: mek.key });
              await sock.sendMessage(chatJid, {
                text: `🛡️ *Anti-Link Active:* Links are not permitted here, @${senderJid.split('@')[0]}.`,
                mentions: [senderJid],
              });
            } catch {}
            continue;
          }

          if (groupCfg.antispam) {
            const count = store.recordMessageRate(chatJid, senderJid);
            if (count >= 6) {
              try {
                await sock.sendMessage(chatJid, { delete: mek.key });
              } catch {}
              continue;
            }
          }

          if (groupCfg.antibot && mek.key.id?.startsWith('BAE5') && mek.key.id.length === 16) {
            try {
              await sock.sendMessage(chatJid, { delete: mek.key });
            } catch {}
            continue;
          }
        }

        // 10. Command Execution
        if (body.startsWith(settings.prefix || '.')) {
          await handleCommandMessage({ sock, mek, body, startTime });
        }
      } catch (err) {
        console.error('[messages.upsert Error]:', err);
      }
    }
  });

  // --- Group Goodbye (.goodbye) ---
  sock.ev.on('group-participants.update', async (event) => {
    try {
      if (event.action !== 'remove') return;
      const cfg = store.getGroupConfig(event.id);
      if (!cfg.goodbye) return;
      for (const participant of event.participants || []) {
        await sock.sendMessage(event.id, {
          text: `👋 Goodbye @${participant.split('@')[0]}. Safe travels from *${settings.botName}*!`,
          mentions: [participant],
        });
      }
    } catch (err) {
      console.warn('[Goodbye Error]:', err.message);
    }
  });

  // --- Anti-Call (.anticall) ---
  sock.ev.on('call', async (calls) => {
    if (!store.getToggle('antiCall')) return;
    for (const call of calls) {
      if (call.status === 'offer') {
        try {
          await sock.rejectCall(call.id, call.from);
          await sock.sendMessage(call.from, {
            text: `📵 *${settings.botName} Anti-Call:* Calls are automatically declined. Please send a message instead.`,
          });
        } catch {}
      }
    }
  });

  // --- Anti-Block Tracking (.antiblock) ---
  sock.ev.on('blocklist.update', async ({ blocklist, type }) => {
    if (!store.getToggle('antiBlock')) return;
    store.logBlockEvent({ type, blocklist });
    const ownerDm = `${settings.ownerNumber}@s.whatsapp.net`;
    try {
      await sock.sendMessage(ownerDm, {
        text: `🛡️ *Anti-Block Event:* ${type} — ${(blocklist || []).join(', ')}`,
      });
    } catch {}
  });
}

startBot().catch((err) => {
  console.error('Fatal Bot Startup Error:', err);
  process.exit(1);
});
