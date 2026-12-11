package com.example

import android.app.DownloadManager
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.FolderZip
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AceMdViewModel
import com.example.ui.screens.BuildExportScreen
import com.example.ui.screens.CommandsScreen
import com.example.ui.screens.ConfigureScreen
import com.example.ui.screens.ExplorerScreen
import com.example.ui.theme.AceMdTheme
import kotlinx.coroutines.launch

enum class StudioDestination(
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val tag: String,
) {
  EXPORT("Export", Icons.Filled.FolderZip, Icons.Outlined.FolderZip, "nav_export"),
  CONFIGURE("Config", Icons.Filled.Tune, Icons.Outlined.Tune, "nav_config"),
  EXPLORER("Files", Icons.Filled.Code, Icons.Outlined.Code, "nav_files"),
  COMMANDS("Commands", Icons.Filled.Terminal, Icons.Outlined.Terminal, "nav_commands"),
}

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      AceMdTheme {
        AceMdStudioApp()
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AceMdStudioApp(viewModel: AceMdViewModel = viewModel()) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  var currentDestination by rememberSaveable { mutableStateOf(StudioDestination.EXPORT) }
  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  val createZipLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("application/zip")
  ) { uri ->
    if (uri != null) {
      viewModel.exportZipToUri(uri)
    }
  }

  val openRawFolderLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocumentTree()
  ) { treeUri ->
    if (treeUri != null) {
      viewModel.exportRawSourceToTreeUri(treeUri)
    }
  }

  val shareZipAction: () -> Unit = {
    scope.launch {
      viewModel.buildShareableZip().onSuccess { file ->
        val contentUri = FileProvider.getUriForFile(
          context,
          "${context.packageName}.fileprovider",
          file,
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
          type = "application/zip"
          putExtra(Intent.EXTRA_STREAM, contentUri)
          putExtra(Intent.EXTRA_SUBJECT, "A€E-MD Diamond Tech Core WhatsApp Bot")
          addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share A€E-MD Bot ZIP"))
      }
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useRail = maxWidth >= 600.dp

    Scaffold(
      containerColor = MaterialTheme.colorScheme.background,
      contentWindowInsets = WindowInsets.safeDrawing,
      topBar = {
        CenterAlignedTopAppBar(
          title = {
            Text(
              text = "💎 ${uiState.config.botName} Studio",
              style = MaterialTheme.typography.titleLarge,
            )
          },
          colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            titleContentColor = MaterialTheme.colorScheme.onBackground,
          ),
        )
      },
      bottomBar = {
        if (!useRail) {
          NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            windowInsets = WindowInsets.navigationBars,
          ) {
            StudioDestination.entries.forEach { dest ->
              val selected = currentDestination == dest
              NavigationBarItem(
                selected = selected,
                onClick = { currentDestination = dest },
                icon = {
                  Icon(
                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                    contentDescription = dest.label,
                  )
                },
                label = { Text(dest.label) },
                modifier = Modifier.testTag(dest.tag),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        if (useRail) {
          NavigationRail(
            containerColor = MaterialTheme.colorScheme.surface,
            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
          ) {
            StudioDestination.entries.forEach { dest ->
              val selected = currentDestination == dest
              NavigationRailItem(
                selected = selected,
                onClick = { currentDestination = dest },
                icon = {
                  Icon(
                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                    contentDescription = dest.label,
                  )
                },
                label = { Text(dest.label) },
                modifier = Modifier.testTag(dest.tag),
              )
            }
          }
        }

        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
          when (currentDestination) {
            StudioDestination.EXPORT -> BuildExportScreen(
              state = uiState,
              onExportToPhoneDownloads = viewModel::exportToDeviceDownloads,
              onDownloadRawSource = viewModel::exportRawSourceToDeviceDownloads,
              onDownloadZip = { createZipLauncher.launch("ACE-MD-DiamondTechCore.zip") },
              onPickRawFolder = { openRawFolderLauncher.launch(null) },
              onShareZip = shareZipAction,
              onOpenDownloadsFolder = {
                runCatching {
                  context.startActivity(Intent(DownloadManager.ACTION_VIEW_DOWNLOADS))
                }.onFailure {
                  Toast.makeText(context, "Saved in Phone Storage / Download", Toast.LENGTH_SHORT).show()
                }
              },
              onOpenExplorer = { currentDestination = StudioDestination.EXPLORER },
              onDismissStatus = viewModel::clearExportStatus,
            )

            StudioDestination.CONFIGURE -> ConfigureScreen(
              config = uiState.config,
              onUpdate = viewModel::updateConfig,
              onReset = viewModel::resetConfig,
            )

            StudioDestination.EXPLORER -> ExplorerScreen(
              files = uiState.files,
              selectedFile = uiState.selectedFile,
              onSelectFile = viewModel::selectFile,
              onDownloadFile = { file ->
                viewModel.downloadSingleFile(file) { msg ->
                  Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                }
              },
            )

            StudioDestination.COMMANDS -> CommandsScreen(
              state = uiState,
              onSearchChange = viewModel::updateCommandSearch,
              onSelectCategory = viewModel::selectCategory,
              onLoveParticipantsChange = viewModel::updateLoveParticipants,
              onRunLoveSim = viewModel::runLoveSimulation,
              onSpinFortune = viewModel::spinFortuneWheel,
            )
          }
        }
      }
    }
  }
}
