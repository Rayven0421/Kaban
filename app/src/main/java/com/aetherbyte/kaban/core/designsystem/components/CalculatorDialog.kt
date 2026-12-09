package com.aetherbyte.kaban.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.aetherbyte.kaban.R
import java.math.BigDecimal
import java.math.RoundingMode

fun evaluateMathExpression(input: String): String {
    if (input.isBlank()) return ""
    var cleaned = input.trim().replace("×", "*").replace("÷", "/").replace("−", "-")
    while (cleaned.isNotEmpty() && (cleaned.last() in listOf('+', '-', '*', '/', '.'))) {
        cleaned = cleaned.dropLast(1)
    }
    if (cleaned.isBlank()) return ""
    return try {
        val result = parseAndEvaluate(cleaned)
        if (result != null) {
            result.setScale(2, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()
        } else {
            ""
        }
    } catch (_: Exception) {
        ""
    }
}

private fun parseAndEvaluate(expression: String): BigDecimal? {
    val tokens = mutableListOf<String>()
    var current = ""
    for (i in expression.indices) {
        val char = expression[i]
        if (char in listOf('+', '-', '*', '/')) {
            val isUnaryMinus = (char == '-') && current.isEmpty() && (tokens.isEmpty() || tokens.last() in listOf("+", "-", "*", "/"))
            if (isUnaryMinus) {
                current += "-"
            } else {
                if (current.isNotEmpty()) {
                    tokens.add(current)
                    current = ""
                }
                tokens.add(char.toString())
            }
        } else if (char.isDigit() || char == '.') {
            current += char
        }
    }
    if (current.isNotEmpty()) {
        tokens.add(current)
    }

    if (tokens.isEmpty()) return null

    val pass1 = mutableListOf<String>()
    var i = 0
    while (i < tokens.size) {
        val token = tokens[i]
        if (token == "*" || token == "/") {
            val leftStr = pass1.removeLastOrNull() ?: return null
            val left = leftStr.toBigDecimalOrNull() ?: return null
            val rightStr = tokens.getOrNull(i + 1) ?: return null
            val right = rightStr.toBigDecimalOrNull() ?: return null
            val res = try {
                if (token == "*") {
                    left.multiply(right)
                } else {
                    if (right.compareTo(BigDecimal.ZERO) == 0) return null
                    left.divide(right, 6, RoundingMode.HALF_UP)
                }
            } catch (_: Exception) {
                return null
            }
            pass1.add(res.toPlainString())
            i += 2
        } else {
            pass1.add(token)
            i++
        }
    }

    if (pass1.isEmpty()) return null
    var total = pass1[0].toBigDecimalOrNull() ?: return null
    var j = 1
    while (j < pass1.size - 1) {
        val op = pass1[j]
        val nextVal = pass1[j + 1].toBigDecimalOrNull() ?: return null
        total = when (op) {
            "+" -> total.add(nextVal)
            "-" -> total.subtract(nextVal)
            else -> return null
        }
        j += 2
    }
    return total
}

internal fun appendDigit(currentFormula: String, digit: String): String {
    if (currentFormula == "0") return digit
    val lastOpIndex = currentFormula.indexOfLast { it in listOf('+', '−', '×', '÷') }
    val currentSegment = if (lastOpIndex == -1) currentFormula else currentFormula.substring(lastOpIndex + 1)
    if (currentSegment == "0") {
        return currentFormula.dropLast(1) + digit
    }
    return currentFormula + digit
}

internal fun appendDot(currentFormula: String): String {
    if (currentFormula.isEmpty()) return "0."
    val lastChar = currentFormula.last()
    if (lastChar in listOf('+', '−', '×', '÷')) {
        return "${currentFormula}0."
    }
    val lastOpIndex = currentFormula.indexOfLast { it in listOf('+', '−', '×', '÷') }
    val currentSegment = if (lastOpIndex == -1) currentFormula else currentFormula.substring(lastOpIndex + 1)
    if (currentSegment.contains('.')) {
        return currentFormula
    }
    return "$currentFormula."
}

internal fun appendOperator(currentFormula: String, op: String): String {
    if (currentFormula.isEmpty()) {
        return if (op == "−") "−" else currentFormula
    }
    var cleaned = currentFormula
    if (cleaned.endsWith('.')) {
        cleaned = cleaned.dropLast(1)
    }
    if (cleaned.isEmpty()) {
        return if (op == "−") "−" else ""
    }
    val lastChar = cleaned.last()
    if (lastChar in listOf('+', '−', '×', '÷')) {
        if ((lastChar == '×' || lastChar == '÷') && op == "−") {
            return cleaned + op
        }
        return cleaned.dropLast(1) + op
    }
    return cleaned + op
}

@Composable
fun CalculatorDialog(
    initialValue: String,
    currencySymbol: String,
    onApplyAmount: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var formula by remember { mutableStateOf(initialValue) }
    val evaluatedValue = remember(formula) { evaluateMathExpression(formula) }
    val showPreview = remember(evaluatedValue, formula) {
        if (evaluatedValue.isEmpty()) false
        else {
            val formulaBd = formula.toBigDecimalOrNull()
            val evalBd = evaluatedValue.toBigDecimalOrNull()
            if (formulaBd != null && evalBd != null) {
                formulaBd.compareTo(evalBd) != 0
            } else {
                evaluatedValue != formula
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.calculator_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = stringResource(R.string.action_close)
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            val defaultZeroDisplay = "0"
                            Text(
                                text = if (formula.isEmpty()) defaultZeroDisplay else formula,
                                style = MaterialTheme.typography.headlineMedium,
                                textAlign = TextAlign.End,
                                maxLines = 1
                            )
                            if (showPreview) {
                                Text(
                                    text = stringResource(R.string.calculator_eval_format, currencySymbol, evaluatedValue),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    textAlign = TextAlign.End
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    val buttons = listOf(
                        listOf("C", "⌫", "÷", "×"),
                        listOf("7", "8", "9", "−"),
                        listOf("4", "5", "6", "+"),
                        listOf("1", "2", "3", "=")
                    )

                    buttons.forEach { row ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            row.forEach { btn ->
                                KeypadButton(
                                    text = btn,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        when (btn) {
                                            "C" -> formula = ""
                                            "⌫" -> if (formula.isNotEmpty()) formula = formula.dropLast(1)
                                            "=" -> {
                                                val res = evaluateMathExpression(formula)
                                                if (res.isNotEmpty()) formula = res
                                            }
                                            "÷", "×", "−", "+" -> formula = appendOperator(formula, btn)
                                            else -> formula = appendDigit(formula, btn)
                                        }
                                    }
                                )
                            }
                        }
                    }

                    val zeroKey = "0"
                    val dotKey = "."
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        KeypadButton(
                            text = zeroKey,
                            modifier = Modifier.weight(1f),
                            onClick = { formula = appendDigit(formula, zeroKey) }
                        )
                        KeypadButton(
                            text = dotKey,
                            modifier = Modifier.weight(1f),
                            onClick = { formula = appendDot(formula) }
                        )
                        Button(
                            onClick = {
                                val evaluated = evaluateMathExpression(formula)
                                if (evaluated.isNotEmpty()) {
                                    onApplyAmount(evaluated)
                                }
                                onDismiss()
                            },
                            modifier = Modifier
                                .weight(2f)
                                .heightIn(min = 48.dp),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Text(text = stringResource(R.string.calculator_apply))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KeypadButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isOperator = text in listOf("÷", "×", "−", "+", "=")
    val isAction = text in listOf("C", "⌫")
    val containerColor = when {
        isOperator -> MaterialTheme.colorScheme.primaryContainer
        isAction -> MaterialTheme.colorScheme.errorContainer
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val contentColor = when {
        isOperator -> MaterialTheme.colorScheme.onPrimaryContainer
        isAction -> MaterialTheme.colorScheme.onErrorContainer
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(MaterialTheme.shapes.medium)
            .background(containerColor)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (text == "⌫") {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Backspace,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(20.dp)
            )
        } else {
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = contentColor
            )
        }
    }
}
