package com.example.chatcode.feature.calculator.viewmodel

sealed class CalculatorAction {
    data class Number(val value: String) : CalculatorAction()
    data class Operator(val value: String) : CalculatorAction()
    object Decimal : CalculatorAction()
    object Clear : CalculatorAction()
    object Delete : CalculatorAction()
    object Calculate : CalculatorAction()
}