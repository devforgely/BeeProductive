package com.devforgely.beeproductive.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.devforgely.beeproductive.core.navigation.BeeProductiveBottomBar
import com.devforgely.beeproductive.core.navigation.Routes
import com.devforgely.beeproductive.core.navigation.hiveTabBarBodyHeight
import com.devforgely.beeproductive.core.theme.BeeProductiveTheme
import com.devforgely.beeproductive.core.theme.HiveBackdrop
import com.devforgely.beeproductive.core.theme.HiveFloor
import com.devforgely.beeproductive.core.theme.SettingsBackground
import com.devforgely.beeproductive.core.theme.SupporterPurple
import com.devforgely.beeproductive.ui.bee.BeeView
import com.devforgely.beeproductive.ui.calendar.CalendarView
import com.devforgely.beeproductive.ui.celebrate.CelebrationView
import com.devforgely.beeproductive.ui.focus.FocusView
import com.devforgely.beeproductive.domain.model.HabitTimeSlot
import com.devforgely.beeproductive.domain.model.LifeArea
import com.devforgely.beeproductive.ui.common.areaVisual
import com.devforgely.beeproductive.ui.goal.GoalEditorView
import com.devforgely.beeproductive.ui.hive.HiveView
import com.devforgely.beeproductive.ui.home.HomeView
import com.devforgely.beeproductive.ui.onboarding.OnboardingView
import com.devforgely.beeproductive.ui.quest.QuestDetailView
import com.devforgely.beeproductive.ui.quest.QuestListView
import com.devforgely.beeproductive.ui.setting.SettingView
import com.devforgely.beeproductive.ui.shop.ShopView
import com.devforgely.beeproductive.ui.supporter.SupporterView

private val SupporterBackdrop = Brush.verticalGradient(
    listOf(Color(0xFF9585E8), SupporterPurple, Color(0xFF5E52C4)),
)

@Composable
fun BeeProductiveApp(viewModel: BeeProductiveAppViewModel = hiltViewModel()) {
    val start by viewModel.startRoute.collectAsState()
    BeeProductiveTheme {
        var initial by remember { mutableStateOf<String?>(null) }
        if (initial == null && start != null) {
            initial = start
        }
        val route = initial
        if (route == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            HiveNavHost(route)
        }
    }
}

