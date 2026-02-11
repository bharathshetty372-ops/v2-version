package com.spendsense.v2.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.*

@Composable
fun ProfileHubScreen() {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "menu"
    ) {

        composable("menu") {
            ProfileMenu(navController)
        }

        composable("profile") {
            UserProfileScreen(navController)
        }

        composable("settings") {
            SettingsScreen(navController)
        }

        composable("about") {
            AboutScreen(navController)
        }
    }
}

@Composable
fun ProfileMenu(navController: NavHostController) {

    val bgBlue = Color(0xFF5F7077)
    val cardBlack = Color(0xFF1E1E1E)
    val whitePrimary = Color.White

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgBlue)
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {

        Text(
            text = "Profile",
            style = MaterialTheme.typography.headlineLarge,
            color = whitePrimary
        )

        ProfileCard(
            title = "My Profile",
            icon = Icons.Default.Person,
            cardColor = cardBlack,
            textColor = whitePrimary
        ) {
            navController.navigate("profile")
        }

        ProfileCard(
            title = "Settings",
            icon = Icons.Default.Settings,
            cardColor = cardBlack,
            textColor = whitePrimary
        ) {
            navController.navigate("settings")
        }

        ProfileCard(
            title = "About",
            icon = Icons.Default.Info,
            cardColor = cardBlack,
            textColor = whitePrimary
        ) {
            navController.navigate("about")
        }
    }
}

@Composable
fun ProfileCard(
    title: String,
    icon: ImageVector,
    cardColor: Color,
    textColor: Color,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = cardColor),
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(20.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = textColor
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = title,
                color = textColor,
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}
