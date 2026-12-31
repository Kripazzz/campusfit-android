package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.DateUtils
import com.example.model.ActivityEntry
import com.example.ui.components.ClearAllConfirmDialog
import com.example.ui.components.EditGoalDialog
import com.example.ui.components.LogActivityBottomSheet
import com.example.ui.screens.TodayScreen
import com.example.ui.screens.WeekScreen
import com.example.ui.theme.CampusFitThemeDefaults
import com.example.viewmodel.CampusFitViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class CampusFitTab {
  TODAY,
  WEEK,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampusFitApp(
  viewModel: CampusFitViewModel,
) {
  val ext = CampusFitThemeDefaults.extendedColors
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val scope = rememberCoroutineScope()
  val snackbarHostState = remember { SnackbarHostState() }

  val uiState by viewModel.uiState.collectAsStateWithLifecycle()

  var selectedTab by rememberSaveable { mutableStateOf(CampusFitTab.TODAY) }
  var showLogSheet by rememberSaveable { mutableStateOf(false) }
  var showGoalDialog by rememberSaveable { mutableStateOf(false) }
  var showClearDialog by rememberSaveable { mutableStateOf(false) }
  var showOptionsMenu by remember { mutableStateOf(false) }

  // Return to Today when pressing system Back from Week tab.
  BackHandler(enabled = selectedTab == CampusFitTab.WEEK) {
    selectedTab = CampusFitTab.TODAY
  }

  // Refresh date whenever app resumes.
  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) {
        viewModel.refreshDate()
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose {
      lifecycleOwner.lifecycle.removeObserver(observer)
    }
  }

  // Refresh date automatically at local midnight while the app stays open.
  LaunchedEffect(uiState.currentDateKey) {
    val waitMs = DateUtils.millisUntilNextMidnight(viewModel.nowMillis())
    delay(waitMs)
    viewModel.refreshDate()
  }

  fun handleDeleteActivity(entry: ActivityEntry) {
    val deleted = viewModel.deleteActivity(entry.id) ?: return
    val typeLabel = context.getString(deleted.type.labelRes)
    val message = context.getString(R.string.snackbar_entry_deleted, typeLabel, deleted.minutes)
    val undoLabel = context.getString(R.string.action_undo)
    scope.launch {
      snackbarHostState.currentSnackbarData?.dismiss()
      val result = snackbarHostState.showSnackbar(
        message = message,
        actionLabel = undoLabel,
        duration = SnackbarDuration.Short,
      )
      if (result == SnackbarResult.ActionPerformed) {
        viewModel.restoreActivity(deleted)
      }
    }
  }

  fun handleUndoWater() {
    val removed = viewModel.undoLastWaterToday()
    if (removed) {
      val message = context.getString(R.string.snackbar_water_undone)
      scope.launch {
        snackbarHostState.currentSnackbarData?.dismiss()
        snackbarHostState.showSnackbar(
          message = message,
          duration = SnackbarDuration.Short,
        )
      }
    }
  }

  BoxWithConstraints(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
  ) {
    val useRail = maxWidth >= 600.dp

    Row(modifier = Modifier.fillMaxSize()) {
      if (useRail) {
        NavigationRail(
          containerColor = MaterialTheme.colorScheme.surface,
          contentColor = MaterialTheme.colorScheme.primary,
          modifier = Modifier
            .fillMaxHeight()
            .navigationBarsPadding(),
        ) {
          Spacer(modifier = Modifier.weight(0.2f))
          NavigationRailItem(
            selected = selectedTab == CampusFitTab.TODAY,
            onClick = { selectedTab = CampusFitTab.TODAY },
            icon = {
              Icon(
                imageVector = if (selectedTab == CampusFitTab.TODAY) Icons.Rounded.Today else Icons.Outlined.Today,
                contentDescription = null,
              )
            },
            label = { Text(stringResource(R.string.nav_today)) },
            colors = NavigationRailItemDefaults.colors(
              selectedIconColor = MaterialTheme.colorScheme.primary,
              selectedTextColor = MaterialTheme.colorScheme.primary,
              indicatorColor = ext.limeSoft,
              unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
              unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
            modifier = Modifier.testTag("nav_today_rail"),
          )
          NavigationRailItem(
            selected = selectedTab == CampusFitTab.WEEK,
            onClick = { selectedTab = CampusFitTab.WEEK },
            icon = {
              Icon(
                imageVector = if (selectedTab == CampusFitTab.WEEK) Icons.Rounded.BarChart else Icons.Outlined.BarChart,
                contentDescription = null,
              )
            },
            label = { Text(stringResource(R.string.nav_week)) },
            colors = NavigationRailItemDefaults.colors(
              selectedIconColor = MaterialTheme.colorScheme.primary,
              selectedTextColor = MaterialTheme.colorScheme.primary,
              indicatorColor = ext.limeSoft,
              unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
              unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
            modifier = Modifier.testTag("nav_week_rail"),
          )
          Spacer(modifier = Modifier.weight(1f))
        }
      }

      Scaffold(
        modifier = Modifier.weight(1f),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
          TopAppBar(
            title = {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                  modifier = Modifier
                    .size(10.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(ext.limeAccent),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = stringResource(R.string.app_name),
                  style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                  color = MaterialTheme.colorScheme.primary,
                )
              }
            },
            actions = {
              Box {
                IconButton(
                  onClick = { showOptionsMenu = true },
                  modifier = Modifier.testTag("more_options_button"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.MoreVert,
                    contentDescription = stringResource(R.string.action_more_options),
                    tint = MaterialTheme.colorScheme.primary,
                  )
                }
                DropdownMenu(
                  expanded = showOptionsMenu,
                  onDismissRequest = { showOptionsMenu = false },
                  containerColor = MaterialTheme.colorScheme.surface,
                ) {
                  DropdownMenuItem(
                    text = { Text(stringResource(R.string.action_edit_goal)) },
                    leadingIcon = {
                      Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                      )
                    },
                    onClick = {
                      showOptionsMenu = false
                      showGoalDialog = true
                    },
                    modifier = Modifier.testTag("menu_edit_goal"),
                  )
                  DropdownMenuItem(
                    text = {
                      Text(
                        text = stringResource(R.string.action_clear_all),
                        color = MaterialTheme.colorScheme.error,
                      )
                    },
                    leadingIcon = {
                      Icon(
                        imageVector = Icons.Rounded.DeleteSweep,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                      )
                    },
                    onClick = {
                      showOptionsMenu = false
                      showClearDialog = true
                    },
                    modifier = Modifier.testTag("menu_clear_all"),
                  )
                }
              }
            },
            colors = TopAppBarDefaults.topAppBarColors(
              containerColor = MaterialTheme.colorScheme.background,
              titleContentColor = MaterialTheme.colorScheme.primary,
            ),
          )
        },
        bottomBar = {
          if (!useRail) {
            Surface(color = MaterialTheme.colorScheme.surface) {
              Column {
                HorizontalDivider(color = ext.cardBorder)
                NavigationBar(
                  containerColor = MaterialTheme.colorScheme.surface,
                  tonalElevation = 0.dp,
                ) {
                  NavigationBarItem(
                    selected = selectedTab == CampusFitTab.TODAY,
                    onClick = { selectedTab = CampusFitTab.TODAY },
                    icon = {
                      Icon(
                        imageVector = if (selectedTab == CampusFitTab.TODAY) Icons.Rounded.Today else Icons.Outlined.Today,
                        contentDescription = null,
                      )
                    },
                    label = { Text(stringResource(R.string.nav_today)) },
                    colors = NavigationBarItemDefaults.colors(
                      selectedIconColor = MaterialTheme.colorScheme.primary,
                      selectedTextColor = MaterialTheme.colorScheme.primary,
                      indicatorColor = ext.limeSoft,
                      unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                      unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                    modifier = Modifier.testTag("nav_today_tab"),
                  )
                  NavigationBarItem(
                    selected = selectedTab == CampusFitTab.WEEK,
                    onClick = { selectedTab = CampusFitTab.WEEK },
                    icon = {
                      Icon(
                        imageVector = if (selectedTab == CampusFitTab.WEEK) Icons.Rounded.BarChart else Icons.Outlined.BarChart,
                        contentDescription = null,
                      )
                    },
                    label = { Text(stringResource(R.string.nav_week)) },
                    colors = NavigationBarItemDefaults.colors(
                      selectedIconColor = MaterialTheme.colorScheme.primary,
                      selectedTextColor = MaterialTheme.colorScheme.primary,
                      indicatorColor = ext.limeSoft,
                      unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                      unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                    modifier = Modifier.testTag("nav_week_tab"),
                  )
                }
              }
            }
          }
        },
      ) { innerPadding ->
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
          contentAlignment = Alignment.TopCenter,
        ) {
          val contentModifier = Modifier
            .widthIn(max = 600.dp)
            .fillMaxSize()

          when (selectedTab) {
            CampusFitTab.TODAY -> TodayScreen(
              uiState = uiState,
              onLogActivityClick = { showLogSheet = true },
              onEditGoalClick = { showGoalDialog = true },
              onAddWater250Ml = { viewModel.addWater250Ml() },
              onUndoWater = ::handleUndoWater,
              onDeleteActivity = ::handleDeleteActivity,
              modifier = contentModifier,
            )

            CampusFitTab.WEEK -> WeekScreen(
              uiState = uiState,
              onSelectDay = { viewModel.selectWeekDay(it) },
              onDeleteActivity = ::handleDeleteActivity,
              onGoToToday = { selectedTab = CampusFitTab.TODAY },
              modifier = contentModifier,
            )
          }
        }
      }
    }
  }

  if (showLogSheet) {
    LogActivityBottomSheet(
      onDismiss = { showLogSheet = false },
      onSave = { type, minutes ->
        if (viewModel.logActivity(type, minutes)) {
          showLogSheet = false
        }
      },
    )
  }

  if (showGoalDialog) {
    EditGoalDialog(
      currentGoalMinutes = uiState.dailyGoalMinutes,
      onDismiss = { showGoalDialog = false },
      onSaveGoal = { minutes ->
        if (viewModel.updateDailyGoal(minutes)) {
          showGoalDialog = false
        }
      },
    )
  }

  if (showClearDialog) {
    ClearAllConfirmDialog(
      onDismiss = { showClearDialog = false },
      onConfirmClear = {
        showClearDialog = false
        viewModel.clearAllData()
        val message = context.getString(R.string.snackbar_data_cleared)
        scope.launch {
          snackbarHostState.currentSnackbarData?.dismiss()
          snackbarHostState.showSnackbar(
            message = message,
            duration = SnackbarDuration.Short,
          )
        }
      },
    )
  }
}
