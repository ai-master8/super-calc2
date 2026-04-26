package com.example.supercalc2.viewmodel

import androidx.lifecycle.ViewModel
import com.example.supercalc2.math.AngleMode
import com.example.supercalc2.math.ExpressionEvaluator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class CalculatorState(
    val expression: String = "",
    val result: String = "0",
    val isShiftActive: Boolean = false,
    val angleMode: AngleMode = AngleMode.DEG,
    val memory: Double = 0.0,
    val hasMemory: Boolean = false,
    val lastAnswer: String = "0",
    val numBase: NumBase = NumBase.DEC
)

enum class NumBase { DEC, HEX, OCT, BIN }

// Functions that auto-append opening parenthesis
private val FUNC_TOKENS = setOf(
    "sin(", "cos(", "tan(", "asin(", "acos(", "atan(",
    "sinh(", "cosh(", "tanh(", "ln(", "log(", "sqrt(", "cbrt(",
    "exp(", "pow10(", "inv(", "abs(", "fact(", "nCr(", "nPr("
)

class CalculatorViewModel : ViewModel() {

    private val _state = MutableStateFlow(CalculatorState())
    val state: StateFlow<CalculatorState> = _state.asStateFlow()

    fun onAction(action: String) {
        val current = _state.value

        // After error clear expression on any action except AC
        if (current.result == "Error" && action !in listOf("AC", "DEL")) {
            _state.value = current.copy(expression = "", result = "0")
        }

        when (action) {
            "AC"    -> clearAll()
            "DEL"   -> deleteLast()
            "="     -> calculateResult()
            "SHIFT" -> _state.value = current.copy(isShiftActive = !current.isShiftActive)
            "DEG"   -> cycleAngleMode()

            // Memory operations
            "MS"    -> memorySave()
            "MR"    -> memoryRecall()
            "M+"    -> memoryAdd()
            "M-"    -> memorySubtract()
            "MC"    -> memoryClear()

            // Number base
            "DEC"   -> _state.value = current.copy(numBase = NumBase.DEC)
            "HEX"   -> _state.value = current.copy(numBase = NumBase.HEX)
            "OCT"   -> _state.value = current.copy(numBase = NumBase.OCT)
            "BIN"   -> _state.value = current.copy(numBase = NumBase.BIN)

            // Constants
            "π"     -> appendToExpression("π")
            "e"     -> appendToExpression("e_const")
            "ANS"   -> appendToExpression(current.lastAnswer)
            "EXP"   -> appendToExpression("×10^")

            // Functions (with shift variants)
            "sin"   -> if (current.isShiftActive) appendFunc("asin(") else appendFunc("sin(")
            "cos"   -> if (current.isShiftActive) appendFunc("acos(") else appendFunc("cos(")
            "tan"   -> if (current.isShiftActive) appendFunc("atan(") else appendFunc("tan(")
            "ln"    -> if (current.isShiftActive) appendFunc("exp(") else appendFunc("ln(")
            "log"   -> if (current.isShiftActive) appendFunc("pow10(") else appendFunc("log(")
            "√"     -> if (current.isShiftActive) appendFunc("cbrt(") else appendFunc("sqrt(")
            "x²"    -> appendToExpression("^2")
            "x³"    -> appendToExpression("^3")
            "^"     -> appendToExpression("^")
            "n!"    -> appendFunc("fact(")
            "nCr"   -> appendFunc("nCr(")
            "nPr"   -> appendFunc("nPr(")
            "1/x"   -> appendFunc("inv(")
            "hyp"   -> handleHyp()

            // Brackets
            "("     -> appendToExpression("(")
            ")"     -> appendToExpression(")")

            // Operators
            "+"     -> appendOperator("+")
            "-"     -> appendOperator("-")
            "×"     -> appendOperator("*")
            "÷"     -> appendOperator("/")
            "%"     -> appendToExpression("%")
            "MOD"   -> appendOperator("%")

            // Digits and decimal
            "."     -> appendDot()

            // Conversion modes (display-only for base conversion)
            "CONV"  -> { /* placeholder */ }
            "CNST"  -> { /* placeholder */ }

            else    -> appendDigitOrChar(action)
        }

        // Auto-reset shift after using a shift-sensitive function
        if (current.isShiftActive && action in listOf("sin", "cos", "tan", "ln", "log", "√")) {
            _state.value = _state.value.copy(isShiftActive = false)
        }
    }

    private fun clearAll() {
        _state.value = CalculatorState(
            memory = _state.value.memory,
            hasMemory = _state.value.hasMemory,
            lastAnswer = _state.value.lastAnswer,
            angleMode = _state.value.angleMode
        )
    }

