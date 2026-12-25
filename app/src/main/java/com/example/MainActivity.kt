package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.LanguageMode
import com.example.data.PlanFilter
import com.example.data.ThemeMode
import com.example.ui.AppDestination
import com.example.ui.BibleViewModel
import com.example.ui.screens.DailyReadingScreen
import com.example.ui.screens.JournalScreen
import com.example.ui.screens.PlanScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.DailyBibleTheme
import com.example.ui.theme.DisplaySerifFamily
import com.example.ui.theme.EthiopicSansFamily

class MainActivity : ComponentActivity() {
  private val viewModel: BibleViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val state by viewModel.uiState.collectAsStateWithLifecycle()
      val systemDark = isSystemInDarkTheme()
      val useDark = when (state.preferences.themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
      }

      DailyBibleTheme(
        darkTheme = useDark,
        textScale = state.preferences.textScale,
      ) {
        BibleReaderApp(
          viewModel = viewModel,
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BibleReaderApp(viewModel: BibleViewModel) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  var currentTab by rememberSaveable { mutableStateOf(AppDestination.TODAY) }
  var showSettings by rememberSaveable { mutableStateOf(false) }
  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(state.toastMessage) {
    state.toastMessage?.let { msg ->
      snackbarHostState.showSnackbar(msg)
      viewModel.clearToast()
    }
  }

  if (showSettings) {
    SettingsScreen(
      state = state,
      onBack = { showSettings = false },
      onSetTheme = viewModel::setThemeMode,
      onSetLanguage = viewModel::setLanguageMode,
      onSetTextScale = viewModel::setTextScale,
      onResetProgress = viewModel::resetAllProgress,
    )
    return
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val isExpanded = maxWidth >= 600.dp

    val navItems = remember {
      listOf(
        Triple(AppDestination.TODAY, Icons.Rounded.MenuBook, Icons.Outlined.MenuBook),
        Triple(AppDestination.PLAN, Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth),
        Triple(AppDestination.PROGRESS, Icons.Rounded.BarChart, Icons.Outlined.BarChart),
        Triple(AppDestination.JOURNAL, Icons.Rounded.EditNote, Icons.Outlined.EditNote),
      )
    }

    Row(modifier = Modifier.fillMaxSize()) {
      if (isExpanded) {
        NavigationRail(
          containerColor = MaterialTheme.colorScheme.surface,
        ) {
          navItems.forEach { (dest, activeIcon, inactiveIcon) ->
            val selected = currentTab == dest
            NavigationRailItem(
              selected = selected,
              onClick = { currentTab = dest },
              icon = {
                Icon(
                  imageVector = if (selected) activeIcon else inactiveIcon,
                  contentDescription = dest.labelEnglish,
                )
              },
              label = {
                Text(
                  text = when (state.preferences.languageMode) {
                    LanguageMode.TIGRINYA -> dest.labelTigrinya
                    else -> dest.labelEnglish
                  },
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  fontFamily = EthiopicSansFamily,
                )
              },
              modifier = Modifier.testTag("nav_${dest.name.lowercase()}"),
            )
          }
        }
      }

      Scaffold(
        modifier = Modifier.weight(1f),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
          TopAppBar(
            title = {
              Column {
                Text(
                  text = "My Daily Bible Reading 2027",
                  style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = DisplaySerifFamily,
                    fontWeight = FontWeight.Bold,
                  ),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = when (currentTab) {
                    AppDestination.TODAY -> "መዓልታዊ ንባብ · Offline Ready"
                    AppDestination.PLAN -> "52 Weeks · 364 Daily Readings"
                    AppDestination.PROGRESS -> "ምዕባለ ንባብ · Reading Dashboard"
                    AppDestination.JOURNAL -> "ጸሎትን ማስታወሻን · Prayer & Notes"
                  },
                  style = MaterialTheme.typography.labelSmall.copy(fontFamily = EthiopicSansFamily),
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            },
            actions = {
              IconButton(
                onClick = { showSettings = true },
                modifier = Modifier.testTag("open_settings_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Settings,
                  contentDescription = "Settings and reading preferences",
                )
              }
            },
            colors = TopAppBarDefaults.topAppBarColors(
              containerColor = MaterialTheme.colorScheme.background,
            ),
          )
        },
        bottomBar = {
          if (!isExpanded) {
            NavigationBar(
              containerColor = MaterialTheme.colorScheme.surface,
              tonalElevation = 2.dp,
            ) {
              navItems.forEach { (dest, activeIcon, inactiveIcon) ->
                val selected = currentTab == dest
                NavigationBarItem(
                  selected = selected,
                  onClick = { currentTab = dest },
                  icon = {
                    Icon(
                      imageVector = if (selected) activeIcon else inactiveIcon,
                      contentDescription = dest.labelEnglish,
                    )
                  },
                  label = {
                    Text(
                      text = when (state.preferences.languageMode) {
                        LanguageMode.TIGRINYA -> dest.labelTigrinya
                        else -> dest.labelEnglish
                      },
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                      fontFamily = EthiopicSansFamily,
                    )
                  },
                  modifier = Modifier.testTag("nav_${dest.name.lowercase()}"),
                )
              }
            }
          }
        },
      ) { innerPadding ->
        if (state.isLoading) {
          androidx.compose.foundation.layout.Box(
            modifier = Modifier
              .fillMaxSize()
              .padding(innerPadding),
            contentAlignment = Alignment.Center,
          ) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
          }
        } else {
          Crossfade(
            targetState = currentTab,
            modifier = Modifier.padding(innerPadding),
            label = "main_tab_crossfade",
          ) { tab ->
            when (tab) {
              AppDestination.TODAY -> DailyReadingScreen(
                state = state,
                onPreviousDay = viewModel::previousDay,
                onNextDay = viewModel::nextDay,
                onJumpToToday = viewModel::jumpToToday,
                onToggleChapter = viewModel::toggleChapter,
                onToggleDayComplete = viewModel::toggleDayCompleted,
                onSaveReflection = viewModel::saveReflection,
                onOpenCatchUp = {
                  viewModel.setPlanFilter(PlanFilter.CATCH_UP)
                  currentTab = AppDestination.PLAN
                },
              )

              AppDestination.PLAN -> PlanScreen(
                state = state,
                onSelectFilter = viewModel::setPlanFilter,
                onSearchChange = viewModel::setPlanSearch,
                onOpenDay = { dayNumber ->
                  viewModel.selectDay(dayNumber)
                  currentTab = AppDestination.TODAY
                },
                onToggleDayComplete = viewModel::toggleDayCompleted,
              )

              AppDestination.PROGRESS -> ProgressScreen(
                state = state,
                onOpenWeek = { weekNumber ->
                  viewModel.setPlanFilter(PlanFilter.ALL)
                  viewModel.setPlanSearch("Week $weekNumber")
                  currentTab = AppDestination.PLAN
                },
              )

              AppDestination.JOURNAL -> JournalScreen(
                state = state,
                onOpenReadingDay = { dayNumber ->
                  viewModel.selectDay(dayNumber)
                  currentTab = AppDestination.TODAY
                },
                onUpsertPrayer = viewModel::upsertPrayer,
                onTogglePrayerAnswered = viewModel::togglePrayerAnswered,
                onDeletePrayer = viewModel::deletePrayer,
              )
            }
          }
        }
      }
    }
  }
}
