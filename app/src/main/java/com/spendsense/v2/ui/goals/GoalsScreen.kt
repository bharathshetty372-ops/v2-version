package com.spendsense.v2.ui.goals

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.spendsense.v2.models.Goal
import com.spendsense.v2.models.GoalStatus
import com.spendsense.v2.storage.AppStorage
import java.time.LocalDate
import java.util.UUID
import kotlin.math.min

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalsScreen(navController: NavHostController) {

    val bgBlue = Color(0xFF0F172A)
    val cardBlack = Color(0xFF1C1C1E)
    val whitePrimary = Color.White
    val whiteHint = Color(0xFF9CA3AF)

    Surface(modifier = Modifier.fillMaxSize(), color = bgBlue) {

        val context = LocalContext.current
        val storage = remember { AppStorage(context) }

        var goals by remember { mutableStateOf(storage.getGoals()) }
        var selectedTab by remember { mutableStateOf(0) }

        Scaffold(
            containerColor = bgBlue,
            topBar = {
                TopAppBar(
                    title = { Text("Goals", color = whitePrimary) },
                    navigationIcon = {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = whitePrimary)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = bgBlue
                    )
                )
            }
        ) { padding ->

            Column(
                Modifier
                    .padding(padding)
                    .fillMaxSize()
            ) {

                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = bgBlue,
                    contentColor = whitePrimary
                ) {
                    listOf("New", "Ongoing", "Completed", "Terminated")
                        .forEachIndexed { index, title ->
                            Tab(
                                selected = selectedTab == index,
                                onClick = { selectedTab = index },
                                text = { Text(title, color = whitePrimary) }
                            )
                        }
                }

                when (selectedTab) {

                    0 -> NewGoalTab { goal ->
                        val updated = goals.toMutableList()
                        updated.add(goal)
                        goals = updated

                        storage.upsertGoal(goal)   // 🔥 THIS LINE FIXES FIRESTORE

                        Toast.makeText(context, "Goal Created", Toast.LENGTH_SHORT).show()
                        selectedTab = 1

                    }

                    1 -> GoalsList(goals.filter { it.status == GoalStatus.ONGOING }) { updated ->
                        goals = goals.map { if (it.id == updated.id) updated else it }
                        storage.upsertGoal(updated)   // 🔥 FIX
                    }


                    2 -> GoalsList(goals.filter { it.status == GoalStatus.COMPLETED }) { updated ->
                        goals = goals.map { if (it.id == updated.id) updated else it }
                        storage.upsertGoal(updated)   // 🔥 FIX
                    }


                    3 -> GoalsList(goals.filter { it.status == GoalStatus.TERMINATED }) { }
                }
            }
        }
    }
}

@Composable
fun NewGoalTab(onCreated: (Goal) -> Unit) {

    val whitePrimary = Color.White

    var name by remember { mutableStateOf("") }
    var targetText by remember { mutableStateOf("") }

    Column(
        Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Goal Name") },
            colors = DarkTextFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = targetText,
            onValueChange = { targetText = it },
            label = { Text("Target Amount") },
            colors = DarkTextFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(20.dp))

        Button(
            onClick = {
                val target = targetText.toFloatOrNull() ?: return@Button
                if (name.isBlank()) return@Button

                val goal = Goal(
                    id = UUID.randomUUID().toString(),
                    name = name.trim(),
                    targetAmount = target,
                    savedAmount = 0f,
                    createdDate = LocalDate.now().toString(),
                    status = GoalStatus.ONGOING,
                    icon = "generic"
                )

                onCreated(goal)
                name = ""
                targetText = ""
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Create Goal")
        }
    }
}

@Composable
fun GoalsList(goals: List<Goal>, onUpdate: (Goal) -> Unit) {

    if (goals.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No Goals", color = Color.White)
        }
        return
    }

    LazyColumn(
        Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        items(goals) { goal ->
            GoalCard(goal, onUpdate)
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
fun GoalCard(goal: Goal, onUpdate: (Goal) -> Unit) {

    var showDialog by remember { mutableStateOf(false) }
    val progress = min(1f, goal.savedAmount / goal.targetAmount)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1C1E))
    ) {
        Column(Modifier.padding(16.dp)) {

            Text(goal.name, fontWeight = FontWeight.Bold, color = Color.White)
            Text("Target: ₹${goal.targetAmount}", color = Color.White)
            Text("Saved: ₹${goal.savedAmount}", color = Color.White)

            Spacer(Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(10.dp))

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                OutlinedButton(onClick = { showDialog = true }) {
                    Text("Add Saving")
                }

                OutlinedButton(onClick = {
                    onUpdate(goal.copy(status = GoalStatus.TERMINATED))
                }) {
                    Text("Terminate")
                }
            }
        }
    }

    if (showDialog) {
        AddSavingDialog(
            onDismiss = { showDialog = false },
            onAdd = { amount ->
                val updated = goal.copy(
                    savedAmount = goal.savedAmount + amount,
                    status = if (goal.savedAmount + amount >= goal.targetAmount)
                        GoalStatus.COMPLETED
                    else GoalStatus.ONGOING
                )
                onUpdate(updated)
                showDialog = false
            }
        )
    }
}

@Composable
fun AddSavingDialog(onDismiss: () -> Unit, onAdd: (Float) -> Unit) {

    var amountText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                val amount = amountText.toFloatOrNull()
                if (amount != null && amount > 0f) onAdd(amount)
            }) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        title = { Text("Add Saving") },
        text = {
            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = { Text("Amount") },
                colors = DarkTextFieldColors(),
                singleLine = true
            )
        }
    )
}

@Composable
fun DarkTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    focusedBorderColor = Color.White,
    unfocusedBorderColor = Color.Gray,
    cursorColor = Color.White,
    focusedLabelColor = Color.White,
    unfocusedLabelColor = Color.Gray
)
