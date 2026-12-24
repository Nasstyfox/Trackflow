package com.example.trackflow

import com.example.trackflow.ui.PeriodViewModelFactory
import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.trackflow.data.PeriodEntry
import com.example.trackflow.ui.*
import com.example.trackflow.ui.theme.TrackFlowTheme
import java.time.LocalDate

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TrackFlowTheme {
                MainApp()
            }
        }
    }
}

@Composable
fun MainApp() {
    val context = LocalContext.current
    val viewModel: PeriodViewModel = viewModel(
        factory = PeriodViewModelFactory(context.applicationContext as Application)
    )

    val isLoggedIn by viewModel.isLoggedIn.collectAsState()

    if (!isLoggedIn) {
        LoginScreen(
            onSignInSuccess = { idToken ->
                viewModel.signInWithGoogle(idToken)
            }
        )
    } else {
        MainNavigation(viewModel)
    }
}

@Composable
fun MainNavigation(viewModel: PeriodViewModel) {
    val navController = rememberNavController()
    var showAddDialog by remember { mutableStateOf(false) }
    var editingPeriod by remember { mutableStateOf<PeriodEntry?>(null) }

    val allSymptoms by viewModel.allSymptoms.collectAsState()
    val allMoods by viewModel.allMoods.collectAsState()
    val allNotes by viewModel.allNotes.collectAsState()
    val symptomDates = allSymptoms.map { it.date }.toSet()
    val moodDates = allMoods.map { it.date }.toSet()
    val noteDates = allNotes.map { it.date }.toSet()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                listOf(
                    "home" to Pair(Icons.Default.Home, "Home"),
                    "calendar" to Pair(Icons.Default.DateRange, "Calendar"),
                    "history" to Pair(Icons.AutoMirrored.Filled.List, "History"),
                    "statistics" to Pair(Icons.Default.Info, "Statistics")
                ).forEach { (route, pair) ->
                    NavigationBarItem(
                        icon = { Icon(pair.first, contentDescription = null) },
                        label = { Text(pair.second) },
                        selected = currentRoute == route,
                        onClick = {
                            navController.navigate(route) {
                                popUpTo(navController.graph.startDestinationId)
                                launchSingleTop = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            // Stops the screens' own top bars adding the system bar space a second time
            modifier = Modifier.padding(innerPadding).consumeWindowInsets(innerPadding),
            // A short fade, so two screens don't visibly overlap
            enterTransition = { fadeIn(tween(150)) },
            exitTransition = { fadeOut(tween(150)) }
        ) {
            composable("home") {
                HomeScreen(viewModel, onAddPeriod = { showAddDialog = true })
            }
            composable("calendar") {
                CalendarScreen(
                    viewModel = viewModel,
                    symptomDates = symptomDates,
                    moodDates = moodDates,
                    noteDates = noteDates,
                    onDayClick = { date ->
                        navController.navigate("daily_log/${date.toString()}")
                    }
                )
            }
            composable("history") {
                HistoryScreen(viewModel, onEditPeriod = { editingPeriod = it })
            }
            composable("statistics") {
                StatisticsScreen(viewModel)
            }
            composable(
                route = "daily_log/{date}",
                arguments = listOf(navArgument("date") { type = NavType.StringType })
            ) { backStackEntry ->
                val dateStr = backStackEntry.arguments?.getString("date") ?: LocalDate.now().toString()
                val date = LocalDate.parse(dateStr)
                DailyLogScreen(
                    viewModel = viewModel,
                    date = date,
                    onBack = { navController.popBackStack() }
                )
            }
        }

        if (showAddDialog) {
            AddEditPeriodDialog(
                onDismiss = { showAddDialog = false },
                onConfirm = { start, end, symptoms, note ->
                    viewModel.addPeriod(start, end, symptoms, note)
                    showAddDialog = false
                }
            )
        }

        if (editingPeriod != null) {
            AddEditPeriodDialog(
                period = editingPeriod,
                onDismiss = { editingPeriod = null },
                onConfirm = { start, end, _, _ ->
                    viewModel.updatePeriod(editingPeriod!!.id, start, end)
                    editingPeriod = null
                }
            )
        }
    }
}