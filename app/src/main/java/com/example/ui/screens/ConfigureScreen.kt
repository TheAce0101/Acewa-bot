package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.BotConfig

@Composable
fun ConfigureScreen(
  config: BotConfig,
  onUpdate: ((BotConfig) -> BotConfig) -> Unit,
  onReset: () -> Unit,
) {
  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 760.dp).fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text("settings.js Configurator", style = MaterialTheme.typography.headlineMedium)
            Text(
              "Changes automatically update settings.js inside your exported ZIP.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          OutlinedButton(
            onClick = onReset,
            modifier = Modifier.testTag("reset_config_button"),
          ) {
            Icon(Icons.Outlined.RestartAlt, contentDescription = "Reset defaults")
            Text("Reset")
          }
        }
      }

      // Core Identity
      item {
        ConfigSectionCard(title = "Core Identity & Owner") {
          ConfigField(
            label = "Bot Name",
            value = config.botName,
            tag = "input_bot_name",
            onChange = { v -> onUpdate { it.copy(botName = v) } },
          )
          ConfigField(
            label = "Brand Tagline",
            value = config.tagline,
            tag = "input_tagline",
            onChange = { v -> onUpdate { it.copy(tagline = v) } },
          )
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ConfigField(
              label = "Prefix",
              value = config.prefix,
              tag = "input_prefix",
              modifier = Modifier.weight(0.35f),
              onChange = { v -> onUpdate { it.copy(prefix = v.take(2)) } },
            )
            ConfigField(
              label = "Timezone",
              value = config.timezone,
              tag = "input_timezone",
              modifier = Modifier.weight(0.65f),
              onChange = { v -> onUpdate { it.copy(timezone = v) } },
            )
          }
          ConfigField(
            label = "Owner Name",
            value = config.ownerName,
            tag = "input_owner_name",
            onChange = { v -> onUpdate { it.copy(ownerName = v) } },
          )
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ConfigField(
              label = "Owner Local No.",
              value = config.ownerLocalNumber,
              tag = "input_owner_local",
              modifier = Modifier.weight(1f),
              onChange = { v -> onUpdate { it.copy(ownerLocalNumber = v) } },
            )
            ConfigField(
              label = "Owner Intl No.",
              value = config.ownerNumber,
              tag = "input_owner_intl",
              modifier = Modifier.weight(1f),
              onChange = { v -> onUpdate { it.copy(ownerNumber = v) } },
            )
          }
          ConfigField(
            label = "Bot Number",
            value = config.botNumber,
            tag = "input_bot_number",
            onChange = { v -> onUpdate { it.copy(botNumber = v) } },
          )
        }
      }

      // Access Control & Channel
      item {
        ConfigSectionCard(title = "Access Control, Channel & Economy") {
          ToggleRow(
            title = "Private Mode (.private on)",
            subtitle = "Block all unauthorized users silently; only owner & authorized JIDs run commands",
            checked = config.privateMode,
            tag = "toggle_private_mode",
            onCheckedChange = { v -> onUpdate { it.copy(privateMode = v) } },
          )
          HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
          ConfigField(
            label = "Authorized JIDs / Numbers (comma-separated)",
            value = config.authorizedJids,
            tag = "input_authorized_jids",
            onChange = { v -> onUpdate { it.copy(authorizedJids = v) } },
          )
          ConfigField(
            label = "Channel JID (@newsletter)",
            value = config.channelJid,
            tag = "input_channel_jid",
            onChange = { v -> onUpdate { it.copy(channelJid = v) } },
          )
          ConfigField(
            label = "Channel Auto-React Emojis",
            value = config.autoChannelReactEmojis,
            tag = "input_channel_emojis",
            onChange = { v -> onUpdate { it.copy(autoChannelReactEmojis = v) } },
          )
          ConfigField(
            label = "Currency / Points Name (.fortune & .give)",
            value = config.defaultCurrency,
            tag = "input_currency",
            onChange = { v -> onUpdate { it.copy(defaultCurrency = v) } },
          )
        }
      }

      // Automation Toggles
      item {
        ConfigSectionCard(title = "Default Stealth & Automation Toggles") {
          ToggleRow(
            title = "Always Online",
            subtitle = "Keep presence permanently Available (auto-disables Always Offline)",
            checked = config.alwaysOnline,
            tag = "toggle_always_online",
            onCheckedChange = { v ->
              onUpdate { it.copy(alwaysOnline = v, alwaysOffline = if (v) false else it.alwaysOffline) }
            },
          )
          ToggleRow(
            title = "Always Offline (Stealth)",
            subtitle = "Hide online status, blue ticks & status receipts (auto-disables Always Online)",
            checked = config.alwaysOffline,
            tag = "toggle_always_offline",
            onCheckedChange = { v ->
              onUpdate { it.copy(alwaysOffline = v, alwaysOnline = if (v) false else it.alwaysOnline) }
            },
          )
          ToggleRow(
            title = "Auto Crown (👑)",
            subtitle = "React with 👑 to owner messages across connected chats",
            checked = config.autoCrown,
            tag = "toggle_auto_crown",
            onCheckedChange = { v -> onUpdate { it.copy(autoCrown = v) } },
          )
          ToggleRow(
            title = "Anti-Delete Recovery",
            subtitle = "Forward deleted messages cleanly to owner DM",
            checked = config.antiDelete,
            tag = "toggle_anti_delete",
            onCheckedChange = { v -> onUpdate { it.copy(antiDelete = v) } },
          )
          ToggleRow(
            title = "Auto Channel React",
            subtitle = "Auto-follow configured channel JID and react to posts",
            checked = config.autoChannelReact,
            tag = "toggle_auto_channel_react",
            onCheckedChange = { v -> onUpdate { it.copy(autoChannelReact = v) } },
          )
          ToggleRow(
            title = "Auto Status View",
            subtitle = "Automatically view WhatsApp statuses",
            checked = config.autoStatus,
            tag = "toggle_auto_status",
            onCheckedChange = { v -> onUpdate { it.copy(autoStatus = v) } },
          )
          ToggleRow(
            title = "Auto Blue Ticks",
            subtitle = "Send read receipts on incoming messages (ignored in Always Offline)",
            checked = config.autoBlue,
            tag = "toggle_auto_blue",
            onCheckedChange = { v -> onUpdate { it.copy(autoBlue = v) } },
          )
          ToggleRow(
            title = "Anti-Call Reject",
            subtitle = "Automatically reject incoming WhatsApp voice/video calls",
            checked = config.antiCall,
            tag = "toggle_anti_call",
            onCheckedChange = { v -> onUpdate { it.copy(antiCall = v) } },
          )
        }
      }
    }
  }
}

@Composable
private fun ConfigSectionCard(
  title: String,
  content: @Composable () -> Unit,
) {
  Card(
    shape = MaterialTheme.shapes.large,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
      )
      content()
    }
  }
}

@Composable
private fun ConfigField(
  label: String,
  value: String,
  tag: String,
  modifier: Modifier = Modifier,
  onChange: (String) -> Unit,
) {
  OutlinedTextField(
    value = value,
    onValueChange = onChange,
    label = { Text(label) },
    singleLine = true,
    modifier = modifier.fillMaxWidth().testTag(tag),
  )
}

@Composable
private fun ToggleRow(
  title: String,
  subtitle: String,
  checked: Boolean,
  tag: String,
  onCheckedChange: (Boolean) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
      Text(title, style = MaterialTheme.typography.labelLarge)
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      modifier = Modifier.testTag(tag),
    )
  }
}
