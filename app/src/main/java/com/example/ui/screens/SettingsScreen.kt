package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LanguageMode
import com.example.data.ThemeMode
import com.example.ui.BibleUiState
import com.example.ui.theme.EthiopicSansFamily
import com.example.ui.theme.EthiopicSerifFamily
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
  state: BibleUiState,
  onBack: () -> Unit,
  onSetTheme: (ThemeMode) -> Unit,
  onSetLanguage: (LanguageMode) -> Unit,
  onSetTextScale: (Float) -> Unit,
  onResetProgress: () -> Unit,
) {
  BackHandler(onBack = onBack)
  var showResetConfirm by remember { mutableStateOf(false) }
  val prefs = state.preferences

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text("Settings & Preferences", style = MaterialTheme.typography.titleLarge)
            Text(
              "ቅጥዕታት ንባብ",
              style = MaterialTheme.typography.labelSmall.copy(fontFamily = EthiopicSansFamily),
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        },
        navigationIcon = {
          IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.background,
        ),
      )
    },
    containerColor = MaterialTheme.colorScheme.background,
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      LazyColumn(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 640.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // Theme Mode
        item {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            Column(modifier = Modifier.padding(18.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Contrast, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Appearance · መልክዕ", style = MaterialTheme.typography.titleMedium.copy(fontFamily = EthiopicSansFamily))
              }
              Spacer(Modifier.height(12.dp))
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ThemeMode.entries.forEach { mode ->
                  FilterChip(
                    selected = prefs.themeMode == mode,
                    onClick = { onSetTheme(mode) },
                    label = {
                      Text("${mode.label} · ${mode.tigrinyaLabel}", fontFamily = EthiopicSansFamily)
                    },
                    modifier = Modifier.testTag("theme_mode_${mode.name.lowercase()}"),
                  )
                }
              }
            }
          }
        }

        // Language Display Mode
        item {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            Column(modifier = Modifier.padding(18.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Language · ቋንቋ", style = MaterialTheme.typography.titleMedium.copy(fontFamily = EthiopicSansFamily))
              }
              Spacer(Modifier.height(12.dp))
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LanguageMode.entries.forEach { mode ->
                  FilterChip(
                    selected = prefs.languageMode == mode,
                    onClick = { onSetLanguage(mode) },
                    label = { Text(mode.label, fontFamily = EthiopicSansFamily) },
                    modifier = Modifier.testTag("lang_mode_${mode.name.lowercase()}"),
                  )
                }
              }
            }
          }
        }

        // Adjustable Text Size
        item {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            Column(modifier = Modifier.padding(18.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  Icon(Icons.Rounded.FormatSize, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                  Text("Text Size · ዓቐን ጽሑፍ", style = MaterialTheme.typography.titleMedium.copy(fontFamily = EthiopicSansFamily))
                }
                Text(
                  text = "${(prefs.textScale * 100).roundToInt()}%",
                  style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                  color = MaterialTheme.colorScheme.primary,
                )
              }
              Spacer(Modifier.height(8.dp))
              Slider(
                value = prefs.textScale,
                onValueChange = onSetTextScale,
                valueRange = 0.88f..1.45f,
                steps = 4,
                modifier = Modifier.testTag("text_scale_slider"),
              )
              Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(modifier = Modifier.padding(12.dp)) {
                  Text(
                    text = "ቃልካ ንመንገደይ ብርሃን እዩ።",
                    style = MaterialTheme.typography.bodyLarge.copy(
                      fontFamily = EthiopicSerifFamily,
                      fontSize = (15.5f * prefs.textScale).sp,
                    ),
                  )
                  Text(
                    text = "Preview: Romans 1–2 · Comfortable offline reading.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
        }

        // Source PDF Verification & Reading Guide Card
        item {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            Column(
              modifier = Modifier.padding(18.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Verified, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                Text("Plan Verification & Guide", style = MaterialTheme.typography.titleMedium)
              }
              Text(
                text = "Source: እምነት ሙሉእ ወንጌል ቤተክርስትያን መቐለ — መደብ ንባብ መጽሓፍ ቅዱስ 2019 ዓ.ም",
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = EthiopicSansFamily),
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "• 52 weeks × 7 columns = 364 daily readings (1,189 chapters across all 66 books).\n" +
                  "• Starts Fri, Jan 1, 2027 — Day 1: ሮሜ 1-2 (Romans 1–2).\n" +
                  "• Week 52 Epistles (Day 358): ይሁ (Jude).\n" +
                  "• Final Week 52 reading (Day 364): ግብ 27-28 (Acts 27–28).\n" +
                  "• 100% offline — all progress, notes, and prayers are saved locally on your device with no account or internet required.",
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = EthiopicSansFamily),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Spacer(Modifier.height(4.dp))
              Text(
                text = "መምርሒ፡ ካብ ዝኾነ ዕለት ክትጅምሩ ትኽእሉ ኢኹም። እንተ ሓሊፍኩም እውን ከይተጨነቕኩም ብቐጻሊ መዓልቲ ቀጽሉ።",
                style = MaterialTheme.typography.bodySmall.copy(
                  fontFamily = EthiopicSerifFamily,
                  color = MaterialTheme.colorScheme.primary,
                ),
              )
            }
          }
        }

        // Reset progress
        item {
          OutlinedButton(
            onClick = { showResetConfirm = true },
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .testTag("reset_progress_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.tertiary),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f)),
          ) {
            Icon(Icons.Rounded.RestartAlt, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Reset Reading Progress")
          }
        }

        item { Spacer(Modifier.height(20.dp)) }
      }
    }
  }

  if (showResetConfirm) {
    AlertDialog(
      onDismissRequest = { showResetConfirm = false },
      title = { Text("Reset Reading Progress?") },
      text = {
        Text("This clears all checked days, chapters, and daily reflection notes. Your Prayer Journal entries will be kept.")
      },
      confirmButton = {
        TextButton(
          onClick = {
            onResetProgress()
            showResetConfirm = false
          },
          colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.tertiary),
        ) {
          Text("Reset")
        }
      },
      dismissButton = {
        TextButton(onClick = { showResetConfirm = false }) {
          Text("Cancel")
        }
      },
    )
  }
}
