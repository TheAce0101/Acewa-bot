package com.example.data

import com.example.model.AccessLevel
import com.example.model.CommandCategory
import com.example.model.CommandSpec

object CommandCatalog {
  val commands: List<CommandSpec> = listOf(
    // OWNER (23)
    CommandSpec("alwaysonline", CommandCategory.OWNER, AccessLevel.OWNER_ONLY, "⚡", ".alwaysonline [on/off]", "Keep presence permanently Online (turns off alwaysoffline when enabled)"),
    CommandSpec("alwaysoffline", CommandCategory.OWNER, AccessLevel.OWNER_ONLY, "⚡", ".alwaysoffline [on/off]", "Hide online status, last seen, blue ticks & status-view receipts (turns off alwaysonline)"),
    CommandSpec("autocrown", CommandCategory.OWNER, AccessLevel.OWNER_ONLY, "👑", ".autocrown [on/off]", "Auto-react with 👑 on owner messages in connected chats"),
    CommandSpec("autostatus", CommandCategory.OWNER, AccessLevel.OWNER_ONLY, "⚡", ".autostatus [on/off]", "Toggle automatic WhatsApp status viewing"),
    CommandSpec("autotyping", CommandCategory.OWNER, AccessLevel.OWNER_ONLY, "⚡", ".autotyping [on/off]", "Toggle fake typing (composing) presence in chat"),
    CommandSpec("autorecording", CommandCategory.OWNER, AccessLevel.OWNER_ONLY, "⚡", ".autorecording [on/off]", "Toggle fake recording presence in chat"),
    CommandSpec("autoblue", CommandCategory.OWNER, AccessLevel.OWNER_ONLY, "⚡", ".autoblue [on/off]", "Auto-send blue ticks (read receipts) on incoming messages"),
    CommandSpec("autoreact", CommandCategory.OWNER, AccessLevel.OWNER_ONLY, "🤖", ".autoreact [on/off]", "Toggle automatic emoji reactions on incoming messages"),
    CommandSpec("autochannelreact", CommandCategory.OWNER, AccessLevel.OWNER_ONLY, "❤️", ".autochannelreact [on/off]", "Auto-follow configured channel JID & react to new posts (❤️/⚡/👍)"),
    CommandSpec("anticall", CommandCategory.OWNER, AccessLevel.OWNER_ONLY, "⚡", ".anticall [on/off]", "Toggle automatic call rejection & polite reply"),
    CommandSpec("antidelete", CommandCategory.OWNER, AccessLevel.OWNER_ONLY, "⚡", ".antidelete [on/off]", "Forward deleted messages cleanly to owner DM without exposing source"),
    CommandSpec("antichannelfwd", CommandCategory.OWNER, AccessLevel.OWNER_ONLY, "⚡", ".antichannelfwd [on/off]", "Toggle channel forward protection in groups"),
    CommandSpec("antideletestatus", CommandCategory.OWNER, AccessLevel.OWNER_ONLY, "⚡", ".antideletestatus [on/off]", "Toggle recovery/alert notifications to owner for deleted statuses"),
    CommandSpec("silentsavestatus", CommandCategory.OWNER, AccessLevel.OWNER_ONLY, "⚡", ".silentsavestatus", "Reply to a status in any form to silently save/forward it to owner DM"),
    CommandSpec("vv", CommandCategory.OWNER, AccessLevel.OWNER_ONLY, "⚡", ".vv", "Reply to View-Once media to unlock and reveal it publicly in chat"),
    CommandSpec("silentsavevv", CommandCategory.OWNER, AccessLevel.OWNER_ONLY, "⚡", ".silentsavevv", "Reply to View-Once media to silently unlock & send to owner DM without read receipts"),
    CommandSpec("ban", CommandCategory.OWNER, AccessLevel.OWNER_ONLY, "⚡", ".ban <@user|number>", "Ban a user from using the bot"),
    CommandSpec("unban", CommandCategory.OWNER, AccessLevel.OWNER_ONLY, "⚡", ".unban <@user|number>", "Unban a user from using the bot"),
    CommandSpec("antiblock", CommandCategory.OWNER, AccessLevel.OWNER_ONLY, "⚡", ".antiblock [on/off]", "Track and handle block/unblock interaction state"),
    CommandSpec("private", CommandCategory.OWNER, AccessLevel.OWNER_ONLY, "⚡", ".private [on/off]", "Switch bot mode between Private (owner/authorized only) and Public"),
    CommandSpec("pair", CommandCategory.OWNER, AccessLevel.OWNER_ONLY, "⚡", ".pair <phone_number>", "Generate a WhatsApp pairing code for session linking"),
    CommandSpec("fullphoto", CommandCategory.OWNER, AccessLevel.OWNER_ONLY, "⚡", ".fullphoto", "Reply to an image to set a full uncropped bot profile picture"),
    CommandSpec("lastseen", CommandCategory.OWNER, AccessLevel.OWNER_ONLY, "⚡", ".lastseen [on/off|status]", "Check or toggle last-seen visibility behavior"),

    // BOT & GAMES (5)
    CommandSpec("owner", CommandCategory.BOT, AccessLevel.PUBLIC, "⚡", ".owner", "Display owner contact details (Tinashe Muchoza / 0776911186) and bot info"),
    CommandSpec("alive", CommandCategory.BOT, AccessLevel.PUBLIC, "⚡", ".alive", "Show bot online status, runtime uptime, and response speed"),
    CommandSpec("menu", CommandCategory.BOT, AccessLevel.PUBLIC, "⚡", ".menu", "Display the styled A€E-MD Diamond Tech Core command menu"),
    CommandSpec("love", CommandCategory.BOT, AccessLevel.PUBLIC, "❤️", ".love <Sender> | <Receiver>", "Live-edit ONE message through 5 romantic stages every 1.2s and react ❤️"),
    CommandSpec("fortune", CommandCategory.BOT, AccessLevel.PUBLIC, "🎡", ".fortune [balance|top]", "Wheel of Fortune game (alias .spin) with persistent data/fortune.json scores"),

    // GROUP (7)
    CommandSpec("goodbye", CommandCategory.GROUP, AccessLevel.GROUP_ADMIN, "⚡", ".goodbye [on/off]", "Toggle goodbye messages when members leave a group"),
    CommandSpec("antilink", CommandCategory.GROUP, AccessLevel.GROUP_ADMIN, "⚡", ".antilink [on/off]", "Toggle anti-link detection and moderation in groups"),
    CommandSpec("deletebot", CommandCategory.GROUP, AccessLevel.GROUP_ADMIN, "⚡", ".deletebot", "Reply to a target/bot message in a group to delete it"),
    CommandSpec("warn", CommandCategory.GROUP, AccessLevel.GROUP_ADMIN, "⚡", ".warn <@user> [reason]", "Warn a group member and track warning counts (auto-kick at 3)"),
    CommandSpec("antibot", CommandCategory.GROUP, AccessLevel.GROUP_ADMIN, "⚡", ".antibot [on/off]", "Toggle protection and detection against other bots in groups"),
    CommandSpec("antispam", CommandCategory.GROUP, AccessLevel.GROUP_ADMIN, "⚡", ".antispam [on/off]", "Toggle anti-spam flood protection in groups"),
    CommandSpec("fullgroupphoto", CommandCategory.GROUP, AccessLevel.GROUP_ADMIN, "⚡", ".fullgroupphoto", "Reply to an image in a group to set a full uncropped group icon"),

    // AI (1)
    CommandSpec("ai", CommandCategory.AI, AccessLevel.PUBLIC, "🤖", ".ai <prompt>", "Reacts with 🤖 before replying with an AI response or graceful setup guide"),

    // DOWNLOADER & GIVE (5)
    CommandSpec("song", CommandCategory.DOWNLOADER, AccessLevel.PUBLIC, "🎼", ".song <query or link>", "Reacts with 🎼; primary audio/song downloader using Node packages"),
    CommandSpec("wallpaper", CommandCategory.DOWNLOADER, AccessLevel.PUBLIC, "🤡", ".wallpaper <query>", "Reacts with 🤡; fetch and send HD wallpaper images"),
    CommandSpec("angel", CommandCategory.DOWNLOADER, AccessLevel.PUBLIC, "💎", ".angel", "Reacts with 💎; fetch and send anime/aesthetic wallpapers directly into chat"),
    CommandSpec("video", CommandCategory.DOWNLOADER, AccessLevel.PUBLIC, "🎬", ".video <query or link>", "Reacts with 🎬; search and download video media cleanly"),
    CommandSpec("give", CommandCategory.DOWNLOADER, AccessLevel.PUBLIC, "🎁", ".give <@user|number> <amount|item> [note]", "Transfer Diamonds or gift named items cleanly (respects .private mode)"),
  )
}
