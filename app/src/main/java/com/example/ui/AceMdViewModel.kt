package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BotConfigRepository
import com.example.data.CommandCatalog
import com.example.data.ZipExportStats
import com.example.model.BotConfig
import com.example.model.BotFileEntry
import com.example.model.CommandCategory
import com.example.model.CommandSpec
import java.io.File
import kotlin.random.Random
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface ExportStatus {
  data object Idle : ExportStatus
  data object Packaging : ExportStatus
  data class Success(
    val message: String,
    val stats: ZipExportStats,
    val canOpenDownloads: Boolean = false,
  ) : ExportStatus
  data class Error(val message: String) : ExportStatus
}

data class FortuneWheelSegment(
  val label: String,
  val delta: Int,
  val isMystery: Boolean = false,
  val isBankrupt: Boolean = false,
  val isFreeSpin: Boolean = false,
  val weight: Int,
)

data class StudioUiState(
  val config: BotConfig = BotConfig(),
  val files: List<BotFileEntry> = emptyList(),
  val selectedFile: BotFileEntry? = null,
  val exportStatus: ExportStatus = ExportStatus.Idle,
  val commandSearch: String = "",
  val selectedCategory: CommandCategory = CommandCategory.ALL,
  val loveSender: String = "A€E",
  val loveReceiver: String = "Queen",
  val loveStageText: String = "Tap Simulate to preview the 5-stage live message edit",
  val loveReactionVisible: Boolean = false,
  val isLoveRunning: Boolean = false,
  val fortuneBalance: Int = 250,
  val fortuneFreeSpins: Int = 0,
  val fortuneLastResult: String = "Tap Spin Wheel to test weighted rewards",
  val isFortuneSpinning: Boolean = false,
) {
  val filteredCommands: List<CommandSpec>
    get() = CommandCatalog.commands.filter { cmd ->
      val matchesCat = selectedCategory == CommandCategory.ALL || cmd.category == selectedCategory
      val q = commandSearch.trim().lowercase()
      val matchesQuery =
        q.isEmpty() ||
          cmd.name.lowercase().contains(q) ||
          cmd.description.lowercase().contains(q)
      matchesCat && matchesQuery
    }
}

class AceMdViewModel(application: Application) : AndroidViewModel(application) {
  private val repository = BotConfigRepository(application.applicationContext)

  private val _uiState = MutableStateFlow(StudioUiState())
  val uiState: StateFlow<StudioUiState> = _uiState.asStateFlow()

  private var loveJob: Job? = null
  private var fortuneJob: Job? = null

  private val wheelSegments = listOf(
    FortuneWheelSegment("💎 Diamond Jackpot (+300)", 300, weight = 8),
    FortuneWheelSegment("⚡ Surge Bonus (+120)", 120, weight = 16),
    FortuneWheelSegment("👑 Royal Coin (+75)", 75, weight = 22),
    FortuneWheelSegment("🎟️ Free Spin Ticket (+1 Spin)", 0, isFreeSpin = true, weight = 14),
    FortuneWheelSegment("🎁 Mystery Chest (+50..200)", 0, isMystery = true, weight = 14),
    FortuneWheelSegment("🪙 Small Spark (+35)", 35, weight = 14),
    FortuneWheelSegment("🌪️ Tax Slip (-40)", -40, weight = 8),
    FortuneWheelSegment("💀 Bankrupt (-50% Balance)", 0, isBankrupt = true, weight = 4),
  )

  init {
    viewModelScope.launch {
      repository.configFlow.collect { savedConfig ->
        val loadedFiles = repository.loadBotFiles(savedConfig)
        _uiState.update { current ->
          val prevPath = current.selectedFile?.relativePath ?: "settings.js"
          val nextSelected = loadedFiles.find { it.relativePath == prevPath } ?: loadedFiles.firstOrNull()
          current.copy(
            config = savedConfig,
            files = loadedFiles,
            selectedFile = nextSelected,
            fortuneBalance = if (current.fortuneLastResult.startsWith("Tap")) savedConfig.startingBalance else current.fortuneBalance,
          )
        }
      }
    }
  }

