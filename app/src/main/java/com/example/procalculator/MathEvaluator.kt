package com.example.procalculator

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import java.util.Stack
import kotlin.math.pow
import kotlin.math.sqrt

object MathEvaluator {

    fun evaluate(expression: String): String {
        return try {
            val tokens = tokenize(expression)
            val postfix = shuntingYard(tokens)
            val result = calculateRPN(postfix)
            // Format to remove trailing zeros
            result.stripTrailingZeros().toPlainString()
        } catch (e: Exception) {
            "Error"
        }
    }

    private fun tokenize(expr: String): List<String> {
        val tokens = mutableListOf<String>()
        var numberBuffer = StringBuilder()

        var i = 0
        while (i < expr.length) {
            val c = expr[i]
            
            if (c.isDigit() || c == '.') {
                numberBuffer.append(c)
            } else {
                if (numberBuffer.isNotEmpty()) {
                    tokens.add(numberBuffer.toString())
                    numberBuffer = StringBuilder()
                }
                
                // Handle implicit multiplication (e.g. 2(3) -> 2*(3))
                if (c == '(' && tokens.isNotEmpty() && (tokens.last().first().isDigit() || tokens.last() == ")")) {
                    tokens.add("*")
                }
                
                // Handle sqrt symbol
                if (c == '√') {
                    // if preceded by number, imply multiplication: 2√9 -> 2*√9
                    if (tokens.isNotEmpty() && (tokens.last().first().isDigit() || tokens.last() == ")")) {
                       tokens.add("*") 
                    }
                    tokens.add("√")
                } else if ("+-*/^()%".contains(c)) {
                    tokens.add(c.toString())
                }
            }
            i++
        }
        if (numberBuffer.isNotEmpty()) {
            tokens.add(numberBuffer.toString())
        }
        return tokens
    }

    private fun shuntingYard(tokens: List<String>): List<String> {
        val output = mutableListOf<String>()
        val stack = Stack<String>()

        val precedence = mapOf(
            "+" to 1, "-" to 1,
            "*" to 2, "/" to 2, "%" to 2,
            "^" to 3, "√" to 3
        )

        for (token in tokens) {
            if (token.first().isDigit() || (token.length > 1 && token.first() == '-')) {
                output.add(token)
            } else if (token == "√") {
                 stack.push(token)
            } else if (token == "(") {
                stack.push(token)
            } else if (token == ")") {
                while (stack.isNotEmpty() && stack.peek() != "(") {
                    output.add(stack.pop())
                }
                if(stack.isNotEmpty()) stack.pop() // pop "("
            } else {
                // Operator
                while (stack.isNotEmpty() && stack.peek() != "(" &&
                    (precedence[stack.peek()] ?: 0) >= (precedence[token] ?: 0)
                ) {
                    output.add(stack.pop())
                }
                stack.push(token)
            }
        }
        while (stack.isNotEmpty()) {
            output.add(stack.pop())
        }
        return output
    }

    private fun calculateRPN(tokens: List<String>): BigDecimal {
        val stack = Stack<BigDecimal>()
        val mc = MathContext(16, RoundingMode.HALF_UP) // Precision

        for (token in tokens) {
            if (token.first().isDigit() || (token.length > 1 && token.first() == '.')) {
                stack.push(BigDecimal(token))
            } else {
                if (token == "√") {
                    val a = stack.pop()
                    // BigDecimal sqrt is complex in older Java versions, using double approximation for simplicity here
                    stack.push(BigDecimal(sqrt(a.toDouble())))
                } else {
                    val b = stack.pop()
                    val a = if (stack.isNotEmpty()) stack.pop() else BigDecimal.ZERO
                    
                    when (token) {
                        "+" -> stack.push(a.add(b, mc))
                        "-" -> stack.push(a.subtract(b, mc))
                        "*" -> stack.push(a.multiply(b, mc))
                        "/" -> stack.push(a.divide(b, mc))
                        "%" -> stack.push(a.multiply(b.divide(BigDecimal(100), mc), mc)) // 50 * 10% = 5
                        "^" -> stack.push(BigDecimal(a.toDouble().pow(b.toDouble())))
                    }
                }
            }
        }
        return if (stack.isNotEmpty()) stack.pop() else BigDecimal.ZERO
    }
}