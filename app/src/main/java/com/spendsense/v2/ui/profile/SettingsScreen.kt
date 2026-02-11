package com.spendsense.v2.ui.profile

import android.app.Activity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.spendsense.v2.data.local.db.AppDatabase
import kotlinx.coroutines.*

@Composable
fun SettingsScreen(navController: NavHostController) {

    val context = LocalContext.current
    val activity = context as? Activity

    val bgBlue = Color(0xFF5F7077)
    val cardBlack = Color(0xFF1E1E1E)
    val whitePrimary = Color.White

    var selectedTheme by remember { mutableStateOf("System") }
    var notificationsEnabled by remember { mutableStateOf(true) }
    var currency by remember { mutableStateOf("INR") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgBlue)
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {

        Text("Settings",
            style = MaterialTheme.typography.headlineLarge,
            color = whitePrimary
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = cardBlack),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(20.dp)) {

                Text("Theme", color = whitePrimary)

                listOf("System", "Light", "Dark").forEach { theme ->

                    Row(verticalAlignment = Alignment.CenterVertically) {

                        RadioButton(
                            selected = selectedTheme == theme,
                            onClick = {
                                selectedTheme = theme

                                when (theme) {
                                    "Light" -> AppCompatDelegate.setDefaultNightMode(
                                        AppCompatDelegate.MODE_NIGHT_NO
                                    )
                                    "Dark" -> AppCompatDelegate.setDefaultNightMode(
                                        AppCompatDelegate.MODE_NIGHT_YES
                                    )
                                    else -> AppCompatDelegate.setDefaultNightMode(
                                        AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
                                    )
                                }

                                activity?.recreate()
                            }
                        )

                        Spacer(Modifier.width(8.dp))
                        Text(theme, color = whitePrimary)
                    }
                }

                Spacer(Modifier.height(16.dp))

                Divider(color = Color.Gray)

                Spacer(Modifier.height(16.dp))

                Text("Notifications", color = whitePrimary)

                Switch(
                    checked = notificationsEnabled,
                    onCheckedChange = { notificationsEnabled = it }
                )

                Spacer(Modifier.height(16.dp))

                Text("Default Currency", color = whitePrimary)

                DropdownMenuCurrency(currency) {
                    currency = it
                }

                Spacer(Modifier.height(16.dp))

                Divider(color = Color.Gray)

                Spacer(Modifier.height(16.dp))

                Text("App Version 1.0.0", color = whitePrimary)

                Spacer(Modifier.height(8.dp))

                Button(
                    onClick = {
                        CoroutineScope(Dispatchers.IO).launch {
                            AppDatabase.getInstance(context).clearAllTables()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1F1F27)
                    ),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Reset Local Data", color = whitePrimary)
                }
            }
        }
    }
}

@Composable
fun DropdownMenuCurrency(
    selected: String,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        Button(
            onClick = { expanded = true },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF1F1F27)
            )
        ) {
            Text(selected, color = Color.White)
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            listOf("INR", "USD", "EUR").forEach {
                DropdownMenuItem(
                    text = { Text(it) },
                    onClick = {
                        onSelect(it)
                        expanded = false
                    }
                )
            }
        }
    }
}
