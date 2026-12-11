# 💎 A€E-MD — Diamond Tech Core

A clean, modular, production-ready WhatsApp multi-device bot built with **Node.js** and **`@whiskeysockets/baileys`**.

- **Owner:** Tinashe Muchoza (`A€E`) — `0776911186` (`263776911186`)
- **Prefix:** `.`
- **Default Mode:** Public (`privateMode: false`, toggleable via `.private on` / `.private off`)
- **Timezone:** `Africa/Harare`

---

## 📁 Project Structure

```text
ACE-MD/
├── index.js                 # Main entry point, Baileys socket, reconnects & event middleware
├── handler.js               # Command router, pre-reply reactions & access middleware
├── settings.js              # Centralized configuration block (edit manually here)
├── package.json             # Dependencies & npm start script
├── .env.example             # Optional environment variables (PAIRING_NUMBER, AI_API_KEY)
├── assets/
│   ├── menu_image.jpg       # Branded image sent with .menu and .alive
│   ├── henz.jpg             # Downloads background & thumbnail artwork
│   ├── june_repo.jpg        # Secondary crest artwork
│   └── pp.png               # Bot profile photo asset
├── lib/
│   ├── permissions.js       # .private mode, owner JID matching & ban/unban checks
│   ├── store.js             # Lightweight JSON persistence (data/state, warnings, bans, fortune)
│   └── media.js             # View-Once unwrapping, status media download & full-photo helper
└── commands/
    ├── owner.js             # Owner stealth, automation, VV, ban & pairing commands
    ├── bot.js               # .owner, .alive, .menu, .love, .fortune (.spin)
    ├── group.js             # Group moderation & .fullgroupphoto
    ├── ai.js                # .ai assistant with graceful unconfigured fallback
    └── downloader.js        # .song, .video, .wallpaper, .angel, .give
```

---

## 🚀 Quick Setup

1. **Install Node.js 18+**
2. **Install dependencies:**
   ```bash
   npm install
   ```
3. **Configure `settings.js` (optional `.env`):**
   - Review `ownerName`, `ownerNumber`, `ownerJids`, `channelJid`, and `privateMode` at the top of `settings.js`.
   - Copy `.env.example` to `.env` if you want to set `PAIRING_NUMBER` or `AI_API_KEY`.
4. **Start the bot:**
   ```bash
   npm start
   ```
   Scan the QR code in your terminal or link via pairing code (`PAIRING_NUMBER` in `.env` or `.pair <number>`).

---

## 📜 Command Reference

### 👑 Owner Commands
- `.alwaysonline [on/off]` — Keep presence permanently `"Online"` (disables `alwaysoffline`).
- `.alwaysoffline [on/off]` — Stealth offline mode: hide online status, blue ticks & status receipts (disables `alwaysonline`).
- `.autocrown [on/off]` — Auto-react with `👑` on owner messages.
- `.autostatus [on/off]` — Auto-view WhatsApp statuses.
- `.autotyping [on/off]` / `.autorecording [on/off]` — Fake typing/recording presence.
- `.autoblue [on/off]` — Auto-send blue ticks (ignored if `alwaysoffline` is active).
- `.autoreact [on/off]` — Auto-react to incoming messages.
- `.autochannelreact [on/off]` — Auto-follow `settings.channelJid` & react to posts (`❤️`/`⚡`/`👍`).
- `.anticall [on/off]` — Automatically reject incoming calls.
- `.antidelete [on/off]` / `.antideletestatus [on/off]` — Forward deleted messages/statuses to owner DM.
- `.antichannelfwd [on/off]` — Delete forwarded channel posts in groups.
- `.silentsavestatus` — Reply to a status to silently save it to owner DM.
- `.vv` — Reply to View-Once media to reveal it publicly.
- `.silentsavevv` — Reply to View-Once media (or reply with any text/emoji) to silently send it to owner DM.
- `.ban <@user|number>` / `.unban <@user|number>` — Ban or unban users.
- `.antiblock [on/off]` — Track blocklist changes.
- `.private [on/off]` — Switch between Private (owner/authorized only) and Public mode.
- `.pair <phone_number>` — Generate a WhatsApp pairing code.
- `.fullphoto` — Reply to an image to set an uncropped bot profile picture.
- `.lastseen [on/off|status]` — Check or toggle last-seen privacy.

### 💻 Bot & Game Commands
- `.owner` — Display owner contact details.
- `.alive` — Show online status, runtime & response speed.
- `.menu` — Render the styled **A€E-MD** Diamond Tech Core menu.
- `.love <Sender> | <Receiver>` — Live-edit one message through 5 romantic stages and finish with `❤️`.
- `.fortune` (alias `.spin`) — Wheel of Fortune game with persistent `data/fortune.json` scores, `.fortune balance`, and `.fortune top`.

### 👥 Group Commands
- `.goodbye [on/off]`, `.antilink [on/off]`, `.antibot [on/off]`, `.antispam [on/off]`
- `.deletebot` — Delete a replied target message.
- `.warn <@user> [reason]` — Warn a member (auto-removes at 3 warnings if bot is admin).
- `.fullgroupphoto` — Set an uncropped group icon.

### 🤖 AI & 📥 Downloader / Economy
- `.ai <prompt>` — Reacts `🤖` and answers using configured `AI_API_KEY` (with graceful fallback).
- `.song <query|link>` — Reacts `🎼` and downloads audio/song directly.
- `.video <query|link>` — Reacts `🎬` and downloads video media directly.
- `.wallpaper <query>` — Reacts `🤡` and sends wallpaper images.
- `.angel` — Reacts `💎` and sends anime/aesthetic wallpapers.
- `.give <@user|number> <amount|item> [note]` — Transfer currency or gift items cleanly.
