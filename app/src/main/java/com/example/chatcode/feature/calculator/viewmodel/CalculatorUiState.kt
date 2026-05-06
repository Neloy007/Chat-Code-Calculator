package com.example.chatcode.feature.calculator.viewmodel

data class CalculatorUiState(
    val expression: String = "",
    val result: String = "0",
    val isUnlocked: Boolean = false,
    val isError: Boolean = false
)