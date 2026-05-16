code = open("app/src/main/java/com/example/tool/tools/calculator/CalculatorActivity.java", encoding="utf-8", errors="ignore").read()

# Find the original class content up to setupButtonListeners closing brace
# Just rewrite the whole file cleanly
new_code = """package com.example.tool.tools.calculator;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.multitool.R;

public class CalculatorActivity extends AppCompatActivity {
    private TextView display, historyDisplay;
    private String currentInput = "";
    private String operator = "";
    private double firstOperand = 0;
    private boolean isNewCalculation = true;
    private double lastAnswer = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calculator);
        display = findViewById(R.id.display);
        historyDisplay = findViewById(R.id.historyDisplay);
        setupButtons();
    }

    private void setupButtons() {
        int[] numIds = {R.id.btn_0,R.id.btn_1,R.id.btn_2,R.id.btn_3,R.id.btn_4,
                        R.id.btn_5,R.id.btn_6,R.id.btn_7,R.id.btn_8,R.id.btn_9};
        for (int id : numIds) {
            View v = findViewById(id);
            if (v != null) v.setOnClickListener(view -> appendNumber(view.getTag().toString()));
        }
        bindOp(R.id.btn_add, "+");
        bindOp(R.id.btn_subtract, "-");
        bindOp(R.id.btn_multiply, "*");
        bindOp(R.id.btn_divide, "/");
        bindOp(R.id.btn_pow, "^");
        bind(R.id.btn_equals, () -> calculate());
        bind(R.id.btn_clear, () -> clear());
        bind(R.id.btn_clear_entry, () -> clearEntry());
        bind(R.id.btn_backspace, () -> backspace());
        bind(R.id.btn_dot, () -> appendDot());
        bind(R.id.btn_sign, () -> toggleSign());
        bind(R.id.btn_percent, () -> percent());
        bind(R.id.btn_pi, () -> setVal("3.14159265358979"));
        bind(R.id.btn_ans, () -> setVal(String.valueOf(lastAnswer)));
        bind(R.id.btn_open_paren, () -> appendNumber("("));
        bind(R.id.btn_close_paren, () -> appendNumber(")"));
        bind(R.id.btn_sin, () -> applyFunc("sin"));
        bind(R.id.btn_cos, () -> applyFunc("cos"));
        bind(R.id.btn_tan, () -> applyFunc("tan"));
        bind(R.id.btn_log, () -> applyFunc("log"));
        bind(R.id.btn_ln, () -> applyFunc("ln"));
        bind(R.id.btn_sqrt, () -> applyFunc("sqrt"));
        bind(R.id.btn_square, () -> applyFunc("sq"));
        bind(R.id.btn_inverse, () -> applyFunc("inv"));
        bind(R.id.btn_abs, () -> applyFunc("abs"));
        bind(R.id.btn_mc, () -> { lastAnswer = 0; });
        bind(R.id.btn_mr, () -> setVal(String.valueOf(lastAnswer)));
        bind(R.id.btn_ms, () -> { try { lastAnswer = Double.parseDouble(display.getText().toString()); } catch(Exception e){} });
        bind(R.id.btn_m_plus, () -> { try { lastAnswer += Double.parseDouble(display.getText().toString()); } catch(Exception e){} });
        bind(R.id.btn_m_minus, () -> { try { lastAnswer -= Double.parseDouble(display.getText().toString()); } catch(Exception e){} });
    }

    private void bind(int id, Runnable r) {
        View v = findViewById(id);
        if (v != null) v.setOnClickListener(view -> r.run());
    }

    private void bindOp(int id, String op) {
        View v = findViewById(id);
        if (v != null) v.setOnClickListener(view -> setOperation(op));
    }

    private void appendNumber(String num) {
        if (isNewCalculation) { currentInput = ""; isNewCalculation = false; }
        currentInput += num;
        display.setText(currentInput);
    }

    private void appendDot() {
        if (!currentInput.contains(".")) { currentInput += "."; display.setText(currentInput); }
    }

    private void setOperation(String op) {
        try { firstOperand = Double.parseDouble(display.getText().toString()); } catch(Exception e){}
        operator = op;
        historyDisplay.setText(display.getText() + " " + op);
        isNewCalculation = true;
        currentInput = "";
    }

    private void calculate() {
        try {
            double second = Double.parseDouble(display.getText().toString());
            double result;
            switch (operator) {
                case "+": result = firstOperand + second; break;
                case "-": result = firstOperand - second; break;
                case "*": result = firstOperand * second; break;
                case "/": result = second != 0 ? firstOperand / second : Double.NaN; break;
                case "^": result = Math.pow(firstOperand, second); break;
                default: return;
            }
            lastAnswer = result;
            historyDisplay.setText(firstOperand + " " + operator + " " + second + " =");
            display.setText(formatResult(result));
            isNewCalculation = true;
            currentInput = "";
        } catch (Exception e) { display.setText("Error"); }
    }

    private void applyFunc(String func) {
        try {
            double val = Double.parseDouble(display.getText().toString());
            double result;
            switch (func) {
                case "sin": result = Math.sin(Math.toRadians(val)); break;
                case "cos": result = Math.cos(Math.toRadians(val)); break;
                case "tan": result = Math.tan(Math.toRadians(val)); break;
                case "log": result = Math.log10(val); break;
                case "ln":  result = Math.log(val); break;
                case "sqrt": result = Math.sqrt(val); break;
                case "sq":  result = val * val; break;
                case "inv": result = 1.0 / val; break;
                case "abs": result = Math.abs(val); break;
                default: return;
            }
            lastAnswer = result;
            display.setText(formatResult(result));
            isNewCalculation = true;
            currentInput = "";
        } catch (Exception e) { display.setText("Error"); }
    }

    private void clear() { currentInput = ""; operator = ""; firstOperand = 0; display.setText("0"); historyDisplay.setText(""); isNewCalculation = true; }
    private void clearEntry() { currentInput = ""; display.setText("0"); isNewCalculation = true; }
    private void backspace() { if (currentInput.length() > 0) { currentInput = currentInput.substring(0, currentInput.length()-1); display.setText(currentInput.isEmpty() ? "0" : currentInput); } }
    private void toggleSign() { try { double v = -Double.parseDouble(display.getText().toString()); display.setText(formatResult(v)); currentInput = display.getText().toString(); } catch(Exception e){} }
    private void percent() { try { double v = Double.parseDouble(display.getText().toString()) / 100; display.setText(formatResult(v)); currentInput = display.getText().toString(); } catch(Exception e){} }
    private void setVal(String v) { display.setText(v); currentInput = v; isNewCalculation = false; }
    private String formatResult(double v) { if (v == (long)v) return String.valueOf((long)v); return String.valueOf(v); }
}
"""
with open("app/src/main/java/com/example/tool/tools/calculator/CalculatorActivity.java", "w", encoding="utf-8") as f:
    f.write(new_code)
print("Done")
