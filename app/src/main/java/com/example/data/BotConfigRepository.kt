package com.example.data

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.DocumentsContract
import android.provider.MediaStore
import androidx.core.content.FileProvider
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.BotConfig
import com.example.model.BotFileEntry
import java.io.File
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.botConfigDataStore: DataStore<Preferences> by preferencesDataStore(name = "ace_md_config")

class BotConfigRepository(private val context: Context) {

  private object Keys {
    val BOT_NAME = stringPreferencesKey("bot_name")
    val STYLED_BOT_NAME = stringPreferencesKey("styled_bot_name")
    val TAGLINE = stringPreferencesKey("tagline")
    val PREFIX = stringPreferencesKey("prefix")
    val TIMEZONE = stringPreferencesKey("timezone")
    val OWNER_NAME = stringPreferencesKey("owner_name")
    val OWNER_ALIAS = stringPreferencesKey("owner_alias")
    val OWNER_NUMBER = stringPreferencesKey("owner_number")
    val OWNER_LOCAL_NUMBER = stringPreferencesKey("owner_local_number")
    val BOT_NUMBER = stringPreferencesKey("bot_number")
    val EXTRA_OWNER_JIDS = stringPreferencesKey("extra_owner_jids")
    val AUTHORIZED_JIDS = stringPreferencesKey("authorized_jids")
    val PRIVATE_MODE = booleanPreferencesKey("private_mode")
    val CHANNEL_JID = stringPreferencesKey("channel_jid")
    val AUTO_CHANNEL_EMOJIS = stringPreferencesKey("auto_channel_emojis")
    val DEFAULT_CURRENCY = stringPreferencesKey("default_currency")
    val STARTING_BALANCE = intPreferencesKey("starting_balance")
    val SPIN_COST = intPreferencesKey("spin_cost")
    val ALWAYS_ONLINE = booleanPreferencesKey("always_online")
    val ALWAYS_OFFLINE = booleanPreferencesKey("always_offline")
    val AUTO_CROWN = booleanPreferencesKey("auto_crown")
    val AUTO_STATUS = booleanPreferencesKey("auto_status")
    val AUTO_TYPING = booleanPreferencesKey("auto_typing")
    val AUTO_RECORDING = booleanPreferencesKey("auto_recording")
    val AUTO_BLUE = booleanPreferencesKey("auto_blue")
    val AUTO_REACT = booleanPreferencesKey("auto_react")
    val AUTO_CHANNEL_REACT = booleanPreferencesKey("auto_channel_react")
    val ANTI_CALL = booleanPreferencesKey("anti_call")
    val ANTI_DELETE = booleanPreferencesKey("anti_delete")
    val ANTI_CHANNEL_FWD = booleanPreferencesKey("anti_channel_fwd")
    val ANTI_DELETE_STATUS = booleanPreferencesKey("anti_delete_status")
    val ANTI_BLOCK = booleanPreferencesKey("anti_block")
    val LAST_SEEN = booleanPreferencesKey("last_seen")
  }

