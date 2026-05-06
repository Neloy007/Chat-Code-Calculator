package com.example.chatcode.feature.calculator.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import net.objecthunter.exp4j.ExpressionBuilder

class CalculatorViewModel : ViewModel() {

    var uiState by mutableStateOf(CalculatorUiState())
        private set

    private val secretPin = "12345"

    fun onAction(action: CalculatorAction) {
        when (action) {
            is CalculatorAction.Number -> append(action.value)
            is CalculatorAction.Operator -> appendOperator(action.value)
            CalculatorAction.Decimal -> appendDecimal()
            CalculatorAction.Clear -> clear()
            CalculatorAction.Delete -> deleteLast()
            CalculatorAction.Calculate -> calculate()
        }
    }

    private fun append(value: String) {
        uiState = uiState.copy(
            expression = uiState.expression + value,
            isUnlocked = false
        )
    }

    private fun appendOperator(op: String) {
        if (uiState.expression.isEmpty()) return

        val last = uiState.expression.last()
        if ("+-*/".contains(last)) return

        append(op)
    }

    private fun appendDecimal() {
        val expr = uiState.expression
        val lastNumber = expr.split("+", "-", "*", "/").lastOrNull() ?: ""
        if (lastNumber.contains(".")) return
        append(".")
    }

    private fun clear() {
        uiState = CalculatorUiState()
    }

    private fun deleteLast() {
        if (uiState.expression.isNotEmpty()) {
            uiState = uiState.copy(
                expression = uiState.expression.dropLast(1)
            )
        }
    }

    private fun calculate() {
        val expr = uiState.expression
        if (expr.isBlank()) return

        // Secret PIN unlock feature
        if (expr == secretPin) {
            uiState = CalculatorUiState(
                expression = "",
                result = "",
                isUnlocked = true
            )
            return
        }

        try {
            val cleaned = expr.replace("×", "*").replace("÷", "/")
            val result = ExpressionBuilder(cleaned).build().evaluate()

            uiState = uiState.copy(
                result = if (result % 1 == 0.0) {
                    result.toLong().toString()
                } else {
                    result.toString()
                }
            )
        } catch (e: Exception) {
            uiState = uiState.copy(result = "Error")
        }
    }

    fun resetUnlock() {
        uiState = uiState.copy(isUnlocked = false)
    }
}