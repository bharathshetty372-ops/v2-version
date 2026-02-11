package com.spendsense.v2.ui.calculator



import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// -----------------------------
// THEME COLORS
// -----------------------------
@Composable
private fun calculatorColors(): CalculatorColors {
    val isDark = isSystemInDarkTheme()

    return if (isDark) {
        CalculatorColors(
            background = Color(0xFF0F0F10),
            mainText = Color.White,
            secondaryText = Color(0xFF9CA3AF),

            buttonNormal = Color(0xFF1C1C1E),  // darker buttons
            buttonAlt = Color(0xFF2A2A2C),    // alternate dark buttons

            opColor = Color(0xFFFF9800),
            equalColor = Color(0xFF4CAF50),
            clearColor = Color(0xFFD32F2F),
            digitText = Color(0xFFE5E5E5)
        )
    }
    else {
        CalculatorColors(
            background = Color.White,
            mainText = Color(0xFF111111),
            secondaryText = Color(0xFF4B5563),
            buttonNormal = Color(0xFFF2F2F2),
            buttonAlt = Color(0xFFE5E5E5),
            opColor = Color(0xFFFF9800),
            equalColor = Color(0xFF4CAF50),
            clearColor = Color(0xFFD32F2F),
            digitText = Color(0xFF333333) // fixed contrast
        )
    }
}

data class CalculatorColors(
    val background: Color,
    val mainText: Color,
    val secondaryText: Color,
    val buttonNormal: Color,
    val buttonAlt: Color,
    val opColor: Color,
    val equalColor: Color,
    val clearColor: Color,
    val digitText: Color
)

// -----------------------------
// STATE + ACTIONS
// -----------------------------
data class CalculatorState(
    val mainDisplay: String = "0",
    val secondaryDisplay: String = "",
    val firstOperand: Double? = null,
    val operation: String? = null,
    val clearOnNextDigit: Boolean = true
)

sealed class CalculatorAction {
    data class Digit(val digit: String) : CalculatorAction()
    object Decimal : CalculatorAction()
    data class Operation(val op: String) : CalculatorAction()
    object Equals : CalculatorAction()
    object Clear : CalculatorAction()
    object Backspace : CalculatorAction()
    object Percent : CalculatorAction()
}

// -----------------------------
// REDUCER (LOGIC)
// -----------------------------
private fun reduce(state: CalculatorState, action: CalculatorAction): CalculatorState {
    return when (action) {

        is CalculatorAction.Digit -> {
            val current = state.mainDisplay

            val newDisplay = when {
                state.clearOnNextDigit -> action.digit       // CLEAR after = or operator
                current == "0" -> action.digit               // REPLACE default 0
                else -> current + action.digit               // NORMAL append
            }

            state.copy(
                mainDisplay = newDisplay.take(12),
                clearOnNextDigit = false
            )
        }


        CalculatorAction.Decimal -> {
            if (state.mainDisplay.contains(".")) state
            else state.copy(mainDisplay = state.mainDisplay + ".", clearOnNextDigit = false)
        }

        is CalculatorAction.Operation -> {
            val a = state.mainDisplay.toDoubleOrNull() ?: 0.0
            state.copy(
                firstOperand = a,
                operation = action.op,
                secondaryDisplay = "$a ${action.op}",
                clearOnNextDigit = true
            )
        }

        CalculatorAction.Equals -> {
            val a = state.firstOperand ?: return state
            val b = state.mainDisplay.toDoubleOrNull() ?: 0.0
            val op = state.operation ?: return state

            val result = when (op) {
                "+" -> a + b
                "-" -> a - b
                "×", "x" -> a * b
                "÷", "/" -> if (b != 0.0) a / b else Double.NaN
                else -> Double.NaN
            }

            state.copy(
                mainDisplay = if (result.isNaN()) "Err" else result.toString(),
                secondaryDisplay = "$a $op $b",
                clearOnNextDigit = true
            )
        }

        CalculatorAction.Clear -> CalculatorState()

        // BACKSPACE
        CalculatorAction.Backspace -> {
            val cur = state.mainDisplay
            val newText = if (cur.length <= 1) "0" else cur.dropLast(1)
            state.copy(mainDisplay = newText, clearOnNextDigit = false)
        }

        // PERCENT
        CalculatorAction.Percent -> {
            val value = state.mainDisplay.toDoubleOrNull() ?: 0.0
            val percent = value / 100.0
            state.copy(mainDisplay = percent.toString(), clearOnNextDigit = true)
        }
    }
}

