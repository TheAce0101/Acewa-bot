package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CommandCatalog
import com.example.ui.ExportStatus
import com.example.ui.StudioUiState
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun BuildExportScreen(
  state: StudioUiState,
  onExportToPhoneDownloads: () -> Unit,
  onDownloadRawSource: () -> Unit,
  onDownloadZip: () -> Unit,
  onPickRawFolder: () -> Unit,
  onShareZip: () -> Unit,
  onOpenDownloadsFolder: () -> Unit,
  onOpenExplorer: () -> Unit,
  onDismissStatus: () -> Unit,
) {
  val config = state.config
  val totalKb = (state.files.sumOf { it.sizeBytes } / 1024).coerceAtLeast(1)

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 760.dp).fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Hero Banner Card
      item {
        Card(
          shape = MaterialTheme.shapes.large,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
          Box(modifier = Modifier.fillMaxWidth().height(210.dp)) {
            Image(
              painter = painterResource(id = R.drawable.img_pp_crest),
              contentDescription = "A€E-MD Diamond Tech Core Crest (pp.png)",
              modifier = Modifier.fillMaxSize(),
              contentScale = ContentScale.Crop,
            )
            Box(
              modifier = Modifier
                .fillMaxSize()
                .background(
                  Brush.verticalGradient(
                    listOf(
                      Color(0x44080B12),
                      Color(0xEB080B12),
                    )
                  )
                )
            )
            Column(
              modifier = Modifier.fillMaxSize().padding(18.dp),
              verticalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Surface(
                  color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                  shape = RoundedCornerShape(50),
                ) {
                  Text(
                    text = "💎 ${config.tagline.uppercase()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                  )
                }
                Surface(
                  color = if (config.privateMode) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.tertiaryContainer,
                  shape = RoundedCornerShape(50),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                  ) {
                    Icon(
                      imageVector = if (config.privateMode) Icons.Filled.Lock else Icons.Filled.Public,
                      contentDescription = "Bot access mode",
                      modifier = Modifier.size(14.dp),
                    )
                    Text(
                      text = if (config.privateMode) "Private Mode" else "Public Mode",
                      style = MaterialTheme.typography.labelSmall,
                    )
                  }
                }
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.Bottom,
              ) {
                Image(
                  painter = painterResource(id = R.drawable.img_pp_crest),
                  contentDescription = "Bot pp.png Asset",
                  contentScale = ContentScale.Crop,
                  modifier = Modifier.size(64.dp).clip(RoundedCornerShape(12.dp)),
                )
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "${config.botName} WhatsApp Bot",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                  )
                  Spacer(modifier = Modifier.height(4.dp))
                  Text(
                    text = "Owner: ${config.ownerName} (${config.ownerLocalNumber}) • Prefix: ${config.prefix}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
        }
      }

      // Quick Stats Row
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          StatPill(
            title = "Project Files",
            value = "${state.files.size}",
            subtitle = "$totalKb KB source",
            modifier = Modifier.weight(1f),
          )
          StatPill(
            title = "Commands",
            value = "${CommandCatalog.commands.size}",
            subtitle = "Modular JS",
            modifier = Modifier.weight(1f),
          )
          StatPill(
            title = "Engine",
            value = "Baileys",
            subtitle = "Node.js 18+",
            modifier = Modifier.weight(1f),
          )
        }
      }

      // Primary ZIP Export Card
      item {
        Card(
          shape = MaterialTheme.shapes.large,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(14.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.FolderZip,
                  contentDescription = "Bot ZIP Archive",
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.padding(12.dp).size(26.dp),
                )
              }
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Local Export — Device Storage Only",
                  style = MaterialTheme.typography.titleLarge,
                )
                Text(
                  text = "No auto-deploy. Explicitly download the raw ACE-MD/ source folder or export a .ZIP archive straight to your device storage.",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }

            Button(
              onClick = onExportToPhoneDownloads,
              enabled = state.exportStatus !is ExportStatus.Packaging,
              modifier = Modifier.fillMaxWidth().height(54.dp).testTag("export_downloads_button"),
              colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
              ),
            ) {
              if (state.exportStatus is ExportStatus.Packaging) {
                CircularProgressIndicator(
                  modifier = Modifier.size(18.dp),
                  strokeWidth = 2.dp,
                  color = MaterialTheme.colorScheme.onPrimary,
                )
              } else {
                Icon(Icons.Filled.PhoneAndroid, contentDescription = "Export ZIP directly to Device Storage")
              }
              Spacer(modifier = Modifier.width(8.dp))
              Text("Export .ZIP to Device Storage", fontWeight = FontWeight.Bold)
            }

            Button(
              onClick = onDownloadRawSource,
              enabled = state.exportStatus !is ExportStatus.Packaging,
              modifier = Modifier.fillMaxWidth().height(54.dp).testTag("download_raw_source_button"),
              colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary,
              ),
            ) {
              Icon(Icons.Filled.Code, contentDescription = "Download Raw Source Code to Device Storage")
              Spacer(modifier = Modifier.width(8.dp))
              Text("Download Raw Source Code (ACE-MD/)", fontWeight = FontWeight.Bold)
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              OutlinedButton(
                onClick = onDownloadZip,
                enabled = state.exportStatus !is ExportStatus.Packaging,
                modifier = Modifier.weight(1f).height(48.dp).testTag("export_zip_button"),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)),
              ) {
                Icon(Icons.Filled.Download, contentDescription = "Save ZIP as", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Save .ZIP As", maxLines = 1)
              }

              OutlinedButton(
                onClick = onPickRawFolder,
                enabled = state.exportStatus !is ExportStatus.Packaging,
                modifier = Modifier.weight(1f).height(48.dp).testTag("pick_raw_folder_button"),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f)),
                colors = ButtonDefaults.outlinedButtonColors(
                  contentColor = MaterialTheme.colorScheme.secondary,
                ),
              ) {
                Icon(Icons.Filled.CreateNewFolder, contentDescription = "Pick folder for raw source", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Raw Folder", maxLines = 1)
              }

              OutlinedButton(
                onClick = onShareZip,
                enabled = state.exportStatus !is ExportStatus.Packaging,
                modifier = Modifier.weight(1f).height(48.dp).testTag("share_zip_button"),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
              ) {
                Icon(Icons.Filled.Share, contentDescription = "Share ZIP", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Share", maxLines = 1)
              }
            }

            AnimatedVisibility(visible = state.exportStatus !is ExportStatus.Idle) {
              val isError = state.exportStatus is ExportStatus.Error
              val canOpenDownloads = (state.exportStatus as? ExportStatus.Success)?.canOpenDownloads == true
              val msg = when (val st = state.exportStatus) {
                is ExportStatus.Packaging -> "Compressing ACE-MD project files into ZIP..."
                is ExportStatus.Success -> st.message
                is ExportStatus.Error -> st.message
                ExportStatus.Idle -> ""
              }
              Surface(
                color = if (isError) MaterialTheme.colorScheme.error.copy(alpha = 0.14f)
                else MaterialTheme.colorScheme.tertiary.copy(alpha = 0.14f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                  1.dp,
                  if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.tertiary,
                ),
                onClick = onDismissStatus,
              ) {
                Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Filled.CheckCircle,
                      contentDescription = "Export status",
                      tint = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.tertiary,
                    )
                    Text(
                      text = msg,
                      style = MaterialTheme.typography.bodyMedium,
                      color = MaterialTheme.colorScheme.onSurface,
                      modifier = Modifier.weight(1f),
                    )
                  }
                  if (canOpenDownloads) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.End,
                    ) {
                      TextButton(onClick = onOpenDownloadsFolder) {
                        Icon(Icons.Filled.FolderOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Open Downloads")
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }

      // Architecture & Deployment Quickstart
      item {
        Card(
          shape = MaterialTheme.shapes.large,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Outlined.Terminal,
                  contentDescription = "Deploy guide",
                  tint = MaterialTheme.colorScheme.secondary,
                )
                Text("Local Package Contents", style = MaterialTheme.typography.titleMedium)
              }
              OutlinedButton(
                onClick = onOpenExplorer,
                modifier = Modifier.testTag("browse_files_button"),
              ) {
                Icon(Icons.Outlined.Code, contentDescription = "Browse code", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Inspect Files")
              }
            }

            Surface(
              color = MaterialTheme.colorScheme.background,
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = "ACE-MD/\n├── index.js, handler.js, settings.js\n├── package.json, .env.example, .gitignore, README.md\n├── assets/pp.png (menu, alive, owner & downloads)\n├── data/ (state.json, fortune.json)\n├── lib/ (permissions.js, store.js, media.js)\n└── commands/ (owner, bot, group, ai, downloader)",
                fontFamily = JetBrainsMonoFontFamily,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(14.dp),
              )
            }

            ChecklistRow(
              title = "Clean Command Rules Enforced",
              detail = "Includes .song, .give & .fortune (.spin). Excludes .laugh, .play & .pay.",
            )
            ChecklistRow(
              title = "Access Middleware Active",
              detail = if (config.privateMode) "Private Mode ON — Owner (${config.ownerLocalNumber}) & authorized JIDs only."
              else "Public Mode ON — Toggle anytime in Configure or via .private on.",
            )
            ChecklistRow(
              title = "Stealth & Recovery Ready",
              detail = "Anti-delete (${if (config.antiDelete) "ON" else "OFF"}), Auto-Crown (${if (config.autoCrown) "ON" else "OFF"}), Silent VV & Status Saver.",
            )
          }
        }
      }
    }
  }
}

@Composable
private fun StatPill(
  title: String,
  value: String,
  subtitle: String,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier,
    shape = MaterialTheme.shapes.medium,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      Text(
        text = title,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = value,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.primary,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.secondary,
      )
    }
  }
}

@Composable
private fun ChecklistRow(title: String, detail: String) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
    verticalAlignment = Alignment.Top,
  ) {
    Icon(
      imageVector = Icons.Outlined.VerifiedUser,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.tertiary,
      modifier = Modifier.padding(top = 2.dp).size(18.dp),
    )
    Column {
      Text(title, style = MaterialTheme.typography.labelLarge)
      Text(
        detail,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
