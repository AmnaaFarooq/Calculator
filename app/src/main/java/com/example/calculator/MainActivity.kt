package com.example.calculator

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.math.BigDecimal
import java.math.RoundingMode

class MainActivity : AppCompatActivity() {

    private lateinit var tvDisplay: TextView
    private lateinit var tvExpression: TextView

    private var currentInput = StringBuilder()
    private var firstOperand: Double? = null
    private var operator: String? = null
    private var justCalculated = false
    private var expressionStr = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvDisplay = findViewById(R.id.tvDisplay)
        tvExpression = findViewById(R.id.tvExpression)

        setupButtons()
        updateDisplay("0")
    }

    private fun setupButtons() {
        // Number buttons
        val numberIds = mapOf(
            R.id.btn0 to "0", R.id.btn1 to "1", R.id.btn2 to "2",
            R.id.btn3 to "3", R.id.btn4 to "4", R.id.btn5 to "5",
            R.id.btn6 to "6", R.id.btn7 to "7", R.id.btn8 to "8",
            R.id.btn9 to "9"
        )
        for ((id, digit) in numberIds) {
            findViewById<Button>(id).setOnClickListener { onDigitClick(digit) }
        }

        // Decimal
        findViewById<Button>(R.id.btnDot).setOnClickListener { onDecimalClick() }

        // Operators
        val operatorIds = mapOf(
            R.id.btnAdd to "+", R.id.btnSub to "−",
            R.id.btnMul to "×", R.id.btnDiv to "÷"
        )
        for ((id, op) in operatorIds) {
            findViewById<Button>(id).setOnClickListener { onOperatorClick(op) }
        }

        // Special buttons
        findViewById<Button>(R.id.btnEquals).setOnClickListener { onEqualsClick() }
        findViewById<Button>(R.id.btnClear).setOnClickListener { onClearClick() }
        findViewById<Button>(R.id.btnBackspace).setOnClickListener { onBackspaceClick() }
        findViewById<Button>(R.id.btnPlusMinus).setOnClickListener { onPlusMinusClick() }
        findViewById<Button>(R.id.btnPercent).setOnClickListener { onPercentClick() }
    }

    private fun onDigitClick(digit: String) {
        if (justCalculated) {
            currentInput.clear()
            expressionStr = ""
            justCalculated = false
        }
        if (digit == "0" && currentInput.toString() == "0") return
        if (currentInput.length >= 12) return

        currentInput.append(digit)
        updateDisplay(currentInput.toString())
    }

    private fun onDecimalClick() {
        if (justCalculated) {
            currentInput.clear()
            currentInput.append("0")
            expressionStr = ""
            justCalculated = false
        }
        if (currentInput.isEmpty()) currentInput.append("0")
        if (!currentInput.contains(".")) {
            currentInput.append(".")
        }
        updateDisplay(currentInput.toString())
    }

    private fun onOperatorClick(op: String) {
        if (currentInput.isNotEmpty() && firstOperand != null && operator != null) {
            // Chain calculation
            calculate()
        }
        if (currentInput.isNotEmpty() || firstOperand != null) {
            if (currentInput.isNotEmpty()) {
                firstOperand = currentInput.toString().toDoubleOrNull()
            }
            operator = op
            expressionStr = "${formatNumber(firstOperand ?: 0.0)} $op"
            tvExpression.text = expressionStr
            currentInput.clear()
            justCalculated = false
        }
    }

    private fun onEqualsClick() {
        if (firstOperand != null && operator != null && currentInput.isNotEmpty()) {
            calculate()
            operator = null
            firstOperand = null
            justCalculated = true
        }
    }

    private fun calculate() {
        val second = currentInput.toString().toDoubleOrNull() ?: return
        val first = firstOperand ?: return
        val op = operator ?: return

        expressionStr = "${formatNumber(first)} $op ${formatNumber(second)} ="
        tvExpression.text = expressionStr

        val result: Double? = when (op) {
            "+" -> first + second
            "−" -> first - second
            "×" -> first * second
            "÷" -> {
                if (second == 0.0) {
                    showError("Cannot divide by zero")
                    return
                }
                first / second
            }
            else -> null
        }

        result?.let {
            val formatted = formatNumber(it)
            firstOperand = it
            currentInput.clear()
            currentInput.append(formatted)
            updateDisplay(formatted)
        }
    }

    private fun onClearClick() {
        currentInput.clear()
        firstOperand = null
        operator = null
        expressionStr = ""
        justCalculated = false
        tvExpression.text = ""
        updateDisplay("0")
    }

    private fun onBackspaceClick() {
        if (justCalculated) {
            onClearClick()
            return
        }
        if (currentInput.isNotEmpty()) {
            currentInput.deleteCharAt(currentInput.length - 1)
            updateDisplay(if (currentInput.isEmpty()) "0" else currentInput.toString())
        }
    }

    private fun onPlusMinusClick() {
        if (currentInput.isNotEmpty() && currentInput.toString() != "0") {
            if (currentInput[0] == '-') {
                currentInput.deleteCharAt(0)
            } else {
                currentInput.insert(0, '-')
            }
            updateDisplay(currentInput.toString())
        }
    }

    private fun onPercentClick() {
        val value = currentInput.toString().toDoubleOrNull() ?: return
        val result = value / 100.0
        val formatted = formatNumber(result)
        currentInput.clear()
        currentInput.append(formatted)
        updateDisplay(formatted)
    }

    private fun formatNumber(value: Double): String {
        return if (value == value.toLong().toDouble()) {
            value.toLong().toString()
        } else {
            try {
                BigDecimal(value).setScale(8, RoundingMode.HALF_UP)
                    .stripTrailingZeros().toPlainString()
            } catch (e: Exception) {
                value.toString()
            }
        }
    }

    private fun updateDisplay(text: String) {
        tvDisplay.text = text
        // Auto-scale text size
        tvDisplay.textSize = when {
            text.length > 12 -> 28f
            text.length > 8  -> 36f
            else             -> 48f
        }
    }

    private fun showError(msg: String) {
        tvDisplay.text = msg
        tvDisplay.textSize = 22f
        tvExpression.text = ""
        currentInput.clear()
        firstOperand = null
        operator = null
        justCalculated = true
    }
}