// -----------------------------
// MAIN UI
// -----------------------------
@Composable
fun CalculatorScreen() {
    val colors = calculatorColors()
    var state by remember { mutableStateOf(CalculatorState()) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = colors.background
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 0.dp)
        ) {

            // DISPLAY
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1.2f),
                contentAlignment = Alignment.BottomEnd
            ) {
                Column(horizontalAlignment = Alignment.End) {

                    Text(
                        text = state.secondaryDisplay,
                        fontSize = 18.sp,
                        color = colors.secondaryText,
                        textAlign = TextAlign.End
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        text = state.mainDisplay,
                        fontSize = 56.sp,
                        fontWeight = FontWeight.Light,
                        color = colors.mainText,
                        textAlign = TextAlign.End
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // BUTTON GRID
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1.6f),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {

                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    SmallButton("AC", colors.clearColor, colors.digitText, Modifier.weight(1f)) {
                        state = reduce(state, CalculatorAction.Clear)
                    }
                    SmallButton("⌫", colors.buttonAlt, colors.digitText, Modifier.weight(1f)) {
                        state = reduce(state, CalculatorAction.Backspace)
                    }
                    SmallButton("%", colors.buttonAlt, colors.digitText, Modifier.weight(1f)) {
                        state = reduce(state, CalculatorAction.Percent)
                    }
                    OpButton("÷", colors.opColor, Modifier.weight(1f)) {
                        state = reduce(state, CalculatorAction.Operation("÷"))
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    NumButton("7", colors.buttonNormal, colors.digitText, Modifier.weight(1f)) {
                        state = reduce(state, CalculatorAction.Digit("7"))
                    }
                    NumButton("8", colors.buttonNormal, colors.digitText, Modifier.weight(1f)) {
                        state = reduce(state, CalculatorAction.Digit("8"))
                    }
                    NumButton("9", colors.buttonNormal, colors.digitText, Modifier.weight(1f)) {
                        state = reduce(state, CalculatorAction.Digit("9"))
                    }
                    OpButton("×", colors.opColor, Modifier.weight(1f)) {
                        state = reduce(state, CalculatorAction.Operation("×"))
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    NumButton("4", colors.buttonNormal, colors.digitText, Modifier.weight(1f)) {
                        state = reduce(state, CalculatorAction.Digit("4"))
                    }
                    NumButton("5", colors.buttonNormal, colors.digitText, Modifier.weight(1f)) {
                        state = reduce(state, CalculatorAction.Digit("5"))
                    }
                    NumButton("6", colors.buttonNormal, colors.digitText, Modifier.weight(1f)) {
                        state = reduce(state, CalculatorAction.Digit("6"))
                    }
                    OpButton("-", colors.opColor, Modifier.weight(1f)) {
                        state = reduce(state, CalculatorAction.Operation("-"))
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    NumButton("1", colors.buttonNormal, colors.digitText, Modifier.weight(1f)) {
                        state = reduce(state, CalculatorAction.Digit("1"))
                    }
                    NumButton("2", colors.buttonNormal, colors.digitText, Modifier.weight(1f)) {
                        state = reduce(state, CalculatorAction.Digit("2"))
                    }
                    NumButton("3", colors.buttonNormal, colors.digitText, Modifier.weight(1f)) {
                        state = reduce(state, CalculatorAction.Digit("3"))
                    }
                    OpButton("+", colors.opColor, Modifier.weight(1f)) {
                        state = reduce(state, CalculatorAction.Operation("+"))
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    NumButton("0", colors.buttonNormal, colors.digitText, Modifier.weight(2f)) {
                        state = reduce(state, CalculatorAction.Digit("0"))
                    }
                    NumButton(".", colors.buttonNormal, colors.digitText, Modifier.weight(1f)) {
                        state = reduce(state, CalculatorAction.Decimal)
                    }
                    EqualButton("=", colors.equalColor, Modifier.weight(1f)) {
                        state = reduce(state, CalculatorAction.Equals)
                    }
                }
            }
        }
    }
}

// -----------------------------
// BUTTON COMPONENTS
// -----------------------------
@Composable
private fun NumButton(
    text: String,
    bg: Color,
    textColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(78.dp),
        shape = RoundedCornerShape(22.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = bg,
            contentColor = textColor   // this fixes dark mode text!
        )

    ) {
        Text(text, fontSize = 24.sp, color = textColor)
    }
}

@Composable
private fun SmallButton(
    text: String,
    bg: Color,
    textColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(56.dp),
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = bg,
            contentColor = textColor   // this fixes dark mode text!
        )

    ) {
        Text(text, fontSize = 16.sp, color = textColor)
    }
}

@Composable
private fun OpButton(
    text: String,
    bg: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(78.dp),
        shape = RoundedCornerShape(22.dp),
        colors = ButtonDefaults.buttonColors(containerColor = bg, contentColor = Color.White)
    ) {
        Text(text, fontSize = 26.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun EqualButton(
    text: String,
    bg: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(78.dp),
        shape = RoundedCornerShape(22.dp),
        colors = ButtonDefaults.buttonColors(containerColor = bg, contentColor = Color.White)
    ) {
        Text(text, fontSize = 26.sp, fontWeight = FontWeight.Bold)
    }
}
