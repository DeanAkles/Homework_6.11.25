package com.example.homework_61125

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CalculatorAppTheme {
                CalculatorScreen()
            }
        }
    }
}

// ViewModel для сохранения состояния
class CalculatorViewModel : ViewModel() {
    var display by mutableStateOf("0")
    var firstOperand by mutableStateOf(0.0)
    var currentOperator by mutableStateOf<String?>(null)
    var shouldResetDisplay by mutableStateOf(false)
    var isError by mutableStateOf(false)
}

@Composable
fun CalculatorScreen(viewModel: CalculatorViewModel = androidx.lifecycle.viewmodel.compose.viewModel()) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Дисплей калькулятора
        Text(
            text = viewModel.display,
            fontSize = 48.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.End,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        )

        // Кнопки калькулятора
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Первый ряд: 7, 8, 9, ÷
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CalculatorButton("7") { viewModel.appendDigit("7") }
                CalculatorButton("8") { viewModel.appendDigit("8") }
                CalculatorButton("9") { viewModel.appendDigit("9") }
                CalculatorButton("÷") { viewModel.setOperator("/") }
            }

            // Второй ряд: 4, 5, 6, ×
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CalculatorButton("4") { viewModel.appendDigit("4") }
                CalculatorButton("5") { viewModel.appendDigit("5") }
                CalculatorButton("6") { viewModel.appendDigit("6") }
                CalculatorButton("×") { viewModel.setOperator("*") }
            }

            // Третий ряд: 1, 2, 3, -
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CalculatorButton("1") { viewModel.appendDigit("1") }
                CalculatorButton("2") { viewModel.appendDigit("2") }
                CalculatorButton("3") { viewModel.appendDigit("3") }
                CalculatorButton("-") { viewModel.setOperator("-") }
            }

            // Четвертый ряд: 0, C, =, +
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CalculatorButton("0") { viewModel.appendDigit("0") }
                CalculatorButton("C") { viewModel.clear() }
                CalculatorButton("=") { viewModel.calculate() }
                CalculatorButton("+") { viewModel.setOperator("+") }
            }
        }
    }
}

@Composable
fun CalculatorButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .size(70.dp)
            .weight(1f)
    ) {
        Text(text = text, fontSize = 24.sp)
    }
}

// Расширения для ViewModel
fun CalculatorViewModel.appendDigit(digit: String) {
    if (isError) {
        clear()
        isError = false
    }

    if (shouldResetDisplay) {
        display = digit
        shouldResetDisplay = false
    } else {
        display = if (display == "0") digit else display + digit
    }
}

fun CalculatorViewModel.setOperator(op: String) {
    if (!isError) {
        firstOperand = display.toDouble()
        currentOperator = op
        shouldResetDisplay = true
    }
}

fun CalculatorViewModel.calculate() {
    if (currentOperator != null && !shouldResetDisplay && !isError) {
        val secondOperand = display.toDouble()
        val result = when (currentOperator) {
            "+" -> firstOperand + secondOperand
            "-" -> firstOperand - secondOperand
            "*" -> firstOperand * secondOperand
            "/" -> {
                if (secondOperand != 0.0) {
                    firstOperand / secondOperand
                } else {
                    isError = true
                    Double.NaN
                }
            }
            else -> 0.0
        }

        if (isError) {
            display = "Error"
        } else {
            display = if (result % 1 == 0.0) {
                result.toInt().toString()
            } else {
                String.format("%.2f", result).trimEnd('0').trimEnd('.')
            }
        }
        currentOperator = null
        shouldResetDisplay = true
    }
}

fun CalculatorViewModel.clear() {
    display = "0"
    firstOperand = 0.0
    currentOperator = null
    shouldResetDisplay = false
    isError = false
}

@Composable
fun CalculatorAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ColorScheme.light(),
        content = content
    )
}