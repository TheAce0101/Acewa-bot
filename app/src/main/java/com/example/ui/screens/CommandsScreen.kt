package com.example.ui.screens

import android.widget.Toast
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CommandCatalog
import com.example.model.AccessLevel
import com.example.model.CommandCategory
import com.example.model.CommandSpec
import com.example.ui.StudioUiState
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun CommandsScreen(
  state: StudioUiState,
  onSearchChange: (String) -> Unit,
  onSelectCategory: (CommandCategory) -> Unit,
  onLoveParticipantsChange: (String, String) -> Unit,
  onRunLoveSim: () -> Unit,
  onSpinFortune: () -> Unit,
) {
  var selectedTab by remember { mutableIntStateOf(0) }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(modifier = Modifier.widthIn(max = 760.dp).fillMaxSize().padding(16.dp)) {
      SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        SegmentedButton(
          selected = selectedTab == 0,
          onClick = { selectedTab = 0 },
          shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
          modifier = Modifier.testTag("tab_catalog"),
        ) {
          Text("Commands (${CommandCatalog.commands.size})")
        }
        SegmentedButton(
          selected = selectedTab == 1,
          onClick = { selectedTab = 1 },
          shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
          modifier = Modifier.testTag("tab_simulators"),
        ) {
          Text("Live Simulators")
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      if (selectedTab == 0) {
        CommandCatalogTab(
          state = state,
          onSearchChange = onSearchChange,
          onSelectCategory = onSelectCategory,
        )
      } else {
        SimulatorsTab(
          state = state,
          onLoveParticipantsChange = onLoveParticipantsChange,
          onRunLoveSim = onRunLoveSim,
          onSpinFortune = onSpinFortune,
        )
      }
    }
  }
}

@Composable
private fun CommandCatalogTab(
  state: StudioUiState,
  onSearchChange: (String) -> Unit,
  onSelectCategory: (CommandCategory) -> Unit,
) {
  Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    OutlinedTextField(
      value = state.commandSearch,
      onValueChange = onSearchChange,
      leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = "Search commands") },
      placeholder = { Text("Search .song, .fortune, .vv, .give...") },
      singleLine = true,
      modifier = Modifier.fillMaxWidth().testTag("command_search_input"),
    )

    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      items(CommandCategory.entries) { cat ->
        FilterChip(
          selected = state.selectedCategory == cat,
          onClick = { onSelectCategory(cat) },
          label = { Text(cat.label) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.primary,
          ),
        )
      }
    }

    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(bottom = 16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      items(state.filteredCommands, key = { it.name }) { cmd ->
        CommandItemCard(cmd = cmd, prefix = state.config.prefix)
      }
    }
  }
}

