const fs = require('fs');
const path = require('path');
const settings = require('../settings');

const DATA_DIR = path.join(__dirname, '..', 'data');
const STATE_FILE = path.join(DATA_DIR, 'state.json');
const WARNINGS_FILE = path.join(DATA_DIR, 'warnings.json');
const FORTUNE_FILE = path.join(DATA_DIR, 'fortune.json');
const BANS_FILE = path.join(DATA_DIR, 'bans.json');

function ensureDataDir() {
  if (!fs.existsSync(DATA_DIR)) {
    fs.mkdirSync(DATA_DIR, { recursive: true });
  }
}

function readJson(filePath, fallback) {
  ensureDataDir();
  try {
    if (!fs.existsSync(filePath)) {
      fs.writeFileSync(filePath, JSON.stringify(fallback, null, 2), 'utf8');
      return JSON.parse(JSON.stringify(fallback));
    }
    const raw = fs.readFileSync(filePath, 'utf8');
    return raw.trim() ? JSON.parse(raw) : JSON.parse(JSON.stringify(fallback));
  } catch (err) {
    console.error(`[Store] Failed reading ${path.basename(filePath)}:`, err.message);
    return JSON.parse(JSON.stringify(fallback));
  }
}

function writeJson(filePath, data) {
  ensureDataDir();
  try {
    fs.writeFileSync(filePath, JSON.stringify(data, null, 2), 'utf8');
  } catch (err) {
    console.error(`[Store] Failed writing ${path.basename(filePath)}:`, err.message);
  }
}

// In-memory LRU-like cache for deleted message recovery & spam tracking
const messageCache = new Map();
const statusCache = new Map();
const spamTracker = new Map();
const MAX_CACHE_ITEMS = 500;

function getDefaultState() {
  return {
    privateMode: Boolean(settings.privateMode),
    toggles: { ...settings.toggles },
    authorizedJids: [...(settings.authorizedJids || [])],
    groups: {},
    blockedLog: [],
  };
}

let state = null;
function getState() {
  if (!state) {
    const saved = readJson(STATE_FILE, getDefaultState());
    state = {
      ...getDefaultState(),
      ...saved,
      toggles: { ...settings.toggles, ...(saved.toggles || {}) },
      groups: saved.groups || {},
      authorizedJids: saved.authorizedJids || [],
      blockedLog: saved.blockedLog || [],
    };
  }
  return state;
}

function saveState() {
  if (state) writeJson(STATE_FILE, state);
}

function getToggle(key) {
  const s = getState();
  return Boolean(s.toggles[key]);
}

function setToggle(key, value) {
  const s = getState();
  s.toggles[key] = Boolean(value);
  // Mutual exclusion for online/offline stealth modes
  if (key === 'alwaysOnline' && value === true) {
    s.toggles.alwaysOffline = false;
  } else if (key === 'alwaysOffline' && value === true) {
    s.toggles.alwaysOnline = false;
  }
  saveState();
  return s.toggles[key];
}

function isPrivateMode() {
  return Boolean(getState().privateMode);
}

function setPrivateMode(value) {
  const s = getState();
  s.privateMode = Boolean(value);
  saveState();
  return s.privateMode;
}

function getGroupConfig(groupJid) {
  const s = getState();
  if (!s.groups[groupJid]) {
    s.groups[groupJid] = {
      goodbye: false,
      antilink: false,
      antibot: false,
      antispam: false,
    };
    saveState();
  }
  return s.groups[groupJid];
}

function setGroupFlag(groupJid, flag, value) {
  const cfg = getGroupConfig(groupJid);
  cfg[flag] = Boolean(value);
  saveState();
  return cfg[flag];
}

// --- Bans ---
function getBans() {
  return readJson(BANS_FILE, { banned: [] });
}

function isBanned(jid) {
  const { banned } = getBans();
  return banned.includes(jid);
}

function banJid(jid) {
  const data = getBans();
  if (!data.banned.includes(jid)) {
    data.banned.push(jid);
    writeJson(BANS_FILE, data);
  }
}