  val configFlow: Flow<BotConfig> = context.botConfigDataStore.data.map { prefs ->
    val defaults = BotConfig()
    BotConfig(
      botName = prefs[Keys.BOT_NAME] ?: defaults.botName,
      styledBotName = prefs[Keys.STYLED_BOT_NAME] ?: defaults.styledBotName,
      tagline = prefs[Keys.TAGLINE] ?: defaults.tagline,
      prefix = prefs[Keys.PREFIX] ?: defaults.prefix,
      timezone = prefs[Keys.TIMEZONE] ?: defaults.timezone,
      ownerName = prefs[Keys.OWNER_NAME] ?: defaults.ownerName,
      ownerAlias = prefs[Keys.OWNER_ALIAS] ?: defaults.ownerAlias,
      ownerNumber = prefs[Keys.OWNER_NUMBER] ?: defaults.ownerNumber,
      ownerLocalNumber = prefs[Keys.OWNER_LOCAL_NUMBER] ?: defaults.ownerLocalNumber,
      botNumber = prefs[Keys.BOT_NUMBER] ?: defaults.botNumber,
      extraOwnerJids = prefs[Keys.EXTRA_OWNER_JIDS] ?: defaults.extraOwnerJids,
      authorizedJids = prefs[Keys.AUTHORIZED_JIDS] ?: defaults.authorizedJids,
      privateMode = prefs[Keys.PRIVATE_MODE] ?: defaults.privateMode,
      channelJid = prefs[Keys.CHANNEL_JID] ?: defaults.channelJid,
      autoChannelReactEmojis = prefs[Keys.AUTO_CHANNEL_EMOJIS] ?: defaults.autoChannelReactEmojis,
      defaultCurrency = prefs[Keys.DEFAULT_CURRENCY] ?: defaults.defaultCurrency,
      startingBalance = prefs[Keys.STARTING_BALANCE] ?: defaults.startingBalance,
      spinCost = prefs[Keys.SPIN_COST] ?: defaults.spinCost,
      alwaysOnline = prefs[Keys.ALWAYS_ONLINE] ?: defaults.alwaysOnline,
      alwaysOffline = prefs[Keys.ALWAYS_OFFLINE] ?: defaults.alwaysOffline,
      autoCrown = prefs[Keys.AUTO_CROWN] ?: defaults.autoCrown,
      autoStatus = prefs[Keys.AUTO_STATUS] ?: defaults.autoStatus,
      autoTyping = prefs[Keys.AUTO_TYPING] ?: defaults.autoTyping,
      autoRecording = prefs[Keys.AUTO_RECORDING] ?: defaults.autoRecording,
      autoBlue = prefs[Keys.AUTO_BLUE] ?: defaults.autoBlue,
      autoReact = prefs[Keys.AUTO_REACT] ?: defaults.autoReact,
      autoChannelReact = prefs[Keys.AUTO_CHANNEL_REACT] ?: defaults.autoChannelReact,
      antiCall = prefs[Keys.ANTI_CALL] ?: defaults.antiCall,
      antiDelete = prefs[Keys.ANTI_DELETE] ?: defaults.antiDelete,
      antiChannelFwd = prefs[Keys.ANTI_CHANNEL_FWD] ?: defaults.antiChannelFwd,
      antiDeleteStatus = prefs[Keys.ANTI_DELETE_STATUS] ?: defaults.antiDeleteStatus,
      antiBlock = prefs[Keys.ANTI_BLOCK] ?: defaults.antiBlock,
      lastSeen = prefs[Keys.LAST_SEEN] ?: defaults.lastSeen,
    )
  }

  suspend fun saveConfig(config: BotConfig) {
    context.botConfigDataStore.edit { prefs ->
      prefs[Keys.BOT_NAME] = config.botName
      prefs[Keys.STYLED_BOT_NAME] = config.styledBotName
      prefs[Keys.TAGLINE] = config.tagline
      prefs[Keys.PREFIX] = config.prefix
      prefs[Keys.TIMEZONE] = config.timezone
      prefs[Keys.OWNER_NAME] = config.ownerName
      prefs[Keys.OWNER_ALIAS] = config.ownerAlias
      prefs[Keys.OWNER_NUMBER] = config.ownerNumber
      prefs[Keys.OWNER_LOCAL_NUMBER] = config.ownerLocalNumber
      prefs[Keys.BOT_NUMBER] = config.botNumber
      prefs[Keys.EXTRA_OWNER_JIDS] = config.extraOwnerJids
      prefs[Keys.AUTHORIZED_JIDS] = config.authorizedJids
      prefs[Keys.PRIVATE_MODE] = config.privateMode
      prefs[Keys.CHANNEL_JID] = config.channelJid
      prefs[Keys.AUTO_CHANNEL_EMOJIS] = config.autoChannelReactEmojis
      prefs[Keys.DEFAULT_CURRENCY] = config.defaultCurrency
      prefs[Keys.STARTING_BALANCE] = config.startingBalance
      prefs[Keys.SPIN_COST] = config.spinCost
      prefs[Keys.ALWAYS_ONLINE] = config.alwaysOnline
      prefs[Keys.ALWAYS_OFFLINE] = config.alwaysOffline
      prefs[Keys.AUTO_CROWN] = config.autoCrown
      prefs[Keys.AUTO_STATUS] = config.autoStatus
      prefs[Keys.AUTO_TYPING] = config.autoTyping
      prefs[Keys.AUTO_RECORDING] = config.autoRecording
      prefs[Keys.AUTO_BLUE] = config.autoBlue
      prefs[Keys.AUTO_REACT] = config.autoReact
      prefs[Keys.AUTO_CHANNEL_REACT] = config.autoChannelReact
      prefs[Keys.ANTI_CALL] = config.antiCall
      prefs[Keys.ANTI_DELETE] = config.antiDelete
      prefs[Keys.ANTI_CHANNEL_FWD] = config.antiChannelFwd
      prefs[Keys.ANTI_DELETE_STATUS] = config.antiDeleteStatus
      prefs[Keys.ANTI_BLOCK] = config.antiBlock
      prefs[Keys.LAST_SEEN] = config.lastSeen
    }
  }

