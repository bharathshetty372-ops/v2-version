package com.spendsense.v2.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController

@Composable
fun AboutScreen(navController: NavHostController) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF5F7077))
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text("About SpendSense", style = MaterialTheme.typography.headlineMedium, color = Color.White)

        Text(
            "SpendSense V2\n\nSmart expense tracking with SMS parsing, analytics, AI assistance and banking tools.",
            color = Color.White
        )

        Text("Version 1.0.0", color = Color.White)
    }
}
