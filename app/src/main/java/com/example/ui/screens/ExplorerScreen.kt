package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BotFileEntry
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun ExplorerScreen(
  files: List<BotFileEntry>,
  selectedFile: BotFileEntry?,
  onSelectFile: (BotFileEntry) -> Unit,
  onDownloadFile: (BotFileEntry) -> Unit,
) {
  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val isWide = maxWidth >= 700.dp

    if (isWide) {
      Row(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        Card(
          modifier = Modifier.width(280.dp).fillMaxHeight(),
          shape = MaterialTheme.shapes.large,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
          LazyColumn(
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            item {
              Text(
                "ACE-MD/ (${files.size} files)",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(4.dp),
              )
            }
            items(files, key = { it.relativePath }) { file ->
              val isSelected = file.relativePath == selectedFile?.relativePath
              Surface(
                onClick = { onSelectFile(file) },
                shape = RoundedCornerShape(12.dp),
                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                border = if (isSelected) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
                modifier = Modifier.fillMaxWidth().testTag("file_item_${file.fileName}"),
              ) {
                Row(
                  modifier = Modifier.padding(12.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Icon(
                    imageVector = Icons.Outlined.Description,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  Column {
                    Text(
                      text = file.relativePath,
                      style = MaterialTheme.typography.labelLarge,
                      fontFamily = JetBrainsMonoFontFamily,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                      text = "${file.lineCount} lines • ${(file.sizeBytes / 1024.0).let { "%.1f".format(it) }} KB",
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
              }
            }
          }
        }

        CodeViewerCard(
          file = selectedFile,
          onDownloadFile = onDownloadFile,
          modifier = Modifier.weight(1f).fillMaxHeight(),
        )
      }
    } else {
      Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text("Project Explorer", style = MaterialTheme.typography.headlineMedium)
        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items(files, key = { it.relativePath }) { file ->
            val isSelected = file.relativePath == selectedFile?.relativePath
            FilterChip(
              selected = isSelected,
              onClick = { onSelectFile(file) },
              label = {
                Text(
                  text = file.relativePath,
                  fontFamily = JetBrainsMonoFontFamily,
                  fontSize = 12.sp,
                )
              },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                selectedLabelColor = MaterialTheme.colorScheme.primary,
              ),
              modifier = Modifier.testTag("file_chip_${file.fileName}"),
            )
          }
        }
        CodeViewerCard(
          file = selectedFile,
          onDownloadFile = onDownloadFile,
          modifier = Modifier.weight(1f).fillMaxWidth(),
        )
      }
    }
  }
}

@Composable
private fun CodeViewerCard(
  file: BotFileEntry?,
  onDownloadFile: (BotFileEntry) -> Unit,
  modifier: Modifier = Modifier,
) {
  val clipboard = LocalClipboardManager.current
  val context = LocalContext.current

  Card(
    modifier = modifier,
    shape = MaterialTheme.shapes.large,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
  ) {
    if (file == null) {
      Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Text("Select a file to inspect its source code.", style = MaterialTheme.typography.bodyLarge)
      }
      return@Card
    }

    Column(modifier = Modifier.fillMaxSize()) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "ACE-MD/${file.relativePath}",
            style = MaterialTheme.typography.titleMedium,
            fontFamily = JetBrainsMonoFontFamily,
            color = MaterialTheme.colorScheme.primary,
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = "${file.description} (${file.lineCount} lines)",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = { onDownloadFile(file) },
            modifier = Modifier.testTag("download_single_file_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.Download,
              contentDescription = "Download file to phone Downloads",
              tint = MaterialTheme.colorScheme.primary,
            )
          }
          IconButton(
            onClick = {
              clipboard.setText(AnnotatedString(file.content))
              Toast.makeText(context, "Copied ${file.fileName}", Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier.testTag("copy_code_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.ContentCopy,
              contentDescription = "Copy file source code",
              tint = MaterialTheme.colorScheme.secondary,
            )
          }
        }
      }

      Surface(
        color = MaterialTheme.colorScheme.background,
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxSize(),
      ) {
        val vScroll = rememberScrollState()
        val hScroll = rememberScrollState()
        if (file.isBinary) {
          Column(
            modifier = Modifier.fillMaxSize().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            val previewRes = when (file.relativePath) {
              "assets/henz.jpg" -> R.drawable.img_henz_bg
              else -> R.drawable.img_menu_crest
            }
            if (file.relativePath == "assets/henz.jpg" || file.relativePath == "assets/menu_image.jpg") {
              Image(
                painter = painterResource(id = previewRes),
                contentDescription = file.description,
                contentScale = ContentScale.Fit,
                modifier = Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(14.dp)),
              )
            }
            Text(
              text = file.content,
              fontFamily = JetBrainsMonoFontFamily,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.primary,
            )
          }
        } else {
          SelectionContainer {
            Text(
              text = file.content,
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 12.sp,
              lineHeight = 18.sp,
              color = MaterialTheme.colorScheme.onBackground,
              modifier = Modifier
                .fillMaxSize()
                .verticalScroll(vScroll)
                .horizontalScroll(hScroll)
                .padding(14.dp),
            )
          }
        }
      }
    }
  }
}
