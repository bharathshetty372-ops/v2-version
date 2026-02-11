package com.spendsense.v2.ui.converter

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@Composable
fun CurrencyConverterScreen(
    navController: NavController,
    viewModel: CurrencyViewModel
) {

    val bgBlue = Color(0xFF0F172A)
    val whitePrimary = Color.White

    var amount by remember { mutableStateOf("") }
    var fromCurrency by remember { mutableStateOf("INR") }
    var toCurrency by remember { mutableStateOf("USD") }

    val currencyList = listOf("INR", "USD", "EUR")

    val state = viewModel.state.collectAsState().value

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = bgBlue
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {

            Text(
                "Currency Converter",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = whitePrimary
            )

            Spacer(Modifier.height(20.dp))

            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it },
                label = { Text("Enter Amount") },
                colors = DarkTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(20.dp))

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                DropdownSelector("From", fromCurrency, currencyList) {
                    fromCurrency = it
                }

                DropdownSelector("To", toCurrency, currencyList) {
                    toCurrency = it
                }
            }

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = {
                    val value = amount.toDoubleOrNull() ?: 0.0
                    viewModel.convert(value, fromCurrency, toCurrency)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Convert")
            }

            Spacer(Modifier.height(24.dp))

            when {
                state.isLoading -> Text("Converting...", color = whitePrimary)

                state.error != null ->
                    Text("Error: ${state.error}", color = Color.Red)

                state.result != null ->
                    Text(
                        "Converted Value: ${"%.2f".format(state.result)}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = whitePrimary
                    )
            }
        }
    }
}

@Composable
fun DropdownSelector(
    label: String,
    selected: String,
    options: List<String>,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column {
        Text(label, color = Color.White)

        Box {
            OutlinedButton(onClick = { expanded = true }) {
                Text(selected)
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                options.forEach { item ->
                    DropdownMenuItem(
                        text = { Text(item) },
                        onClick = {
                            onSelect(item)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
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