  suspend fun resetDefaults() {
    saveConfig(BotConfig())
  }

  private fun jsEscape(value: String): String =
    value.replace("\\", "\\\\").replace("'", "\\'").replace("\n", "")

  fun generateSettingsJs(config: BotConfig): String {
    val ownerJids = buildList {
      val intl = config.ownerNumber.filter { it.isDigit() }
      val local = config.ownerLocalNumber.filter { it.isDigit() }
      if (intl.isNotBlank()) add("${intl}@s.whatsapp.net")
      if (local.isNotBlank()) add("${local}@s.whatsapp.net")
      config.extraOwnerJids.split(',').map { it.trim() }.filter { it.isNotBlank() }.forEach { raw ->
        add(if ('@' in raw) raw else "${raw.filter { c -> c.isDigit() }}@s.whatsapp.net")
      }
    }.distinct()

    val authJids = config.authorizedJids
      .split(',')
      .map { it.trim() }
      .filter { it.isNotBlank() }
      .map { raw -> if ('@' in raw) raw else "${raw.filter { c -> c.isDigit() }}@s.whatsapp.net" }
      .distinct()

    val channelEmojis = config.autoChannelReactEmojis
      .split(',')
      .map { it.trim() }
      .filter { it.isNotBlank() }
      .ifEmpty { listOf("❤️", "⚡", "👍") }

    val ownerJidsJs = ownerJids.joinToString(",\n") { "    '${jsEscape(it)}'" }
    val authJidsJs = if (authJids.isEmpty()) "" else "\n" + authJids.joinToString(",\n") { "    '${jsEscape(it)}'" } + "\n  "
    val emojisJs = channelEmojis.joinToString(", ") { "'${jsEscape(it)}'" }

    return """
/**
 * ============================================================================
 * ${config.botName} (${config.tagline}) — Centralized Bot Configuration
 * ============================================================================
 * Edit the values in this block to customize your bot identity, owner JIDs,
 * channel auto-react settings, currency name, and default automation toggles.
 */

require('dotenv').config();

const settings = {
  // --- Core Identity ---
  botName: '${jsEscape(config.botName)}',
  styledBotName: '${jsEscape(config.styledBotName)}',
  tagline: '${jsEscape(config.tagline)}',
  prefix: '${jsEscape(config.prefix.ifBlank { "." })}',
  timezone: process.env.TZ || '${jsEscape(config.timezone)}',

  // --- Owner & Bot Numbers ---
  ownerName: '${jsEscape(config.ownerName)}',
  ownerAlias: '${jsEscape(config.ownerAlias)}',
  ownerNumber: '${jsEscape(config.ownerNumber)}',       // International format without '+'
  ownerLocalNumber: '${jsEscape(config.ownerLocalNumber)}',    // Local format displayed in .menu & .owner
  botNumber: '${jsEscape(config.botNumber)}',         // Linked WhatsApp bot number
  botLocalNumber: '${jsEscape(config.botLocalNumber)}',

  // Additional owner JIDs allowed full owner privileges
  ownerJids: [
$ownerJidsJs
  ],

  // Explicitly authorized users who can bypass .private on mode
  authorizedJids: [$authJidsJs],

  // --- Brand Media Assets ---
  menuImage: './assets/pp.png',               // Used by .menu
  aliveImage: './assets/pp.png',              // Used by .alive
  ownerImage: './assets/pp.png',              // Used by .owner card
  downloadsBgImage: './assets/pp.png',        // Used as downloads background/thumbnail
  profileImage: './assets/pp.png',

  // --- Access Control Mode ---
  // false = Public (everyone except banned users)
  // true  = Private (owner & authorized users only; toggle via .private on/off)
  privateMode: ${config.privateMode},

  // --- Channel & Reactions ---
  // Replace with your own WhatsApp Channel JID (e.g., 120363XXXXXXXXXX@newsletter)
  channelJid: '${jsEscape(config.channelJid)}',
  autoChannelReactEmojis: [$emojisJs],
  autoReactEmojis: ['💎', '⚡', '👑', '🔥', '✨'],

  // --- Economy / Wheel of Fortune (.fortune & .give) ---
  defaultCurrency: '${jsEscape(config.defaultCurrency)}',
  startingBalance: ${config.startingBalance},
  spinCost: ${config.spinCost},

  // --- Default Automation Toggles (persisted at runtime in data/state.json) ---
  toggles: {
    alwaysOnline: ${config.alwaysOnline},
    alwaysOffline: ${config.alwaysOffline},
    autoCrown: ${config.autoCrown},
    autoStatus: ${config.autoStatus},
    autoTyping: ${config.autoTyping},
    autoRecording: ${config.autoRecording},
    autoBlue: ${config.autoBlue},
    autoReact: ${config.autoReact},
    autoChannelReact: ${config.autoChannelReact},
    antiCall: ${config.antiCall},
    antiDelete: ${config.antiDelete},
    antiChannelFwd: ${config.antiChannelFwd},
    antiDeleteStatus: ${config.antiDeleteStatus},
    antiBlock: ${config.antiBlock},
    lastSeen: ${config.lastSeen},
  },

  // --- AI Assistant (.ai) ---
  // Configured via .env (never hardcode real secrets here)
  aiApiKey: process.env.AI_API_KEY || '',
  aiApiBase: process.env.AI_API_BASE || 'https://api.openai.com/v1',
  aiModel: process.env.AI_MODEL || 'gpt-4o-mini',
};

module.exports = settings;
""".trimStart()
  }

