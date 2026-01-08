package com.example.procalculator

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

data class HistoryItem(val expression: String, val result: String)

class CalculatorViewModel : ViewModel() {
    var expression by mutableStateOf("")
        private set
    
    var resultPreview by mutableStateOf("")
        private set

    private val _history = mutableStateListOf<HistoryItem>()
    val history: List<HistoryItem> = _history

    fun onAction(action: CalculatorAction) {
        when (action) {
            is CalculatorAction.Number -> {
                expression += action.number
                updatePreview()
            }
            is CalculatorAction.Operator -> {
                if (expression.isNotEmpty() && !"+-*/^%".contains(expression.last())) {
                    expression += action.symbol
                }
            }
            is CalculatorAction.Clear -> {
                expression = ""
                resultPreview = ""
            }
            is CalculatorAction.Delete -> {
                if (expression.isNotEmpty()) {
                    expression = expression.dropLast(1)
                    updatePreview()
                }
            }
            is CalculatorAction.Calculate -> {
                val result = MathEvaluator.evaluate(expression)
                if (result != "Error") {
                    addToHistory(expression, result)
                    expression = result
                    resultPreview = ""
                } else {
                    expression = "Error"
                }
            }
            is CalculatorAction.Decimal -> {
                if (!expression.endsWith(".")) {
                    expression += "."
                }
            }
            is CalculatorAction.Parentheses -> {
                expression += "()" // Simple implementation, user moves cursor or we handle logic better
                // For simplicity, let's just add an open bracket if last was operator, else close
                // But simplified for this demo:
                // expression += "(" 
            }
            is CalculatorAction.CustomText -> {
                expression += action.text
            }
            is CalculatorAction.ClearHistory -> {
                _history.clear()
            }
        }
    }

    private fun updatePreview() {
        if (expression.isEmpty()) {
            resultPreview = ""
            return
        }
        // Attempt to calculate preview if valid
        if (expression.any { it.isDigit() }) {
             val res = MathEvaluator.evaluate(expression)
             if (res != "Error") resultPreview = res
        }
    }

    private fun addToHistory(expr: String, res: String) {
        _history.add(0, HistoryItem(expr, res))
    }
}

sealed class CalculatorAction {
    data class Number(val number: String) : CalculatorAction()
    data class Operator(val symbol: String) : CalculatorAction()
    data class CustomText(val text: String) : CalculatorAction()
    object Clear : CalculatorAction()
    object Delete : CalculatorAction()
    object Calculate : CalculatorAction()
    object Decimal : CalculatorAction()
    object Parentheses : CalculatorAction()
    object ClearHistory : CalculatorAction()
}