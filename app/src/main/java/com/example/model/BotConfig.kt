package com.example.model

data class BotConfig(
  val botName: String = "A€E-MD",
  val styledBotName: String = "𝐀€𝐄-𝐌𝐃",
  val tagline: String = "Diamond Tech Core",
  val prefix: String = ".",
  val timezone: String = "Africa/Harare",
  val ownerName: String = "Tinashe Muchoza",
  val ownerAlias: String = "A€E",
  val ownerNumber: String = "263776911186",
  val ownerLocalNumber: String = "0776911186",
  val botNumber: String = "263789421909",
  val botLocalNumber: String = "0789421909",
  val extraOwnerJids: String = "",
  val authorizedJids: String = "",
  val privateMode: Boolean = false,
  val channelJid: String = "120363XXXXXXXXXX@newsletter",
  val autoChannelReactEmojis: String = "❤️, ⚡, 👍",
  val defaultCurrency: String = "Diamonds",
  val startingBalance: Int = 250,
  val spinCost: Int = 25,
  val alwaysOnline: Boolean = true,
  val alwaysOffline: Boolean = false,
  val autoCrown: Boolean = true,
  val autoStatus: Boolean = false,
  val autoTyping: Boolean = false,
  val autoRecording: Boolean = false,
  val autoBlue: Boolean = false,
  val autoReact: Boolean = false,
  val autoChannelReact: Boolean = false,
  val antiCall: Boolean = false,
  val antiDelete: Boolean = true,
  val antiChannelFwd: Boolean = false,
  val antiDeleteStatus: Boolean = false,
  val antiBlock: Boolean = false,
  val lastSeen: Boolean = true,
)

data class BotFileEntry(
  val relativePath: String,
  val content: String,
  val description: String,
  val isBinary: Boolean = false,
  val rawSizeBytes: Int = content.toByteArray(Charsets.UTF_8).size,
) {
  val fileName: String
    get() = relativePath.substringAfterLast('/')

  val folderPath: String
    get() = if ('/' in relativePath) relativePath.substringBeforeLast('/') else "root"

  val lineCount: Int
    get() = if (isBinary) 0 else content.lines().size

  val sizeBytes: Int
    get() = rawSizeBytes
}

enum class CommandCategory(val label: String) {
  ALL("All"),
  OWNER("Owner"),
  BOT("Bot & Games"),
  GROUP("Group"),
  AI("AI"),
  DOWNLOADER("Downloader & Give"),
}

enum class AccessLevel(val label: String) {
  OWNER_ONLY("Owner Only"),
  GROUP_ADMIN("Group Admin"),
  PUBLIC("Public"),
}

data class CommandSpec(
  val name: String,
  val category: CommandCategory,
  val access: AccessLevel,
  val reactionEmoji: String,
  val usage: String,
  val description: String,
)