  private data class AssetSpec(
    val relativePath: String,
    val assetPath: String,
    val description: String,
  )

  private val assetManifest = listOf(
    AssetSpec("index.js", "index.js", "Main entry point, Baileys socket (./auth_info), reconnects & middleware"),
    AssetSpec("handler.js", "handler.js", "Command router, pre-reply reactions & access middleware"),
    AssetSpec("settings.js", "settings.js", "Centralized configuration generated from your Studio settings"),
    AssetSpec("package.json", "package.json", "Node.js dependencies (@whiskeysockets/baileys) and npm start script"),
    AssetSpec(".env.example", "env.example", "Optional environment template (TZ, PAIRING_NUMBER, AI_API_KEY)"),
    AssetSpec(".gitignore", "gitignore.template", "Ignores node_modules/, auth_info/, and .env"),
    AssetSpec("README.md", "README.md", "Termux setup, directory layout & .zip packaging guide"),
    AssetSpec("data/state.json", "data/state.json", "Persisted bot toggles, group rules & authorized JIDs"),
    AssetSpec("data/fortune.json", "data/fortune.json", "Wheel of Fortune player scores & Diamonds balances"),
    AssetSpec("lib/permissions.js", "lib/permissions.js", "Private mode guard, owner JID matching & ban/unban checks"),
    AssetSpec("lib/store.js", "lib/store.js", "Lightweight JSON persistence (data/state.json, warnings, bans, fortune)"),
    AssetSpec("lib/media.js", "lib/media.js", "View-Once unwrapping, status media download & uncropped photo helper"),
    AssetSpec("commands/owner.js", "commands/owner.js", "23 Owner automation, stealth, View-Once, ban & pairing commands"),
    AssetSpec("commands/bot.js", "commands/bot.js", ".owner, .alive, .menu, 5-stage .love & .fortune (.spin) Wheel of Fortune"),
    AssetSpec("commands/group.js", "commands/group.js", "Group moderation (.goodbye, .antilink, .warn, .deletebot, .fullgroupphoto)"),
    AssetSpec("commands/ai.js", "commands/ai.js", ".ai command with 🤖 pre-reaction & graceful fallback"),
    AssetSpec("commands/downloader.js", "commands/downloader.js", ".song (🎼), .wallpaper (🤡), .angel (💎), .video (🎬) & .give"),
  )

