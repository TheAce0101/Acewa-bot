/**
 * ============================================================================
 * A€E-MD (Diamond Tech Core) — Centralized Bot Configuration
 * ============================================================================
 * Edit the values in this block to customize your bot identity, owner JIDs,
 * channel auto-react settings, currency name, media assets, and default toggles.
 */

require('dotenv').config();

const settings = {
  // --- Core Identity ---
  botName: 'A€E-MD',
  styledBotName: '𝐀€𝐄-𝐌𝐃',
  tagline: 'Diamond Tech Core',
  prefix: '.',
  timezone: process.env.TZ || 'Africa/Harare',

  // --- Owner & Bot Numbers ---
  ownerName: 'Tinashe Muchoza',
  ownerAlias: 'A€E',
  ownerNumber: '263776911186',       // International format without '+'
  ownerLocalNumber: '0776911186',    // Local format displayed in .menu & .owner
  botNumber: '263789421909',         // Linked WhatsApp bot number
  botLocalNumber: '0789421909',

  // Additional owner JIDs allowed full owner privileges
  ownerJids: [
    '263776911186@s.whatsapp.net',
    '0776911186@s.whatsapp.net',
  ],

  // Explicitly authorized users who can bypass .private on mode
  authorizedJids: [],

  // --- Brand Media Assets ---
  menuImage: './assets/pp.png',               // Used by .menu
  aliveImage: './assets/pp.png',              // Used by .alive
  ownerImage: './assets/pp.png',              // Used by .owner card
  downloadsBgImage: './assets/pp.png',        // Used as downloads background/thumbnail
  profileImage: './assets/pp.png',

  // --- Access Control Mode ---
  // false = Public (everyone except banned users)
  // true  = Private (owner & authorized users only; toggle via .private on/off)
  privateMode: false,

  // --- Channel & Reactions ---
  // Replace with your own WhatsApp Channel JID (e.g., 120363XXXXXXXXXX@newsletter)
  channelJid: '120363XXXXXXXXXX@newsletter',
  autoChannelReactEmojis: ['❤️', '⚡', '👍'],
  autoReactEmojis: ['💎', '⚡', '👑', '🔥', '✨'],

  // --- Economy / Wheel of Fortune (.fortune & .give) ---
  defaultCurrency: 'Diamonds',
  startingBalance: 250,
  spinCost: 25,

  // --- Default Automation Toggles (persisted at runtime in data/state.json) ---
  toggles: {
    alwaysOnline: true,
    alwaysOffline: false,
    autoCrown: true,
    autoStatus: false,
    autoTyping: false,
    autoRecording: false,
    autoBlue: false,
    autoReact: false,
    autoChannelReact: false,
    antiCall: false,
    antiDelete: true,
    antiChannelFwd: false,
    antiDeleteStatus: false,
    antiBlock: false,
    lastSeen: true,
  },

  // --- AI Assistant (.ai) ---
  // Configured via .env (never hardcode real secrets here)
  aiApiKey: process.env.AI_API_KEY || '',
  aiApiBase: process.env.AI_API_BASE || 'https://api.openai.com/v1',
  aiModel: process.env.AI_MODEL || 'gpt-4o-mini',
};

module.exports = settings;
