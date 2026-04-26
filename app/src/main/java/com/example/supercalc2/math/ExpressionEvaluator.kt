package com.example.supercalc2.math

import net.objecthunter.exp4j.ExpressionBuilder
import net.objecthunter.exp4j.function.Function
import net.objecthunter.exp4j.operator.Operator
import java.math.BigDecimal
import java.math.MathContext

enum class AngleMode { DEG, RAD, GRAD }

object ExpressionEvaluator {

    // Custom factorial function
    private val factFunc = object : Function("fact", 1) {
        override fun apply(vararg args: Double): Double {
            val n = args[0].toLong()
            if (n < 0 || args[0] != n.toDouble()) return Double.NaN
            if (n > 170) return Double.POSITIVE_INFINITY
            var result = 1.0
            for (i in 2..n) result *= i
            return result
        }
    }

    // Custom nCr function
    private val nCrFunc = object : Function("nCr", 2) {
        override fun apply(vararg args: Double): Double {
            val n = args[0].toLong()
            val r = args[1].toLong()
            if (r < 0 || r > n) return Double.NaN
            var result = 1.0
            for (i in 0 until r) {
                result = result * (n - i) / (i + 1)
            }
            return result
        }
    }

    // Custom nPr function
    private val nPrFunc = object : Function("nPr", 2) {
        override fun apply(vararg args: Double): Double {
            val n = args[0].toLong()
            val r = args[1].toLong()
            if (r < 0 || r > n) return Double.NaN
            var result = 1.0
            for (i in 0 until r) result *= (n - i)
            return result
        }
    }

    // Trig functions that respect angle mode – built dynamically
    private fun buildTrigFunctions(mode: AngleMode): List<Function> {
        fun toRad(x: Double) = when (mode) {
            AngleMode.DEG  -> Math.toRadians(x)
            AngleMode.GRAD -> x * Math.PI / 200.0
            AngleMode.RAD  -> x
        }
        fun fromRad(x: Double) = when (mode) {
            AngleMode.DEG  -> Math.toDegrees(x)
            AngleMode.GRAD -> x * 200.0 / Math.PI
            AngleMode.RAD  -> x
        }

        return listOf(
            object : Function("sin", 1) {
                override fun apply(vararg a: Double) = Math.sin(toRad(a[0]))
            },
            object : Function("cos", 1) {
                override fun apply(vararg a: Double) = Math.cos(toRad(a[0]))
            },
            object : Function("tan", 1) {
                override fun apply(vararg a: Double) = Math.tan(toRad(a[0]))
            },
            object : Function("asin", 1) {
                override fun apply(vararg a: Double) = fromRad(Math.asin(a[0]))
            },
            object : Function("acos", 1) {
                override fun apply(vararg a: Double) = fromRad(Math.acos(a[0]))
            },
            object : Function("atan", 1) {
                override fun apply(vararg a: Double) = fromRad(Math.atan(a[0]))
            },
            object : Function("sinh", 1) {
                override fun apply(vararg a: Double) = Math.sinh(a[0])
            },
            object : Function("cosh", 1) {
                override fun apply(vararg a: Double) = Math.cosh(a[0])
            },
            object : Function("tanh", 1) {
                override fun apply(vararg a: Double) = Math.tanh(a[0])
            },
            object : Function("ln", 1) {
                override fun apply(vararg a: Double) = Math.log(a[0])
            },
            object : Function("log", 1) {
                override fun apply(vararg a: Double) = Math.log10(a[0])
            },
            object : Function("sqrt", 1) {
                override fun apply(vararg a: Double) = Math.sqrt(a[0])
            },
            object : Function("cbrt", 1) {
                override fun apply(vararg a: Double) = Math.cbrt(a[0])
            },
            object : Function("exp", 1) {
                override fun apply(vararg a: Double) = Math.exp(a[0])
            },
            object : Function("pow10", 1) {
                override fun apply(vararg a: Double) = Math.pow(10.0, a[0])
            },
            object : Function("inv", 1) {
                override fun apply(vararg a: Double) = 1.0 / a[0]
            },
            object : Function("abs", 1) {
                override fun apply(vararg a: Double) = Math.abs(a[0])
            }
        )
    }

    // Percentage operator: makes a% = a/100
    private val percentOp = object : Operator("%", 1, true, Operator.PRECEDENCE_POWER + 1) {
        override fun apply(vararg args: Double) = args[0] / 100.0
    }

    fun evaluate(expression: String, angleMode: AngleMode = AngleMode.DEG): String {
        return try {
            val trigFunctions = buildTrigFunctions(angleMode)
            val allFunctions = listOf(factFunc, nCrFunc, nPrFunc) + trigFunctions

            val expr = ExpressionBuilder(expression)
                .functions(*allFunctions.toTypedArray())
                .operator(percentOp)
                .variables("π", "e_const")
                .build()
                .setVariable("π", Math.PI)
                .setVariable("e_const", Math.E)

            val result = expr.evaluate()

            if (result.isNaN() || result.isInfinite()) {
                "Error"
            } else {
                formatResult(result)
            }
        } catch (e: Exception) {
            "Error"
        }
    }

    private fun formatResult(value: Double): String {
        if (value == value.toLong().toDouble() && Math.abs(value) < 1e15) {
            return value.toLong().toString()
        }
        val bd = BigDecimal(value, MathContext.DECIMAL64)
        val plain = bd.stripTrailingZeros()
        val absVal = Math.abs(value)
        return if (absVal >= 1e10 || (absVal < 1e-4 && absVal > 0)) {
            String.format("%.6e", value).trimEnd('0').trimEnd('.')
                .replace("e+0", "×10^").replace("e-0", "×10^-").replace("e+", "×10^")
                .replace("e-", "×10^-").replace("e", "×10^")
        } else {
            val str = plain.toPlainString()
            if (str.contains('.')) str.trimEnd('0').trimEnd('.') else str
        }
    }
}
