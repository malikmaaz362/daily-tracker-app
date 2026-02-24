package com.dailytracker

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

data class BottomDestination(
    val route: String,
    val label: String,
    val icon: ImageVector,
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { DailyTrackerApp() }
    }
}

private val destinations = listOf(
    BottomDestination("home", "Home", Icons.Default.Home),
    BottomDestination("workouts", "Workouts", Icons.Default.DirectionsRun),
    BottomDestination("salat", "Salat", Icons.Default.CalendarMonth),
    BottomDestination("tasks", "Tasks", Icons.Default.Checklist),
    BottomDestination("photos", "Photos", Icons.Default.PhotoLibrary),
    BottomDestination("profile", "Profile", Icons.Default.Person),
)

private data class TrackerState(
    val workoutDone: Boolean,
    val salatDone: Boolean,
    val tasksDoneCount: Int,
)

@Composable
private fun DailyTrackerApp() {
    val context = LocalContext.current
    val navController = rememberNavController()
    var workoutDone by remember { mutableStateOf(false) }
    var salatDone by remember { mutableStateOf(false) }
    val tasks = remember { mutableStateListOf<Pair<String, Boolean>>() }

    LaunchedEffect(Unit) {
        val prefs = context.getSharedPreferences("daily_tracker", Context.MODE_PRIVATE)
        workoutDone = prefs.getBoolean("workout_done", false)
        salatDone = prefs.getBoolean("salat_done", false)
        val rawTasks = prefs.getString("tasks", "") ?: ""
        if (rawTasks.isNotBlank()) {
            tasks.clear()
            rawTasks.split("\n")
                .filter { it.contains("|") }
                .forEach {
                    val (title, done) = it.split("|", limit = 2)
                    tasks.add(title to done.toBoolean())
                }
        }
    }

    fun persist() {
        val prefs = context.getSharedPreferences("daily_tracker", Context.MODE_PRIVATE)
        prefs.edit()
            .putBoolean("workout_done", workoutDone)
            .putBoolean("salat_done", salatDone)
            .putString("tasks", tasks.joinToString("\n") { "${it.first}|${it.second}" })
            .apply()
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry = navController.currentBackStackEntryAsState().value
                val currentRoute = navBackStackEntry?.destination?.route
                destinations.forEach { destination ->
                    NavigationBarItem(
                        selected = currentRoute == destination.route,
                        onClick = {
                            navController.navigate(destination.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(destination.icon, contentDescription = destination.label) },
                        label = { Text(destination.label) },
                    )
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(innerPadding),
        ) {
            composable("home") {
                HomeScreen(
                    state = TrackerState(
                        workoutDone = workoutDone,
                        salatDone = salatDone,
                        tasksDoneCount = tasks.count { it.second },
                    ),
                    totalTasks = tasks.size,
                )
            }
            composable("workouts") {
                ToggleTrackerScreen("Workout completed", workoutDone) {
                    workoutDone = it
                    persist()
                }
            }
            composable("salat") {
                ToggleTrackerScreen("All prayers completed", salatDone) {
                    salatDone = it
                    persist()
                }
            }
            composable("tasks") {
                TasksScreen(tasks = tasks, onChange = ::persist)
            }
            composable("photos") { PlaceholderScreen("Photos", "Use this tab to attach progress photos.") }
            composable("profile") { PlaceholderScreen("Profile", "Track your streaks and goals here.") }
        }
    }
}

@Composable
private fun HomeScreen(state: TrackerState, totalTasks: Int) {
    val score = listOf(
        state.workoutDone,
        state.salatDone,
        totalTasks > 0 && state.tasksDoneCount == totalTasks,
    ).count { it }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Today", style = MaterialTheme.typography.headlineMedium)
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Daily score: $score / 3", fontWeight = FontWeight.Bold)
                Text(if (score == 3) "Amazing consistency!" else "Keep going—finish your daily pillars.")
            }
        }
        SummaryRow("Workout", if (state.workoutDone) "Done ✅" else "Pending ⏳")
        SummaryRow("Salat", if (state.salatDone) "Done ✅" else "Pending ⏳")
        SummaryRow("Tasks", "${state.tasksDoneCount}/$totalTasks done")
    }
}

@Composable
private fun SummaryRow(title: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(title)
        Text(value, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun ToggleTrackerScreen(title: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(title, style = MaterialTheme.typography.headlineSmall)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Switch(checked = checked, onCheckedChange = onCheckedChange)
            Text(if (checked) "Marked complete" else "Not completed yet")
        }
    }
}

@Composable
private fun TasksScreen(tasks: MutableList<Pair<String, Boolean>>, onChange: () -> Unit) {
    var newTask by remember { mutableStateOf("") }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Tasks", style = MaterialTheme.typography.headlineSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = newTask,
                onValueChange = { newTask = it },
                modifier = Modifier.weight(1f),
                label = { Text("Add task") },
            )
            Button(onClick = {
                val value = newTask.trim()
                if (value.isNotEmpty()) {
                    tasks.add(value to false)
                    newTask = ""
                    onChange()
                }
            }) { Text("Add") }
        }
        HorizontalDivider()
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(tasks.indices.toList()) { index ->
                val (title, done) = tasks[index]
                Card {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(title, modifier = Modifier.weight(1f))
                        Switch(checked = done, onCheckedChange = {
                            tasks[index] = title to it
                            onChange()
                        })
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaceholderScreen(title: String, subtitle: String) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = title, style = MaterialTheme.typography.headlineMedium)
        Text(text = subtitle, style = MaterialTheme.typography.bodyLarge)
    }
}