    private fun deleteLast() {
        val expr = _state.value.expression
        if (expr.isEmpty()) return
        // Try to remove whole multi-char token
        val newExpr = when {
            expr.endsWith("e_const") -> expr.dropLast(7)
            expr.endsWith("×10^")   -> expr.dropLast(4)
            else -> expr.dropLast(1)
        }
        _state.value = _state.value.copy(expression = newExpr)
        liveEvaluate(newExpr)
    }

    private fun appendToExpression(token: String) {
        val newExpr = _state.value.expression + token
        _state.value = _state.value.copy(expression = newExpr)
        liveEvaluate(newExpr)
    }

    private fun appendFunc(func: String) {
        val newExpr = _state.value.expression + func
        _state.value = _state.value.copy(expression = newExpr)
    }

    private fun appendOperator(op: String) {
        val expr = _state.value.expression
        if (expr.isEmpty() && op == "-") {
            appendToExpression(op); return
        }
        if (expr.isEmpty()) return
        val last = expr.last()
        val newExpr = if (last in listOf('+', '-', '*', '/')) {
            expr.dropLast(1) + op
        } else {
            expr + op
        }
        _state.value = _state.value.copy(expression = newExpr)
    }

    private fun appendDot() {
        val expr = _state.value.expression
        // Find start of current number segment
        val lastOpIdx = expr.lastIndexOfAny(charArrayOf('+', '-', '*', '/', '('))
        val currentNum = expr.substring(lastOpIdx + 1)
        if ('.' !in currentNum) {
            val token = if (currentNum.isEmpty()) "0." else "."
            appendToExpression(token)
        }
    }

    private fun appendDigitOrChar(ch: String) {
        val expr = _state.value.expression
        // If result shown and expression is empty (post =), start fresh
        val newExpr = expr + ch
        _state.value = _state.value.copy(expression = newExpr)
        liveEvaluate(newExpr)
    }

    private fun liveEvaluate(expr: String) {
        if (expr.isEmpty()) {
            _state.value = _state.value.copy(result = "0")
            return
        }
        // Balance parentheses for live preview
        val balanced = balanceParens(expr)
        val result = ExpressionEvaluator.evaluate(
            balanced.replace("π", "π").replace("×10^", "*10^"),
            _state.value.angleMode
        )
        if (result != "Error") {
            _state.value = _state.value.copy(result = result)
        }
    }

    private fun calculateResult() {
        val expr = _state.value.expression
        if (expr.isEmpty()) return
        val balanced = balanceParens(expr)
        val result = ExpressionEvaluator.evaluate(
            balanced.replace("×10^", "*10^"),
            _state.value.angleMode
        )
        _state.value = _state.value.copy(
            result = result,
            lastAnswer = if (result != "Error") result else _state.value.lastAnswer,
            expression = ""
        )
    }

    private fun cycleAngleMode() {
        val next = when (_state.value.angleMode) {
            AngleMode.DEG  -> AngleMode.RAD
            AngleMode.RAD  -> AngleMode.GRAD
            AngleMode.GRAD -> AngleMode.DEG
        }
        _state.value = _state.value.copy(angleMode = next)
    }

    private fun handleHyp() {
        // Toggle: will be applied on next trig button press – for now append marker
        // In this implementation, hyp functions are exposed via button labels
    }

    // Memory
    private fun memorySave() {
        val v = _state.value.result.toDoubleOrNull() ?: return
        _state.value = _state.value.copy(memory = v, hasMemory = true)
    }

    private fun memoryRecall() {
        val mem = _state.value.memory
        val token = if (mem == mem.toLong().toDouble()) mem.toLong().toString() else mem.toString()
        appendToExpression(token)
    }

    private fun memoryAdd() {
        val v = _state.value.result.toDoubleOrNull() ?: return
        val newMem = _state.value.memory + v
        _state.value = _state.value.copy(memory = newMem, hasMemory = true)
    }

    private fun memorySubtract() {
        val v = _state.value.result.toDoubleOrNull() ?: return
        val newMem = _state.value.memory - v
        _state.value = _state.value.copy(memory = newMem, hasMemory = true)
    }

    private fun memoryClear() {
        _state.value = _state.value.copy(memory = 0.0, hasMemory = false)
    }

    private fun balanceParens(expr: String): String {
        val open = expr.count { it == '(' }
        val close = expr.count { it == ')' }
        val diff = open - close
        return if (diff > 0) expr + ")".repeat(diff) else expr
    }
}