  fun updateConfig(transform: (BotConfig) -> BotConfig) {
    val updated = transform(_uiState.value.config)
    viewModelScope.launch {
      repository.saveConfig(updated)
    }
  }

  fun resetConfig() {
    viewModelScope.launch {
      repository.resetDefaults()
    }
  }

  fun selectFile(file: BotFileEntry) {
    _uiState.update { it.copy(selectedFile = file) }
  }

  fun updateCommandSearch(query: String) {
    _uiState.update { it.copy(commandSearch = query) }
  }

  fun selectCategory(category: CommandCategory) {
    _uiState.update { it.copy(selectedCategory = category) }
  }

  fun exportToDeviceDownloads() {
    viewModelScope.launch {
      _uiState.update { it.copy(exportStatus = ExportStatus.Packaging) }
      try {
        val result = repository.exportToDeviceDownloads(_uiState.value.config)
        _uiState.update {
          it.copy(
            exportStatus = ExportStatus.Success(
              message = "Exported ZIP directly to ${result.displayLocation} (${result.stats.fileCount} files)",
              stats = result.stats,
              canOpenDownloads = result.isPublicDownloads,
            ),
          )
        }
      } catch (e: Exception) {
        _uiState.update {
          it.copy(exportStatus = ExportStatus.Error("ZIP storage export failed: ${e.message ?: "Unknown error"}"))
        }
      }
    }
  }

  fun exportRawSourceToDeviceDownloads() {
    viewModelScope.launch {
      _uiState.update { it.copy(exportStatus = ExportStatus.Packaging) }
      try {
        val result = repository.exportRawSourceToDeviceDownloads(_uiState.value.config)
        _uiState.update {
          it.copy(
            exportStatus = ExportStatus.Success(
              message = "Saved raw source folder to ${result.displayLocation} (${result.stats.fileCount} files)",
              stats = result.stats,
              canOpenDownloads = result.isPublicDownloads,
            ),
          )
        }
      } catch (e: Exception) {
        _uiState.update {
          it.copy(exportStatus = ExportStatus.Error("Raw source export failed: ${e.message ?: "Unknown error"}"))
        }
      }
    }
  }

  fun exportRawSourceToTreeUri(treeUri: Uri) {
    viewModelScope.launch {
      _uiState.update { it.copy(exportStatus = ExportStatus.Packaging) }
      try {
        val result = repository.exportRawSourceToTreeUri(_uiState.value.config, treeUri)
        _uiState.update {
          it.copy(
            exportStatus = ExportStatus.Success(
              message = "Saved raw source files to ${result.displayLocation} (${result.stats.fileCount} files)",
              stats = result.stats,
              canOpenDownloads = false,
            ),
          )
        }
      } catch (e: Exception) {
        _uiState.update {
          it.copy(exportStatus = ExportStatus.Error("Folder export failed: ${e.message ?: "Unknown error"}"))
        }
      }
    }
  }

  fun downloadSingleFile(file: BotFileEntry, onResult: (String) -> Unit) {
    viewModelScope.launch {
      try {
        val path = repository.exportSingleFileToDownloads(file)
        onResult("Saved ${file.fileName} to $path")
      } catch (e: Exception) {
        onResult("Download failed: ${e.message ?: "Unknown error"}")
      }
    }
  }

  fun exportZipToUri(uri: Uri) {
    viewModelScope.launch {
      _uiState.update { it.copy(exportStatus = ExportStatus.Packaging) }
      try {
        val resolver = getApplication<Application>().contentResolver
        val stats = resolver.openOutputStream(uri)?.use { out ->
          repository.writeZipToStream(_uiState.value.config, out)
        } ?: throw IllegalStateException("Could not open target document stream.")
        _uiState.update {
          it.copy(
            exportStatus = ExportStatus.Success(
              message = "Saved ACE-MD-DiamondTechCore.zip (${stats.fileCount} files, ${stats.uncompressedBytes / 1024} KB source)",
              stats = stats,
            ),
          )
        }
      } catch (e: Exception) {
        _uiState.update {
          it.copy(exportStatus = ExportStatus.Error("ZIP export failed: ${e.message ?: "Unknown error"}"))
        }
      }
    }
  }

