
package com.example.calculator;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.math.BigDecimal;

public class MainActivity extends AppCompatActivity {

    TextView tvDisplay, tvExpression;

    double firstNumber = 0;
    String operator = "";
    boolean startNewNumber = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvDisplay = findViewById(R.id.tvDisplay);
        tvExpression = findViewById(R.id.tvExpression);

        // Number buttons
        int[] numberIds = {
                R.id.btn0, R.id.btn1, R.id.btn2,
                R.id.btn3, R.id.btn4, R.id.btn5,
                R.id.btn6, R.id.btn7, R.id.btn8,
                R.id.btn9, R.id.btn00
        };

        for (int id : numberIds) {
            Button button = findViewById(id);

            button.setOnClickListener(v -> {
                enterNumber(button.getText().toString());
            });
        }

        // Decimal button
        findViewById(R.id.btnDecimal).setOnClickListener(v -> {
            if (startNewNumber) {
                tvDisplay.setText("0.");
                startNewNumber = false;
            } else if (!tvDisplay.getText().toString().contains(".")) {
                tvDisplay.append(".");
            }
        });

        // Arithmetic operators
        findViewById(R.id.btnAdd).setOnClickListener(v -> setOperator("+"));
        findViewById(R.id.btnSubtract).setOnClickListener(v -> setOperator("-"));
        findViewById(R.id.btnMultiply).setOnClickListener(v -> setOperator("*"));
        findViewById(R.id.btnDivide).setOnClickListener(v -> setOperator("/"));

        // Equals button
        findViewById(R.id.btnEquals).setOnClickListener(v -> calculate());

        // Clear button
        findViewById(R.id.btnAC).setOnClickListener(v -> clearCalculator());

        // Delete button
        findViewById(R.id.btnDelete).setOnClickListener(v -> deleteDigit());

        // Percentage button
        findViewById(R.id.btnPercent).setOnClickListener(v -> percentage());

        // Positive / Negative button
        findViewById(R.id.btnSign).setOnClickListener(v -> changeSign());
    }

    // Enter numbers
    private void enterNumber(String number) {

        if (tvDisplay.getText().toString().equals("Error")) {
            clearCalculator();
        }

        if (startNewNumber) {
            tvDisplay.setText(number.equals("00") ? "0" : number);
            startNewNumber = false;
        } else if (tvDisplay.getText().toString().equals("0")) {
            tvDisplay.setText(number.equals("00") ? "0" : number);
        } else {
            tvDisplay.append(number);
        }
    }

    // Select arithmetic operator
    private void setOperator(String selectedOperator) {

        if (tvDisplay.getText().toString().equals("Error")) {
            clearCalculator();
            return;
        }

        if (!operator.isEmpty() && !startNewNumber) {
            calculate();
        }

        firstNumber = Double.parseDouble(
                tvDisplay.getText().toString()
        );

        operator = selectedOperator;

        String symbol = getSymbol(selectedOperator);

        tvExpression.setText(format(firstNumber) + " " + symbol);

        startNewNumber = true;
    }

    // Perform calculation
    private void calculate() {

        if (operator.isEmpty() || startNewNumber) {
            return;
        }

        double secondNumber = Double.parseDouble(
                tvDisplay.getText().toString()
        );

        double result = 0;

        switch (operator) {

            case "+":
                result = firstNumber + secondNumber;
                break;

            case "-":
                result = firstNumber - secondNumber;
                break;

            case "*":
                result = firstNumber * secondNumber;
                break;

            case "/":
                if (secondNumber == 0) {
                    tvExpression.setText("");
                    tvDisplay.setText("Error");
                    operator = "";
                    startNewNumber = true;
                    return;
                }

                result = firstNumber / secondNumber;
                break;
        }

        tvExpression.setText(
                format(firstNumber) + " " +
                        getSymbol(operator) + " " +
                        format(secondNumber) + " ="
        );

        tvDisplay.setText(format(result));

        firstNumber = result;
        operator = "";
        startNewNumber = true;
    }

    // Convert operator symbols
    private String getSymbol(String value) {

        if (value.equals("*")) {
            return "×";
        }

        if (value.equals("/")) {
            return "÷";
        }

        if (value.equals("-")) {
            return "−";
        }

        return value;
    }

    // Percentage calculation
    private void percentage() {

        if (tvDisplay.getText().toString().equals("Error")) {
            clearCalculator();
            return;
        }

        double value = Double.parseDouble(
                tvDisplay.getText().toString()
        );

        value = value / 100;

        tvDisplay.setText(format(value));
        startNewNumber = false;
    }

    // Change positive to negative and vice versa
    private void changeSign() {

        String value = tvDisplay.getText().toString();

        if (value.equals("0") || value.equals("Error")) {
            return;
        }

        if (value.startsWith("-")) {
            value = value.substring(1);
        } else {
            value = "-" + value;
        }

        tvDisplay.setText(value);
    }

    // Delete the last digit
    private void deleteDigit() {

        String value = tvDisplay.getText().toString();

        if (value.equals("Error")) {
            clearCalculator();
            return;
        }

        if (value.length() > 1) {

            value = value.substring(0, value.length() - 1);

            if (value.equals("-")) {
                value = "0";
            }

        } else {
            value = "0";
        }

        tvDisplay.setText(value);
        startNewNumber = false;
    }

    // Clear calculator
    private void clearCalculator() {

        tvDisplay.setText("0");
        tvExpression.setText("");

        firstNumber = 0;
        operator = "";
        startNewNumber = true;
    }

    // Format result without unnecessary decimal zeros
    private String format(double number) {

        return BigDecimal.valueOf(number)
                .stripTrailingZeros()
                .toPlainString();
    }
}
