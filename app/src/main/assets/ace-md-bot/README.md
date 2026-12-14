# 💎 𝐀€𝐄-𝐌𝐃 — Diamond Tech Core

A complete, modular WhatsApp multi-device bot built with **Node.js** and **`@whiskeysockets/baileys`**, tailored for **Android / Termux** and ready to package/export as a `.zip` archive.

- **Owner:** Tinashe Muchoza (`A€E`) — `0776911186` (`263776911186`)
- **Bot Number:** `0789421909` (`263789421909`)
- **Prefix:** `.`
- **Default Mode:** Public (`privateMode: false`, toggleable via `.private on` / `.private off`)
- **Timezone:** `Africa/Harare` (`process.env.TZ = 'Africa/Harare'`)

---

## 📁 Project Structure

```text
ACE-MD/
├── index.js                 # Main entry point, Baileys socket (./auth_info), reconnects & middleware
├── handler.js               # Dynamic command router, pre-reply reactions & access middleware
├── settings.js              # Centralized configuration block (edit manually here)
├── package.json             # Dependencies & npm start script
├── .env.example             # Optional environment variables (TZ, PAIRING_NUMBER, AI_API_KEY)
├── .gitignore               # Ignores node_modules/, auth_info/, and .env
├── assets/
│   └── pp.png               # Branded image used by .menu, .alive, .owner & download backgrounds
├── data/
│   ├── state.json           # Persisted bot toggles, group rules & authorized JIDs
│   └── fortune.json         # Persistent Wheel of Fortune balances & leaderboard
├── lib/
│   ├── permissions.js       # .private mode, owner JID matching & ban/unban checks
│   ├── store.js             # Lightweight JSON persistence helper
│   └── media.js             # View-Once unwrapping, status media download & uncropped photo helper
└── commands/
    ├── owner.js             # 23 Owner automation, stealth, View-Once, ban & pairing commands
    ├── bot.js               # .owner, .alive, .menu, 5-stage .love & .fortune (.spin)
    ├── group.js             # Group moderation (.goodbye, .antilink, .warn, .deletebot, .fullgroupphoto)
    ├── ai.js                # .ai command with 🤖 pre-reaction & graceful fallback
    └── downloader.js        # .song (🎼), .wallpaper (🤡), .angel (💎), .video (🎬) & .give
```

---

## 📱 Termux / Android Setup

1. **Install Node.js & Git in Termux:**
   ```bash
   pkg update && pkg upgrade -y
   pkg install nodejs git unzip -y
   ```
2. **Extract the exported `.zip` and enter the folder:**
   ```bash
   unzip ACE-MD-DiamondTechCore.zip
   cd ACE-MD
   ```
3. **Install dependencies:**
   ```bash
   npm install
   ```
4. **Configure `settings.js` (optional `.env`):**
   - Review `ownerName`, `ownerNumber`, `ownerJids`, `channelJid`, and `privateMode` at the top of `settings.js`.
   - Copy `.env.example` to `.env` if you want to set `PAIRING_NUMBER` or `AI_API_KEY`.
5. **Start the bot:**
   ```bash
   npm start
   ```
   Scan the QR code or use `PAIRING_NUMBER` / `.pair <phone_number>` to save your session in `./auth_info`.

---

## 📦 Creating a `.zip` Archive

```bash
zip -r ACE-MD.zip ACE-MD -x "ACE-MD/node_modules/*" "ACE-MD/auth_info/*" "ACE-MD/.env"
```

---

## 📜 Agreed Command Set (41 Commands)

- **OWNER (23):** `.alwaysonline`, `.alwaysoffline`, `.autocrown`, `.autostatus`, `.autotyping`, `.autorecording`, `.autoblue`, `.autoreact`, `.autochannelreact`, `.anticall`, `.antidelete`, `.antichannelfwd`, `.antideletestatus`, `.silentsavestatus`, `.vv`, `.silentsavevv`, `.ban`, `.unban`, `.antiblock`, `.private`, `.pair`, `.fullphoto`, `.lastseen`
- **BOT & GAME (5):** `.owner`, `.alive`, `.menu`, `.love`, `.fortune` (alias `.spin`)
- **GROUP (7):** `.goodbye`, `.antilink`, `.deletebot`, `.warn`, `.antibot`, `.antispam`, `.fullgroupphoto`
- **AI (1):** `.ai`
- **DOWNLOADER & GIVE (5):** `.song` (sole audio/song downloader), `.wallpaper`, `.angel`, `.video`, `.give`