  suspend fun buildShareableZip(): Result<File> {
    _uiState.update { it.copy(exportStatus = ExportStatus.Packaging) }
    return try {
      val (file, stats) = repository.createCachedZipFile(_uiState.value.config)
      _uiState.update {
        it.copy(
          exportStatus = ExportStatus.Success(
            message = "Prepared shareable ZIP (${stats.fileCount} files, ${file.length() / 1024} KB compressed)",
            stats = stats,
          ),
        )
      }
      Result.success(file)
    } catch (e: Exception) {
      _uiState.update {
        it.copy(exportStatus = ExportStatus.Error("ZIP build failed: ${e.message ?: "Unknown error"}"))
      }
      Result.failure(e)
    }
  }

  fun clearExportStatus() {
    _uiState.update { it.copy(exportStatus = ExportStatus.Idle) }
  }

  fun updateLoveParticipants(sender: String, receiver: String) {
    _uiState.update { it.copy(loveSender = sender, loveReceiver = receiver) }
  }

  fun runLoveSimulation() {
    loveJob?.cancel()
    loveJob = viewModelScope.launch {
      val s = _uiState.value.loveSender.ifBlank { "A€E" }
      val r = _uiState.value.loveReceiver.ifBlank { "Queen" }
      val stages = listOf(
        "I am in love with you... 💓",
        "I really, really do... 💖",
        "I am yours... 💘",
        "$s ❤️ $r",
        "I love you forever, $r 💞✨",
      )
      _uiState.update { it.copy(isLoveRunning = true, loveReactionVisible = false, loveStageText = stages[0]) }
      for (i in 1 until stages.size) {
        delay(1200)
        _uiState.update { it.copy(loveStageText = stages[i]) }
      }
      delay(300)
      _uiState.update { it.copy(loveReactionVisible = true, isLoveRunning = false) }
    }
  }

  fun spinFortuneWheel() {
    if (_uiState.value.isFortuneSpinning) return
    fortuneJob?.cancel()
    fortuneJob = viewModelScope.launch {
      val cfg = _uiState.value.config
      val cost = cfg.spinCost
      val currency = cfg.defaultCurrency
      val usingFree = _uiState.value.fortuneFreeSpins > 0
      var balance = _uiState.value.fortuneBalance
      var freeSpins = _uiState.value.fortuneFreeSpins

      if (!usingFree && balance < cost) {
        balance += 50
        _uiState.update {
          it.copy(
            fortuneBalance = balance,
            fortuneLastResult = "💎 Diamond Tech Core gifted +50 $currency! Spin again.",
          )
        }
        return@launch
      }

      _uiState.update {
        it.copy(isFortuneSpinning = true, fortuneLastResult = "🎡 Spinning wheel... [ 💎 | ⚡ | 👑 ]")
      }
      delay(800)
      _uiState.update {
        it.copy(fortuneLastResult = "🎡 Wheel slowing down... [ 🔥 | 🎁 | 💎 ]")
      }
      delay(800)

      val totalWeight = wheelSegments.sumOf { it.weight }
      var roll = Random.nextInt(totalWeight)
      var picked = wheelSegments.first()
      for (seg in wheelSegments) {
        roll -= seg.weight
        if (roll < 0) {
          picked = seg
          break
        }
      }

      if (usingFree) freeSpins -= 1 else balance -= cost

      val outcomeText = when {
        picked.isFreeSpin -> {
          freeSpins += 1
          picked.label
        }
        picked.isMystery -> {
          val bonus = Random.nextInt(50, 201)
          balance += bonus
          "🎁 Mystery Chest (+$bonus $currency)"
        }
        picked.isBankrupt -> {
          balance = (balance - (balance / 2)).coerceAtLeast(0)
          picked.label
        }
        else -> {
          balance = (balance + picked.delta).coerceAtLeast(0)
          picked.label
        }
      }

      _uiState.update {
        it.copy(
          isFortuneSpinning = false,
          fortuneBalance = balance,
          fortuneFreeSpins = freeSpins,
          fortuneLastResult = "$outcomeText • Balance: $balance $currency",
        )
      }
    }
  }
}
