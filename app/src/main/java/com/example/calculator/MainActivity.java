package com.example.calculator;

import android.content.res.Configuration;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Stack;

public class MainActivity extends AppCompatActivity {

    private TextView display;
    private TextView themeLabel;
    private StringBuilder input = new StringBuilder();
    private static final String KEY_DISPLAY = "key_display";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        display = findViewById(R.id.display);
        themeLabel = findViewById(R.id.themeLabel);

        if (display != null && themeLabel != null) {
            if (savedInstanceState != null) {
                input = new StringBuilder(savedInstanceState.getString(KEY_DISPLAY, ""));
                display.setText(input.length() == 0 ? "0" : input.toString());
            }

            updateThemeLabel();

            int[] numberButtons = {
                    R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3,
                    R.id.btn4, R.id.btn5, R.id.btn6, R.id.btn7,
                    R.id.btn8, R.id.btn9, R.id.btnDot
            };

            for (int id : numberButtons) {
                Button b = findViewById(id);
                if (b != null) {
                    b.setOnClickListener(v -> {
                        input.append(((Button) v).getText().toString());
                        display.setText(input.toString());
                    });
                }
            }

            int[] opButtons = {
                    R.id.btnPlus, R.id.btnMinus, R.id.btnMultiply, R.id.btnDivide
            };

            for (int id : opButtons) {
                Button b = findViewById(id);
                if (b != null) {
                    b.setOnClickListener(v -> {
                        input.append(" ").append(((Button) v).getText().toString()).append(" ");
                        display.setText(input.toString());
                    });
                }
            }

            Button btnClear = findViewById(R.id.btnClear);
            if (btnClear != null) {
                btnClear.setOnClickListener(v -> {
                    input.setLength(0);
                    display.setText("0");
                });
            }

            Button btnEquals = findViewById(R.id.btnEquals);
            if (btnEquals != null) {
                btnEquals.setOnClickListener(v -> {
                    try {
                        String expr = input.toString();
                        if (!expr.isEmpty()) {
                            double result = evaluateExpression(expr);
                            input.setLength(0);
                            input.append(result);
                            display.setText(input.toString());
                        }
                    } catch (Exception e) {
                        display.setText("Error");
                        input.setLength(0);
                    }
                });
            }
        }
    }

    private void updateThemeLabel() {
        if (themeLabel != null) {
            boolean isDark = (getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
            themeLabel.setText(isDark ? R.string.theme_dark : R.string.theme_light);
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(KEY_DISPLAY, input.toString());
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        updateThemeLabel();
    }

    // Метод вычисления выражения
    private double evaluateExpression(String expr) {
        String[] tokens = expr.split(" ");
        Stack<Double> values = new Stack<>();
        Stack<String> ops = new Stack<>();

        for (String token : tokens) {
            if (token.isEmpty()) continue;

            if (isNumber(token)) {
                values.push(Double.parseDouble(token));
            } else if (isOperator(token)) {
                while (!ops.isEmpty() && hasPrecedence(token, ops.peek())) {
                    values.push(applyOp(ops.pop(), values.pop(), values.pop()));
                }
                ops.push(token);
            }
        }

        while (!ops.isEmpty()) {
            values.push(applyOp(ops.pop(), values.pop(), values.pop()));
        }

        return values.pop();
    }

    private boolean isNumber(String s) {
        try {
            Double.parseDouble(s);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private boolean isOperator(String s) {
        return s.equals("+") || s.equals("−") || s.equals("×") || s.equals("÷");
    }

    private boolean hasPrecedence(String op1, String op2) {
        if ((op1.equals("×") || op1.equals("÷")) && (op2.equals("+") || op2.equals("−"))) return false;
        else return true;
    }

    private double applyOp(String op, double b, double a) {
        switch (op) {
            case "+": return a + b;
            case "−": return a - b;
            case "×": return a * b;
            case "÷": return a / b;
        }
        return 0;
    }
}