@Composable
private fun HiveNavHost(startRoute: String) {
    val nav = rememberNavController()
    val hiveViewModel: HiveViewModel = hiltViewModel()
    val snapshot by hiveViewModel.snapshot.collectAsState()
    val entry by nav.currentBackStackEntryAsState()
    val current = entry?.destination?.route
    val showBar = current in Routes.tabs && current != Routes.SHOP
    val openSupporter = remember(nav) {
        {
            nav.navigate(Routes.SUPPORTER) {
                launchSingleTop = true
            }
        }
    }
    HiveBackdrop {
        Scaffold(
            containerColor = Color.Transparent,
            contentColor = when (current) {
                Routes.SUPPORTER -> Color.White
                else -> MaterialTheme.colorScheme.onBackground
            },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                NavHost(
                    navController = nav,
                    startDestination = startRoute,
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Horizontal)),
                ) {
                    composable(Routes.ONBOARDING) {
                        InsetPage(background = SolidColor(Color.White)) {
                            OnboardingView(onFinished = {
                                nav.navigate(Routes.HOME) {
                                    popUpTo(Routes.ONBOARDING) { inclusive = true }
                                }
                            })
                        }
                    }
                    composable(Routes.HOME) {
                        InsetPage(statusBar = false, tabBar = true) {
                            HomeView(
                                onSettings = { nav.navigate(Routes.SETTINGS) },
                                onFocus = { nav.navigate(Routes.FOCUS) },
                                onCalendar = { nav.navigate(Routes.CALENDAR) },
                                onCelebrate = { honey, cells ->
                                    nav.navigate(Routes.celebration(honey, cells))
                                },
                                onEditGoal = { id ->
                                    nav.navigate(Routes.goal(id, HabitTimeSlot.ANYTIME.name))
                                },
                                onCreateGoal = { slot ->
                                    nav.navigate(Routes.goal(0, slot.name))
                                },
                            )
                        }
                    }
                    composable(Routes.QUESTS) {
                        InsetPage(tabBar = true) {
                            QuestListView(onArea = { area -> nav.navigate(Routes.quest(area.name)) })
                        }
                    }
                    composable(
                        route = Routes.QUEST,
                        arguments = listOf(navArgument("area") { type = NavType.StringType }),
                    ) { backStack ->
                        val areaName = backStack.arguments?.getString("area").orEmpty()
                        val areaColor = runCatching { LifeArea.valueOf(areaName) }.getOrNull()
                            ?.let { areaVisual(it).color }
                        InsetPage(
                            navigationBar = false,
                            background = areaColor?.let { SolidColor(it) },
                        ) {
                            QuestDetailView(
                                areaName = areaName,
                                onBack = { nav.popBackStack() },
                            )
                        }
                    }
                    composable(Routes.HIVE) {
                        InsetPage(tabBar = true) { HiveView() }
                    }
                    composable(Routes.SHOP) {
                        ShopView(
                            onClose = {
                                nav.navigate(Routes.HOME) {
                                    popUpTo(nav.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            onSupport = openSupporter,
                        )
                    }
                    composable(Routes.BEE) {
                        InsetPage(tabBar = true) {
                            BeeView(onCalendar = { nav.navigate(Routes.CALENDAR) })
                        }
                    }
                    composable(Routes.CALENDAR) {
                        InsetPage(statusBar = false, navigationBar = false) {
                            CalendarView(onBack = { nav.popBackStack() })
                        }
                    }
                    composable(Routes.FOCUS) { FocusView(onBack = { nav.popBackStack() }) }
                    composable(
                        route = Routes.CELEBRATION,
                        arguments = listOf(
                            navArgument("honey") { type = NavType.IntType },
                            navArgument("cells") { type = NavType.IntType },
                        ),
                    ) { backStack ->
                        CelebrationView(
                            honey = backStack.arguments?.getInt("honey") ?: 0,
                            cells = backStack.arguments?.getInt("cells") ?: 0,
                            onDone = { nav.popBackStack() },
                            viewModel = hiveViewModel,
                        )
                    }
                    composable(Routes.SETTINGS) {
                        InsetPage(background = SolidColor(SettingsBackground)) {
                            SettingView(
                                onBack = { nav.popBackStack() },
                                onSupport = openSupporter,
                            )
                        }
                    }
                    composable(
                        route = Routes.GOAL,
                        arguments = listOf(
                            navArgument("habitId") { type = NavType.LongType },
                            navArgument("slot") { type = NavType.StringType },
                        ),
                    ) { backStack ->
                        val habitId = backStack.arguments?.getLong("habitId") ?: 0L
                        val slot = runCatching {
                            HabitTimeSlot.valueOf(backStack.arguments?.getString("slot").orEmpty())
                        }.getOrDefault(HabitTimeSlot.ANYTIME)
                        InsetPage(navigationBar = false, background = SolidColor(HiveFloor)) {
                            GoalEditorView(
                                habitId = habitId,
                                initialSlot = slot,
                                onClose = { nav.popBackStack() },
                            )
                        }
                    }
                    composable(Routes.SUPPORTER) {
                        InsetPage(background = SupporterBackdrop) {
                            SupporterView(onClose = { nav.popBackStack() })
                        }
                    }
                }
                if (showBar) {
                    BeeProductiveBottomBar(
                        currentRoute = current,
                        beeName = snapshot.bee?.name ?: "Bee",
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth(),
                    ) { route ->
                        nav.navigate(route) {
                            popUpTo(nav.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InsetPage(
    statusBar: Boolean = true,
    tabBar: Boolean = false,
    navigationBar: Boolean = true,
    background: Brush? = null,
    content: @Composable () -> Unit,
) {
    val tabBody = hiveTabBarBodyHeight()
    val clearNavigationBar = navigationBar || tabBar
    Box(
        Modifier
            .fillMaxSize()
            .then(if (background != null) Modifier.background(background) else Modifier)
            .then(
                if (statusBar) {
                    Modifier.windowInsetsPadding(WindowInsets.statusBars.only(WindowInsetsSides.Top))
                } else {
                    Modifier
                },
            )
            .then(if (tabBar) Modifier.padding(bottom = tabBody) else Modifier)
            .then(
                if (clearNavigationBar) {
                    Modifier.windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom))
                } else {
                    Modifier
                },
            ),
    ) {
        content()
    }
}