  private val binaryAssetManifest = listOf(
    "assets/pp.png" to "Primary bot image for .menu, .alive, .owner & download backgrounds",
  )

  suspend fun loadBotFiles(config: BotConfig): List<BotFileEntry> = withContext(Dispatchers.IO) {
    val textEntries = assetManifest.map { spec ->
      val content = if (spec.relativePath == "settings.js") {
        generateSettingsJs(config)
      } else {
        runCatching {
          context.assets.open("ace-md-bot/${spec.assetPath}").bufferedReader(Charsets.UTF_8).use { it.readText() }
        }.getOrElse { "" }
      }
      BotFileEntry(
        relativePath = spec.relativePath,
        content = content,
        description = spec.description,
      )
    }
    val binaryEntries = binaryAssetManifest.map { (path, desc) ->
      val size = runCatching {
        context.assets.open("ace-md-bot/$path").use { it.readBytes().size }
      }.getOrDefault(0)
      BotFileEntry(
        relativePath = path,
        content = "[Binary Image Asset: $path • ${size / 1024} KB]",
        description = desc,
        isBinary = true,
        rawSizeBytes = size,
      )
    }
    textEntries + binaryEntries
  }

  suspend fun writeZipToStream(config: BotConfig, outputStream: OutputStream): ZipExportStats =
    withContext(Dispatchers.IO) {
      val files = loadBotFiles(config)
      var totalUncompressedBytes = 0L
      ZipOutputStream(outputStream.buffered()).use { zos ->
        zos.putNextEntry(ZipEntry("ACE-MD/"))
        zos.closeEntry()

        for (file in files) {
          val entryName = "ACE-MD/${file.relativePath}"
          val bytes = if (file.isBinary) {
            context.assets.open("ace-md-bot/${file.relativePath}").use { it.readBytes() }
          } else {
            file.content.toByteArray(Charsets.UTF_8)
          }
          totalUncompressedBytes += bytes.size
          zos.putNextEntry(ZipEntry(entryName))
          zos.write(bytes)
          zos.closeEntry()
        }
      }
      ZipExportStats(
        fileCount = files.size,
        uncompressedBytes = totalUncompressedBytes,
      )
    }

  suspend fun createCachedZipFile(config: BotConfig): Pair<File, ZipExportStats> =
    withContext(Dispatchers.IO) {
      val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
      val zipFile = File(exportDir, "ACE-MD-DiamondTechCore.zip")
      val stats = zipFile.outputStream().use { out ->
        writeZipToStream(config, out)
      }
      zipFile to stats
    }

  suspend fun exportToDeviceDownloads(config: BotConfig): DirectExportResult =
    withContext(Dispatchers.IO) {
      val stamp = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date())
      val fileName = "ACE-MD-DiamondTechCore-$stamp.zip"

      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val resolver = context.contentResolver
        val values = ContentValues().apply {
          put(MediaStore.Downloads.DISPLAY_NAME, fileName)
          put(MediaStore.Downloads.MIME_TYPE, "application/zip")
          put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
          put(MediaStore.Downloads.IS_PENDING, 1)
        }
        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
          ?: throw IllegalStateException("Could not create file in phone Downloads.")