@Composable
private fun CommandItemCard(cmd: CommandSpec, prefix: String) {
  Card(
    shape = MaterialTheme.shapes.medium,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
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
          Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(8.dp),
          ) {
            Text(
              text = cmd.reactionEmoji,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
          }
          Text(
            text = "${prefix}${cmd.name}",
            style = MaterialTheme.typography.titleMedium,
            fontFamily = JetBrainsMonoFontFamily,
            color = MaterialTheme.colorScheme.primary,
          )
        }

        val badgeColor = when (cmd.access) {
          AccessLevel.OWNER_ONLY -> MaterialTheme.colorScheme.secondaryContainer
          AccessLevel.GROUP_ADMIN -> MaterialTheme.colorScheme.primaryContainer
          AccessLevel.PUBLIC -> MaterialTheme.colorScheme.tertiaryContainer
        }
        Surface(color = badgeColor, shape = RoundedCornerShape(50)) {
          Text(
            text = cmd.access.label,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }

      Text(
        text = cmd.description,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = "Usage: ${cmd.usage}",
        style = MaterialTheme.typography.labelSmall,
        fontFamily = JetBrainsMonoFontFamily,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun SimulatorsTab(
  state: StudioUiState,
  onLoveParticipantsChange: (String, String) -> Unit,
  onRunLoveSim: () -> Unit,
  onSpinFortune: () -> Unit,
) {
  val clipboard = LocalClipboardManager.current
  val context = LocalContext.current
  val config = state.config
  val modeText = if (config.privateMode) "𝐏𝐫𝐢𝐯𝐚𝐭𝐞" else "𝐏𝐮𝐛𝐥𝐢𝐜"

  val menuPreview = buildString {
    appendLine("━━━━━━━━━━◆💎◆━━━━━━━━━━◆")
    appendLine("💎 ${config.styledBotName} 💎")
    appendLine("⚡ 《${config.tagline}》⚡")
    appendLine("━━━━━━━━━━◆💎◆━━━━━━━━━━◆")
    appendLine()
    appendLine("»»» 𝐎𝐰𝐧𝐞𝐫    : ${config.ownerAlias}")
    appendLine("»»» 𝐏𝐫𝐞𝐟𝐢𝐱   : ${config.prefix}")
    appendLine("»»» 𝐌𝐨𝐝𝐞     : $modeText")
    appendLine("»»» 𝐒𝐩𝐞𝐞𝐝    : 14ms ⚡")
    appendLine("»»» 𝐑𝐮𝐧𝐭𝐢𝐦𝐞  : 2h 18m 42s")
    appendLine("»»» 𝐂𝐨𝐦𝐦𝐚𝐧𝐝𝐬 : ${CommandCatalog.commands.size}")
    appendLine("»»» 𝐔𝐬𝐞𝐫     : ${config.ownerName} 💎")
    appendLine()
    appendLine("╔═══════════════╗")
    appendLine("  👑 *OWNER*👑 >[ ${config.ownerName} ]")
    appendLine("Owener number>[${config.ownerLocalNumber}]")
    appendLine("╠───────────────╣")
    appendLine("║ ➣ *.alwaysonline* ... *.lastseen*")
    appendLine("╚═══════════════╝")
    appendLine("╔═══════════════╗")
    appendLine("  💻 *BOT* • 👥 *GROUP* • 🤖 *AI* • 📥 *DOWNLOADER*")
    appendLine("╚═══════════════╝")
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(bottom = 16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // .love Live Edit Simulator
    item {
      Card(
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text("💓 .love Live-Edit Simulator", style = MaterialTheme.typography.titleMedium)
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
              value = state.loveSender,
              onValueChange = { onLoveParticipantsChange(it, state.loveReceiver) },
              label = { Text("Sender") },
              singleLine = true,
              modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
              value = state.loveReceiver,
              onValueChange = { onLoveParticipantsChange(state.loveSender, it) },
              label = { Text("Receiver") },
              singleLine = true,
              modifier = Modifier.weight(1f),
            )
          }

          Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = state.loveStageText,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f),
              )
              AnimatedVisibility(visible = state.loveReactionVisible) {
                Surface(
                  color = MaterialTheme.colorScheme.background,
                  shape = RoundedCornerShape(50),
                ) {
                  Text("❤️", modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                }
              }
            }
          }

          Button(
            onClick = onRunLoveSim,
            enabled = !state.isLoveRunning,
            modifier = Modifier.fillMaxWidth().testTag("simulate_love_button"),
          ) {
            Icon(Icons.Filled.Favorite, contentDescription = "Run .love animation")
            Spacer(modifier = Modifier.width(8.dp))
            Text(if (state.isLoveRunning) "Editing Single Message..." else "Simulate .love 5-Stage Edit")
          }
        }
      }
    }

    // .fortune Wheel of Fortune Simulator
    item {
      Card(
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text("🎡 .fortune Wheel Simulator", style = MaterialTheme.typography.titleMedium)
            Surface(
              color = MaterialTheme.colorScheme.secondaryContainer,
              shape = RoundedCornerShape(50),
            ) {
              Text(
                text = "💎 ${state.fortuneBalance} ${config.defaultCurrency}",
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
              )
            }
          }

          Surface(
            color = MaterialTheme.colorScheme.background,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = state.fortuneLastResult,
              style = MaterialTheme.typography.bodyLarge,
              color = MaterialTheme.colorScheme.secondary,
              modifier = Modifier.padding(14.dp),
            )
          }

          Button(
            onClick = onSpinFortune,
            enabled = !state.isFortuneSpinning,
            modifier = Modifier.fillMaxWidth().testTag("simulate_fortune_button"),
          ) {
            Icon(Icons.Filled.Casino, contentDescription = "Spin Wheel of Fortune")
            Spacer(modifier = Modifier.width(8.dp))
            Text(if (state.isFortuneSpinning) "Spinning Wheel..." else "Spin Wheel (${config.spinCost} ${config.defaultCurrency})")
          }
        }
      }
    }

    // .menu & .alive Live Image + Caption Preview
    item {
      Card(
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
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
              Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
              Text(".menu & .alive Media Preview", style = MaterialTheme.typography.titleMedium)
            }
            IconButton(
              onClick = {
                clipboard.setText(AnnotatedString(menuPreview))
                Toast.makeText(context, "Copied .menu header", Toast.LENGTH_SHORT).show()
              },
            ) {
              Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy menu preview", modifier = Modifier.size(18.dp))
            }
          }
          Image(
            painter = painterResource(id = R.drawable.img_pp_crest),
            contentDescription = "Menu, Alive & Owner Crest Image (pp.png)",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(12.dp)),
          )
          Surface(
            color = MaterialTheme.colorScheme.background,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = menuPreview.trimEnd(),
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 12.sp,
              lineHeight = 18.sp,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.padding(14.dp),
            )
          }
        }
      }
    }

    // Downloads Background (./assets/pp.png) Preview
    item {
      Card(
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      ) {
        Box(modifier = Modifier.fillMaxWidth().height(180.dp)) {
          Image(
            painter = painterResource(id = R.drawable.img_pp_crest),
            contentDescription = "Downloads Background (./assets/pp.png)",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(
                Brush.verticalGradient(listOf(Color(0x33080B12), Color(0xEE080B12)))
              )
          )
          Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Bottom,
          ) {
            Text(
              text = "📥 Downloads Background (./assets/pp.png)",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.secondary,
            )
            Text(
              text = "Attached to .menu, .alive, .owner, .song, .video, .wallpaper & .angel",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }
    }
  }
}