function unbanJid(jid) {
  const data = getBans();
  data.banned = data.banned.filter((item) => item !== jid);
  writeJson(BANS_FILE, data);
}

// --- Warnings ---
function addWarning(groupJid, userJid, reason) {
  const data = readJson(WARNINGS_FILE, {});
  if (!data[groupJid]) data[groupJid] = {};
  if (!data[groupJid][userJid]) data[groupJid][userJid] = { count: 0, reasons: [] };
  data[groupJid][userJid].count += 1;
  data[groupJid][userJid].reasons.push({
    reason: reason || 'Rule violation',
    at: new Date().toISOString(),
  });
  writeJson(WARNINGS_FILE, data);
  return data[groupJid][userJid];
}

// --- Fortune Wheel & Economy (data/fortune.json) ---
function getFortuneStore() {
  return readJson(FORTUNE_FILE, { users: {} });
}

function getUserFortune(jid, displayName = '') {
  const storeData = getFortuneStore();
  if (!storeData.users[jid]) {
    storeData.users[jid] = {
      name: displayName || jid.split('@')[0],
      balance: settings.startingBalance || 250,
      spins: 0,
      wins: 0,
      freeSpins: 0,
      items: [],
      updatedAt: new Date().toISOString(),
    };
    writeJson(FORTUNE_FILE, storeData);
  } else if (displayName && storeData.users[jid].name !== displayName) {
    storeData.users[jid].name = displayName;
    writeJson(FORTUNE_FILE, storeData);
  }
  return storeData.users[jid];
}

function updateUserFortune(jid, updater) {
  const storeData = getFortuneStore();
  if (!storeData.users[jid]) {
    storeData.users[jid] = {
      name: jid.split('@')[0],
      balance: settings.startingBalance || 250,
      spins: 0,
      wins: 0,
      freeSpins: 0,
      items: [],
      updatedAt: new Date().toISOString(),
    };
  }
  updater(storeData.users[jid]);
  storeData.users[jid].updatedAt = new Date().toISOString();
  writeJson(FORTUNE_FILE, storeData);
  return storeData.users[jid];
}

function getFortuneLeaderboard(limit = 10) {
  const storeData = getFortuneStore();
  return Object.entries(storeData.users)
    .map(([jid, profile]) => ({ jid, ...profile }))
    .sort((a, b) => (b.balance || 0) - (a.balance || 0))
    .slice(0, limit);
}

// --- Message & Status Cache ---
function cacheMessage(msg) {
  if (!msg?.key?.id) return;
  const id = msg.key.id;
  if (msg.key.remoteJid === 'status@broadcast') {
    statusCache.set(id, msg);
    if (statusCache.size > MAX_CACHE_ITEMS) {
      const oldest = statusCache.keys().next().value;
      statusCache.delete(oldest);
    }
    return;
  }
  messageCache.set(id, msg);
  if (messageCache.size > MAX_CACHE_ITEMS) {
    const oldest = messageCache.keys().next().value;
    messageCache.delete(oldest);
  }
}

function getCachedMessage(id) {
  return messageCache.get(id) || null;
}

function getCachedStatus(id) {
  return statusCache.get(id) || null;
}

function recordMessageRate(groupJid, senderJid, windowMs = 6000) {
  const key = `${groupJid}:${senderJid}`;
  const now = Date.now();
  const timestamps = (spamTracker.get(key) || []).filter((t) => now - t < windowMs);
  timestamps.push(now);
  spamTracker.set(key, timestamps);
  return timestamps.length;
}

function logBlockEvent(entry) {
  const s = getState();
  s.blockedLog.push({ ...entry, at: new Date().toISOString() });
  if (s.blockedLog.length > 50) s.blockedLog.shift();
  saveState();
}

module.exports = {
  getState,
  saveState,
  getToggle,
  setToggle,
  isPrivateMode,
  setPrivateMode,
  getGroupConfig,
  setGroupFlag,
  isBanned,
  banJid,
  unbanJid,
  addWarning,
  getUserFortune,
  updateUserFortune,
  getFortuneLeaderboard,
  cacheMessage,
  getCachedMessage,
  getCachedStatus,
  recordMessageRate,
  logBlockEvent,
};
