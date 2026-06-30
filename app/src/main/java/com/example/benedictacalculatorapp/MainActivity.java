package com.example.benedictacalculatorapp;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    TextView resultText;

    String currentInput = "";
    String displayInput = "";
    String fullExpression = "";

    double runningResult = 0;
    String operator = "";
    String pendingFunction = "";

    boolean isNewInput = true;
    boolean hasRunningResult = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        resultText = findViewById(R.id.resultText);

        findViewById(R.id.btn0).setOnClickListener(v -> addNumber("0"));
        findViewById(R.id.btn1).setOnClickListener(v -> addNumber("1"));
        findViewById(R.id.btn2).setOnClickListener(v -> addNumber("2"));
        findViewById(R.id.btn3).setOnClickListener(v -> addNumber("3"));
        findViewById(R.id.btn4).setOnClickListener(v -> addNumber("4"));
        findViewById(R.id.btn5).setOnClickListener(v -> addNumber("5"));
        findViewById(R.id.btn6).setOnClickListener(v -> addNumber("6"));
        findViewById(R.id.btn7).setOnClickListener(v -> addNumber("7"));
        findViewById(R.id.btn8).setOnClickListener(v -> addNumber("8"));
        findViewById(R.id.btn9).setOnClickListener(v -> addNumber("9"));

        findViewById(R.id.btnDot).setOnClickListener(v -> addDot());
        findViewById(R.id.btnAC).setOnClickListener(v -> clearAll());
        findViewById(R.id.btnDEL).setOnClickListener(v -> deleteLast());

        findViewById(R.id.btnPlus).setOnClickListener(v -> setOperator("+"));
        findViewById(R.id.btnMinus).setOnClickListener(v -> setOperator("-"));
        findViewById(R.id.btnMultiply).setOnClickListener(v -> setOperator("*"));
        findViewById(R.id.btnDivide).setOnClickListener(v -> setOperator("/"));

        findViewById(R.id.btnEqual).setOnClickListener(v -> calculateResult());

        findViewById(R.id.btnPercent).setOnClickListener(v -> calculateInstantPercent());
        findViewById(R.id.btnSqrt).setOnClickListener(v -> startFunction("√"));
        findViewById(R.id.btnSin).setOnClickListener(v -> startFunction("sin"));
        findViewById(R.id.btnCos).setOnClickListener(v -> startFunction("cos"));
        findViewById(R.id.btnTan).setOnClickListener(v -> startFunction("tan"));
        findViewById(R.id.btnLog).setOnClickListener(v -> startFunction("log"));

        findViewById(R.id.btnPlusMinus).setOnClickListener(v -> changeSign());
        findViewById(R.id.btnPi).setOnClickListener(v -> addConstant(Math.PI, "π"));
        findViewById(R.id.btnE).setOnClickListener(v -> addConstant(Math.E, "e"));
        findViewById(R.id.btnSquare).setOnClickListener(v -> calculateSquare());
    }

    void addNumber(String number) {
        if (isNewInput) {
            currentInput = "";
            displayInput = "";
            isNewInput = false;
        }

        currentInput += number;
        displayInput += number;
        updateDisplay();
    }

    void addDot() {
        if (!currentInput.contains(".")) {
            if (currentInput.equals("")) {
                currentInput = "0";
                displayInput = "0";
            }

            currentInput += ".";
            displayInput += ".";
            updateDisplay();
        }
    }

    void addConstant(double value, String symbol) {
        if (isNewInput) {
            currentInput = "";
            displayInput = "";
            isNewInput = false;
        }

        currentInput = String.valueOf(value);
        displayInput = symbol;
        updateDisplay();
    }

    void setOperator(String selectedOperator) {
        if (!currentInput.equals("")) {
            double number = Double.parseDouble(currentInput);

            if (!hasRunningResult) {
                runningResult = number;
                hasRunningResult = true;
                fullExpression = displayInput;
            } else if (!operator.equals("")) {
                runningResult = applyOperator(runningResult, number, operator);
                fullExpression += " " + displayInput;
            }

            operator = selectedOperator;
            fullExpression += " " + getOperatorSymbol(selectedOperator);
            resultText.setText(fullExpression);

            currentInput = "";
            displayInput = "";
            isNewInput = false;
        }
    }

    void calculateResult() {
        if (!pendingFunction.equals("")) {
            calculatePendingFunction();
            return;
        }

        if (currentInput.equals("") || operator.equals("")) {
            return;
        }

        double number = Double.parseDouble(currentInput);
        double result = applyOperator(runningResult, number, operator);

        showResult(result);

        currentInput = formatResult(result);
        displayInput = currentInput;
        fullExpression = "";
        operator = "";
        runningResult = result;
        hasRunningResult = false;
        isNewInput = true;
    }

    double applyOperator(double first, double second, String op) {
        switch (op) {
            case "+":
                return first + second;
            case "-":
                return first - second;
            case "*":
                return first * second;
            case "/":
                if (second == 0) {
                    resultText.setText("Cannot divide by zero");
                    clearCalculationOnly();
                    return 0;
                }
                return first / second;
            default:
                return second;
        }
    }

    String getOperatorSymbol(String op) {
        if (op.equals("*")) return "×";
        if (op.equals("/")) return "÷";
        return op;
    }

    void startFunction(String functionName) {
        pendingFunction = functionName;
        currentInput = "";
        displayInput = "";
        isNewInput = false;

        if (functionName.equals("√")) {
            resultText.setText("√(");
        } else {
            resultText.setText(functionName + "(");
        }
    }

    void calculatePendingFunction() {
        if (currentInput.equals("")) {
            return;
        }

        double number = Double.parseDouble(currentInput);
        double result = 0;

        if (pendingFunction.equals("sin")) {
            result = Math.sin(Math.toRadians(number));
            resultText.setText(formatResult(result));
        } else if (pendingFunction.equals("cos")) {
            result = Math.cos(Math.toRadians(number));
            resultText.setText(formatResult(result));
        } else if (pendingFunction.equals("tan")) {
            result = Math.tan(Math.toRadians(number));
            resultText.setText(formatResult(result));
        } else if (pendingFunction.equals("log")) {
            if (number <= 0) {
                resultText.setText("Invalid log");
                currentInput = "";
                pendingFunction = "";
                return;
            }
            result = Math.log10(number);
            resultText.setText(formatResult(result));
        } else if (pendingFunction.equals("√")) {
            if (number < 0) {
                resultText.setText("Invalid √");
                currentInput = "";
                pendingFunction = "";
                return;
            }
            result = Math.sqrt(number);
            resultText.setText(formatResult(result));
        }

        currentInput = formatResult(result);
        displayInput = currentInput;
        pendingFunction = "";
        isNewInput = true;
    }

    void calculateInstantPercent() {
        if (!currentInput.equals("")) {
            double number = Double.parseDouble(currentInput);
            showResult(number / 100);
            isNewInput = true;
        }
    }

    void changeSign() {
        if (!currentInput.equals("")) {
            double number = Double.parseDouble(currentInput) * -1;
            currentInput = formatResult(number);
            displayInput = currentInput;
            updateDisplay();
        }
    }

    void calculateSquare() {
        if (!currentInput.equals("")) {
            double number = Double.parseDouble(currentInput);
            showResult(number * number);
            isNewInput = true;
        }
    }

    void deleteLast() {
        if (!currentInput.equals("")) {
            currentInput = currentInput.substring(0, currentInput.length() - 1);

            if (!displayInput.equals("")) {
                displayInput = displayInput.substring(0, displayInput.length() - 1);
            }

            if (currentInput.equals("")) {
                if (fullExpression.equals("")) {
                    resultText.setText("0");
                } else {
                    resultText.setText(fullExpression);
                }
            } else {
                updateDisplay();
            }
        }
    }

    void clearAll() {
        currentInput = "";
        displayInput = "";
        fullExpression = "";
        runningResult = 0;
        operator = "";
        pendingFunction = "";
        hasRunningResult = false;
        resultText.setText("0");
        isNewInput = true;
    }

    void clearCalculationOnly() {
        currentInput = "";
        displayInput = "";
        fullExpression = "";
        runningResult = 0;
        operator = "";
        hasRunningResult = false;
        isNewInput = true;
    }

    void updateDisplay() {
        if (!pendingFunction.equals("")) {
            if (pendingFunction.equals("√")) {
                resultText.setText("√(" + displayInput);
            } else {
                resultText.setText(pendingFunction + "(" + displayInput);
            }
        } else if (!fullExpression.equals("")) {
            resultText.setText(fullExpression + " " + displayInput);
        } else {
            resultText.setText(displayInput);
        }
    }

    void showResult(double result) {
        resultText.setText(formatResult(result));
    }

    String formatResult(double result) {
        if (Math.abs(result) < 0.0000000001) {
            result = 0;
        }

        String formattedResult = String.format("%.10f", result);
        formattedResult = formattedResult.replaceAll("0+$", "").replaceAll("\\.$", "");

        return formattedResult;
    }
}