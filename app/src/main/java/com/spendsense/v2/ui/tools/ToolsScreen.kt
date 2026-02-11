package com.spendsense.v2.ui.tools

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.*
import com.spendsense.v2.ui.calculator.CalculatorScreen
import com.spendsense.v2.ui.converter.CurrencyConverterScreen
import com.spendsense.v2.ui.converter.CurrencyViewModel
import com.spendsense.v2.ui.goals.GoalsScreen
import androidx.navigation.NavHostController
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Brush

@Composable
fun ToolsScreen() {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "menu"
    ) {

        composable("menu") {
            ToolsMenu(navController)
        }

        composable("goals") {
            GoalsScreen(navController = navController)
        }

        composable("calculator") {
            CalculatorScreen()
        }

        composable("converter") {
            val viewModel = CurrencyViewModel()
            CurrencyConverterScreen(
                navController = navController,
                viewModel = viewModel
            )
        }
    }
}

@Composable
fun ToolsMenu(navController: NavHostController) {

    val gradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF0F172A),
            Color(0xFF111827),
            Color(0xFF0B1220)
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(gradient)
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.spacedBy(28.dp)
        ) {

            Text(
                text = "Tools",
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White
            )

            Text(
                text = "Financial Utilities",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF9CA3AF)
            )

            Spacer(modifier = Modifier.height(8.dp))

            PremiumToolCard(
                title = "Goals",
                description = "Track and achieve savings targets",
                accent = Color(0xFF4CAF50),
                onClick = { navController.navigate("goals") }
            )

            PremiumToolCard(
                title = "Calculator",
                description = "Quick financial calculations",
                accent = Color(0xFFFF9800),
                onClick = { navController.navigate("calculator") }
            )

            PremiumToolCard(
                title = "Currency Converter",
                description = "Convert between currencies",
                accent = Color(0xFF2196F3),
                onClick = { navController.navigate("converter") }
            )
        }
    }
}


@Composable
fun PremiumToolCard(
    title: String,
    description: String,
    accent: Color,
    onClick: () -> Unit
) {

    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF1C1C1E)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxWidth()
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {

            // Accent bar
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height(50.dp)
                    .background(accent, RoundedCornerShape(4.dp))
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column {

                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF9CA3AF)
                )
            }
        }
    }
}


@Composable
fun ToolCard(
    title: String,
    background: androidx.compose.ui.graphics.Color,
    textColor: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = background),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = title,
            color = textColor,
            modifier = Modifier.padding(20.dp),
            style = MaterialTheme.typography.titleMedium
        )
    }
}