        val stats = try {
          resolver.openOutputStream(uri)?.use { out ->
            writeZipToStream(config, out)
          } ?: throw IllegalStateException("Could not open Downloads output stream.")
        } catch (t: Throwable) {
          resolver.delete(uri, null, null)
          throw t
        }

        val doneValues = ContentValues().apply {
          put(MediaStore.Downloads.IS_PENDING, 0)
        }
        resolver.update(uri, doneValues, null, null)

        DirectExportResult(
          fileName = fileName,
          displayLocation = "Phone Storage / Download / $fileName",
          contentUri = uri,
          stats = stats,
          isPublicDownloads = true,
        )
      } else {
        val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.filesDir
        dir.mkdirs()
        val target = File(dir, fileName)
        val stats = target.outputStream().use { out ->
          writeZipToStream(config, out)
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", target)
        DirectExportResult(
          fileName = fileName,
          displayLocation = target.absolutePath,
          contentUri = uri,
          stats = stats,
          isPublicDownloads = false,
        )
      }
    }

  private fun mimeTypeForFile(file: BotFileEntry): String = when {
    file.relativePath.endsWith(".jpg", ignoreCase = true) ||
      file.relativePath.endsWith(".jpeg", ignoreCase = true) -> "image/jpeg"
    file.relativePath.endsWith(".png", ignoreCase = true) -> "image/png"
    else -> "application/octet-stream"
  }

  private fun readBytesForEntry(file: BotFileEntry): ByteArray =
    if (file.isBinary) {
      context.assets.open("ace-md-bot/${file.relativePath}").use { it.readBytes() }
    } else {
      file.content.toByteArray(Charsets.UTF_8)
    }

  suspend fun exportRawSourceToDeviceDownloads(config: BotConfig): DirectExportResult =
    withContext(Dispatchers.IO) {
      val files = loadBotFiles(config)
      val stamp = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date())
      val folderName = "ACE-MD-$stamp"
      var totalBytes = 0L

      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val resolver = context.contentResolver
        for (file in files) {
          val subDir = if ('/' in file.relativePath) {
            "/${file.relativePath.substringBeforeLast('/')}"
          } else {
            ""
          }
          val relPath = "${Environment.DIRECTORY_DOWNLOADS}/$folderName$subDir"
          val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, file.fileName)
            put(MediaStore.Downloads.MIME_TYPE, mimeTypeForFile(file))
            put(MediaStore.Downloads.RELATIVE_PATH, relPath)
            put(MediaStore.Downloads.IS_PENDING, 1)
          }
          val itemUri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            ?: throw IllegalStateException("Could not create ${file.relativePath} in Downloads.")

          val bytes = readBytesForEntry(file)
          totalBytes += bytes.size
          try {
            resolver.openOutputStream(itemUri)?.use { out ->
              out.write(bytes)
            } ?: throw IllegalStateException("Failed writing ${file.relativePath}")
          } catch (t: Throwable) {
            resolver.delete(itemUri, null, null)
            throw t
          }
          val done = ContentValues().apply { put(MediaStore.Downloads.IS_PENDING, 0) }
          resolver.update(itemUri, done, null, null)
        }

        DirectExportResult(
          fileName = folderName,
          displayLocation = "Phone Storage / Download / $folderName /",
          contentUri = MediaStore.Downloads.EXTERNAL_CONTENT_URI,
          stats = ZipExportStats(files.size, totalBytes),
          isPublicDownloads = true,
        )
      } else {
        val baseDir = File(
          context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.filesDir,
          folderName,
        ).apply { mkdirs() }

        for (file in files) {
          val outFile = File(baseDir, file.relativePath)
          outFile.parentFile?.mkdirs()
          val bytes = readBytesForEntry(file)
          totalBytes += bytes.size
          outFile.writeBytes(bytes)
        }

        DirectExportResult(
          fileName = folderName,
          displayLocation = baseDir.absolutePath,
          contentUri = Uri.fromFile(baseDir),
          stats = ZipExportStats(files.size, totalBytes),
          isPublicDownloads = false,
        )
      }
    }

  suspend fun exportRawSourceToTreeUri(config: BotConfig, treeUri: Uri): DirectExportResult =
    withContext(Dispatchers.IO) {
      val files = loadBotFiles(config)
      val resolver = context.contentResolver
      val rootDocId = DocumentsContract.getTreeDocumentId(treeUri)
      val rootDocUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, rootDocId)

      fun ensureDir(parentUri: Uri, dirName: String): Uri {
        val childId = "${DocumentsContract.getDocumentId(parentUri)}/$dirName"
        val existingUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, childId)
        val found = runCatching {
          resolver.query(
            existingUri,
            arrayOf(DocumentsContract.Document.COLUMN_DOCUMENT_ID),
            null,
            null,
            null,
          )?.use { it.moveToFirst() } == true
        }.getOrDefault(false)
        if (found) return existingUri

        return DocumentsContract.createDocument(
          resolver,
          parentUri,
          DocumentsContract.Document.MIME_TYPE_DIR,
          dirName,
        ) ?: throw IllegalStateException("Could not create folder $dirName")
      }

      val aceRootUri = ensureDir(rootDocUri, "ACE-MD")
      val dirCache = mutableMapOf<String, Uri>("" to aceRootUri)
      var totalBytes = 0L

      for (file in files) {
        val subPath = if ('/' in file.relativePath) file.relativePath.substringBeforeLast('/') else ""
        val targetDirUri = dirCache.getOrPut(subPath) {
          var current = aceRootUri
          for (segment in subPath.split('/').filter { it.isNotBlank() }) {
            current = ensureDir(current, segment)
          }
          current
        }

        val docUri = DocumentsContract.createDocument(
          resolver,
          targetDirUri,
          mimeTypeForFile(file),
          file.fileName,
        ) ?: throw IllegalStateException("Could not create ${file.relativePath}")

        val bytes = readBytesForEntry(file)
        totalBytes += bytes.size
        resolver.openOutputStream(docUri)?.use { it.write(bytes) }
          ?: throw IllegalStateException("Could not write ${file.relativePath}")
      }

      DirectExportResult(
        fileName = "ACE-MD",
        displayLocation = "Selected Folder / ACE-MD /",
        contentUri = aceRootUri,
        stats = ZipExportStats(files.size, totalBytes),
        isPublicDownloads = false,
      )
    }

  suspend fun exportSingleFileToDownloads(file: BotFileEntry): String =
    withContext(Dispatchers.IO) {
      val bytes = readBytesForEntry(file)
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val resolver = context.contentResolver
        val values = ContentValues().apply {
          put(MediaStore.Downloads.DISPLAY_NAME, file.fileName)
          put(MediaStore.Downloads.MIME_TYPE, mimeTypeForFile(file))
          put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/ACE-MD-Files")
          put(MediaStore.Downloads.IS_PENDING, 1)
        }
        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
          ?: throw IllegalStateException("Could not create ${file.fileName} in Downloads.")
        resolver.openOutputStream(uri)?.use { it.write(bytes) }
        resolver.update(uri, ContentValues().apply { put(MediaStore.Downloads.IS_PENDING, 0) }, null, null)
        "Phone Storage / Download / ACE-MD-Files / ${file.fileName}"
      } else {
        val dir = File(
          context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.filesDir,
          "ACE-MD-Files",
        ).apply { mkdirs() }
        val target = File(dir, file.fileName)
        target.writeBytes(bytes)
        target.absolutePath
      }
    }
}

data class ZipExportStats(
  val fileCount: Int,
  val uncompressedBytes: Long,
)

data class DirectExportResult(
  val fileName: String,
  val displayLocation: String,
  val contentUri: Uri,
  val stats: ZipExportStats,
  val isPublicDownloads: Boolean,
)
