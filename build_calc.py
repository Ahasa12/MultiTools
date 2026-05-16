import os

def write(path, content):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        f.write(content)

# Calculator Layout
write("app/src/main/res/layout/activity_calculator.xml", """<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:background="#1a1a2e">

    <androidx.appcompat.widget.Toolbar
        android:id="@+id/toolbar"
        android:layout_width="match_parent"
        android:layout_height="?attr/actionBarSize"
        android:background="#16213E"
        xmlns:app="http://schemas.android.com/apk/res-auto"
        app:titleTextColor="#FFFFFF"
        app:title="fx-991ES PLUS"/>

    <!-- Display -->
    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:background="#0a3d62"
        android:padding="8dp">

        <TextView
            android:id="@+id/txtMode"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text="COMP  DEG  NORM1"
            android:textColor="#aaaaaa"
            android:textSize="10sp"
            android:fontFamily="monospace"/>

        <TextView
            android:id="@+id/historyDisplay"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text=""
            android:textColor="#888888"
            android:textSize="14sp"
            android:gravity="end"
            android:fontFamily="monospace"
            android:minHeight="20dp"/>

        <TextView
            android:id="@+id/display"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text="0"
            android:textColor="#00ff88"
            android:textSize="32sp"
            android:gravity="end"
            android:fontFamily="monospace"
            android:minHeight="50dp"/>

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="horizontal">
            <TextView
                android:id="@+id/txtCursorPos"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:textColor="#666666"
                android:textSize="10sp"
                android:fontFamily="monospace"/>
            <TextView
                android:id="@+id/txtMemory"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:textColor="#aaaaaa"
                android:textSize="10sp"
                android:fontFamily="monospace"/>
        </LinearLayout>
    </LinearLayout>

    <!-- Scrollable buttons -->
    <ScrollView
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:padding="2dp">

            <!-- Row 1: Mode/Function keys -->
            <LinearLayout android:layout_width="match_parent" android:layout_height="40dp" android:orientation="horizontal">
                <Button android:id="@+id/btnShift" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="SHIFT" android:textSize="8sp" android:backgroundTint="#e4a11b" android:textColor="#000000" android:layout_margin="1dp"/>
                <Button android:id="@+id/btnAlpha" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="ALPHA" android:textSize="8sp" android:backgroundTint="#c62a2a" android:textColor="#ffffff" android:layout_margin="1dp"/>
                <Button android:id="@+id/btnMode" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="MODE" android:textSize="8sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
                <Button android:id="@+id/btnCalc" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="CALC" android:textSize="8sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
                <Button android:id="@+id/btnOn" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="ON/C" android:textSize="8sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
            </LinearLayout>

            <!-- Row 2: Advanced functions -->
            <LinearLayout android:layout_width="match_parent" android:layout_height="40dp" android:orientation="horizontal">
                <Button android:id="@+id/btnIntegral" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="Int" android:textSize="8sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
                <Button android:id="@+id/btnDerivative" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="d/dx" android:textSize="8sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
                <Button android:id="@+id/btnSolve" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="SOLVE" android:textSize="8sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
                <Button android:id="@+id/btnMatrix" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="MAT" android:textSize="8sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
                <Button android:id="@+id/btnStat" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="STAT" android:textSize="8sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
            </LinearLayout>

            <!-- Row 3: Trig -->
            <LinearLayout android:layout_width="match_parent" android:layout_height="44dp" android:orientation="horizontal">
                <Button android:id="@+id/btnSin" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="sin" android:textSize="10sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
                <Button android:id="@+id/btnCos" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="cos" android:textSize="10sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
                <Button android:id="@+id/btnTan" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="tan" android:textSize="10sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
                <Button android:id="@+id/btnLog" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="log" android:textSize="10sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
                <Button android:id="@+id/btnLn" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="ln" android:textSize="10sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
            </LinearLayout>

            <!-- Row 4: Powers -->
            <LinearLayout android:layout_width="match_parent" android:layout_height="44dp" android:orientation="horizontal">
                <Button android:id="@+id/btnPow" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="x^y" android:textSize="10sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
                <Button android:id="@+id/btnSqrt" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="sqrt" android:textSize="10sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
                <Button android:id="@+id/btnSquare" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="x2" android:textSize="10sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
                <Button android:id="@+id/btnInverse" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="x-1" android:textSize="10sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
                <Button android:id="@+id/btnAbs" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="|x|" android:textSize="10sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
            </LinearLayout>

            <!-- Row 5: Brackets/percent -->
            <LinearLayout android:layout_width="match_parent" android:layout_height="44dp" android:orientation="horizontal">
                <Button android:id="@+id/btnOpenParen" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="(" android:textSize="14sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
                <Button android:id="@+id/btnCloseParen" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text=")" android:textSize="14sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
                <Button android:id="@+id/btnFraction" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="a/b" android:textSize="10sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
                <Button android:id="@+id/btnPercent" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="%" android:textSize="14sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
                <Button android:id="@+id/btnBackspace" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="DEL" android:textSize="10sp" android:backgroundTint="#8b0000" android:textColor="#ffffff" android:layout_margin="1dp"/>
            </LinearLayout>

            <!-- Row 6: Memory -->
            <LinearLayout android:layout_width="match_parent" android:layout_height="44dp" android:orientation="horizontal">
                <Button android:id="@+id/btnMPlus" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="M+" android:textSize="10sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
                <Button android:id="@+id/btnMMinus" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="M-" android:textSize="10sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
                <Button android:id="@+id/btnMR" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="MR" android:textSize="10sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
                <Button android:id="@+id/btnMC" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="MC" android:textSize="10sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
                <Button android:id="@+id/btnClearEntry" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="AC" android:textSize="10sp" android:backgroundTint="#8b0000" android:textColor="#ffffff" android:layout_margin="1dp"/>
            </LinearLayout>

            <!-- Row 7: 7 8 9 / -->
            <LinearLayout android:layout_width="match_parent" android:layout_height="52dp" android:orientation="horizontal">
                <Button android:id="@+id/btn7" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="7" android:textSize="18sp" android:backgroundTint="#16213e" android:textColor="#ffffff" android:layout_margin="1dp" android:tag="7"/>
                <Button android:id="@+id/btn8" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="8" android:textSize="18sp" android:backgroundTint="#16213e" android:textColor="#ffffff" android:layout_margin="1dp" android:tag="8"/>
                <Button android:id="@+id/btn9" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="9" android:textSize="18sp" android:backgroundTint="#16213e" android:textColor="#ffffff" android:layout_margin="1dp" android:tag="9"/>
                <Button android:id="@+id/btnDivide" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="/" android:textSize="18sp" android:backgroundTint="#e4a11b" android:textColor="#000000" android:layout_margin="1dp"/>
                <Button android:id="@+id/btnPi" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="pi" android:textSize="14sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
            </LinearLayout>

            <!-- Row 8: 4 5 6 * -->
            <LinearLayout android:layout_width="match_parent" android:layout_height="52dp" android:orientation="horizontal">
                <Button android:id="@+id/btn4" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="4" android:textSize="18sp" android:backgroundTint="#16213e" android:textColor="#ffffff" android:layout_margin="1dp" android:tag="4"/>
                <Button android:id="@+id/btn5" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="5" android:textSize="18sp" android:backgroundTint="#16213e" android:textColor="#ffffff" android:layout_margin="1dp" android:tag="5"/>
                <Button android:id="@+id/btn6" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="6" android:textSize="18sp" android:backgroundTint="#16213e" android:textColor="#ffffff" android:layout_margin="1dp" android:tag="6"/>
                <Button android:id="@+id/btnMultiply" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="x" android:textSize="18sp" android:backgroundTint="#e4a11b" android:textColor="#000000" android:layout_margin="1dp"/>
                <Button android:id="@+id/btnE" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="EXP" android:textSize="10sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
            </LinearLayout>

            <!-- Row 9: 1 2 3 - -->
            <LinearLayout android:layout_width="match_parent" android:layout_height="52dp" android:orientation="horizontal">
                <Button android:id="@+id/btn1" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="1" android:textSize="18sp" android:backgroundTint="#16213e" android:textColor="#ffffff" android:layout_margin="1dp" android:tag="1"/>
                <Button android:id="@+id/btn2" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="2" android:textSize="18sp" android:backgroundTint="#16213e" android:textColor="#ffffff" android:layout_margin="1dp" android:tag="2"/>
                <Button android:id="@+id/btn3" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="3" android:textSize="18sp" android:backgroundTint="#16213e" android:textColor="#ffffff" android:layout_margin="1dp" android:tag="3"/>
                <Button android:id="@+id/btnSubtract" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="-" android:textSize="18sp" android:backgroundTint="#e4a11b" android:textColor="#000000" android:layout_margin="1dp"/>
                <Button android:id="@+id/btnSign" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="+/-" android:textSize="12sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
            </LinearLayout>

            <!-- Row 10: 0 . Ans = + -->
            <LinearLayout android:layout_width="match_parent" android:layout_height="56dp" android:orientation="horizontal">
                <Button android:id="@+id/btn0" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="0" android:textSize="18sp" android:backgroundTint="#16213e" android:textColor="#ffffff" android:layout_margin="1dp" android:tag="0"/>
                <Button android:id="@+id/btnDot" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="." android:textSize="18sp" android:backgroundTint="#16213e" android:textColor="#ffffff" android:layout_margin="1dp" android:tag="."/>
                <Button android:id="@+id/btnAns" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="ANS" android:textSize="11sp" android:backgroundTint="#2d4a7a" android:textColor="#ffffff" android:layout_margin="1dp"/>
                <Button android:id="@+id/btnEquals" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="=" android:textSize="20sp" android:backgroundTint="#c62a2a" android:textColor="#ffffff" android:layout_margin="1dp"/>
                <Button android:id="@+id/btnAdd" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:text="+" android:textSize="18sp" android:backgroundTint="#e4a11b" android:textColor="#000000" android:layout_margin="1dp"/>
            </LinearLayout>

        </LinearLayout>
    </ScrollView>
</LinearLayout>
""")

# Full CalculatorActivity
write("app/src/main/java/com/example/tool/tools/calculator/CalculatorActivity.java", """package com.example.tool.tools.calculator;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.multitool.R;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Stack;

public class CalculatorActivity extends AppCompatActivity {

    private TextView display, historyDisplay, txtMode, txtMemory;
    private String currentInput = "";
    private String lastResult = "0";
    private double memory = 0;
    private double lastAnswer = 0;
    private List<String> history = new ArrayList<>();
    private int historyIndex = -1;
    private Map<String, Double> variables = new HashMap<>();
    private boolean isNewCalculation = true;
    private Stack<String> screenStack = new Stack<>();
    private String currentMode = "COMP";
    private boolean isDegree = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calculator);
        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                getSupportActionBar().setHomeButtonEnabled(true);
            }
        }
        initDisplays();
        setupButtons();
        updateModeDisplay();
    }

    private void initDisplays() {
        display = findViewById(R.id.display);
        historyDisplay = findViewById(R.id.historyDisplay);
        txtMode = findViewById(R.id.txtMode);
        txtMemory = findViewById(R.id.txtMemory);
        variables.put("pi", Math.PI);
        variables.put("e", Math.E);
    }

    private void setupButtons() {
        // Number buttons
        int[] numIds = {R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
                        R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9};
        for (int id : numIds) {
            View v = findViewById(id);
            if (v != null) v.setOnClickListener(view -> appendInput(view.getTag().toString()));
        }
        bind(R.id.btnAdd, () -> appendInput("+"));
        bind(R.id.btnSubtract, () -> appendInput("-"));
        bind(R.id.btnMultiply, () -> appendInput("*"));
        bind(R.id.btnDivide, () -> appendInput("/"));
        bind(R.id.btnDot, () -> appendDot());
        bind(R.id.btnEquals, () -> calculate());
        bind(R.id.btnClearEntry, () -> clearAll());
        bind(R.id.btnBackspace, () -> backspace());
        bind(R.id.btnPercent, () -> percent());
        bind(R.id.btnSign, () -> toggleSign());
        bind(R.id.btnOpenParen, () -> appendInput("("));
        bind(R.id.btnCloseParen, () -> appendInput(")"));
        bind(R.id.btnAns, () -> appendInput(String.valueOf(lastAnswer)));
        bind(R.id.btnPi, () -> appendInput("3.14159265358979"));
        bind(R.id.btnE, () -> appendInput("*10^"));
        bind(R.id.btnPow, () -> appendInput("^"));
        bind(R.id.btnSqrt, () -> applyFunc("sqrt"));
        bind(R.id.btnSquare, () -> appendInput("^2"));
        bind(R.id.btnInverse, () -> applyFunc("inv"));
        bind(R.id.btnAbs, () -> applyFunc("abs"));
        bind(R.id.btnSin, () -> applyFunc("sin"));
        bind(R.id.btnCos, () -> applyFunc("cos"));
        bind(R.id.btnTan, () -> applyFunc("tan"));
        bind(R.id.btnLog, () -> applyFunc("log"));
        bind(R.id.btnLn, () -> applyFunc("ln"));
        bind(R.id.btnMPlus, () -> memoryAdd());
        bind(R.id.btnMMinus, () -> memorySubtract());
        bind(R.id.btnMR, () -> memoryRecall());
        bind(R.id.btnMC, () -> memoryClear());
        bind(R.id.btnFraction, () -> showFractionDialog());
        bind(R.id.btnShift, () -> showShiftMenu());
        bind(R.id.btnAlpha, () -> showAlphaMenu());
        bind(R.id.btnMode, () -> showModeMenu());
        bind(R.id.btnCalc, () -> showCalcMenu());
        bind(R.id.btnOn, () -> clearAll());
        bind(R.id.btnIntegral, () -> showIntegralDialog());
        bind(R.id.btnDerivative, () -> showDerivativeDialog());
        bind(R.id.btnSolve, () -> showSolveDialog());
        bind(R.id.btnMatrix, () -> showMatrixDialog());
        bind(R.id.btnStat, () -> showStatDialog());
    }

    private void bind(int id, Runnable r) {
        View v = findViewById(id);
        if (v != null) v.setOnClickListener(view -> r.run());
    }

    private void appendInput(String s) {
        if (isNewCalculation && !s.equals("+") && !s.equals("-") && !s.equals("*") && !s.equals("/")) {
            currentInput = ""; isNewCalculation = false;
        } else if (isNewCalculation) {
            currentInput = String.valueOf(lastAnswer); isNewCalculation = false;
        }
        currentInput += s;
        updateDisplay();
    }

    private void appendDot() {
        String[] parts = currentInput.split("[+\\-*/^(]");
        String last = parts.length > 0 ? parts[parts.length-1] : "";
        if (!last.contains(".")) appendInput(".");
    }

    private void updateDisplay() {
        if (display != null) display.setText(currentInput.isEmpty() ? "0" : currentInput);
    }

    private void updateModeDisplay() {
        if (txtMode != null) txtMode.setText(currentMode + "  " + (isDegree ? "DEG" : "RAD") + "  NORM1");
        if (txtMemory != null) txtMemory.setText(memory != 0 ? "M=" + formatResult(memory) : "");
    }

    private void calculate() {
        if (currentInput.isEmpty()) return;
        try {
            double result = evaluate(currentInput);
            if (Double.isNaN(result)) { showError("Math ERROR"); return; }
            if (Double.isInfinite(result)) { showError("Math ERROR (div/0)"); return; }
            history.add(0, currentInput + " = " + formatResult(result));
            if (history.size() > 20) history.remove(history.size()-1);
            historyIndex = -1;
            if (historyDisplay != null) historyDisplay.setText(currentInput + " =");
            lastAnswer = result;
            currentInput = formatResult(result);
            isNewCalculation = true;
            updateDisplay();
        } catch (Exception e) {
            showError("Syntax ERROR");
        }
    }

    private double evaluate(String expr) {
        // Preprocess: replace functions
        expr = expr.trim();
        expr = expr.replace("pi", String.valueOf(Math.PI));
        expr = expr.replace("e", String.valueOf(Math.E));
        // Handle multi-statement (colon separator)
        if (expr.contains(":")) {
            String[] parts = expr.split(":");
            double last = 0;
            for (String part : parts) last = evaluate(part.trim());
            return last;
        }
        return new ExpressionEvaluator(isDegree).eval(expr);
    }

    private void applyFunc(String func) {
        if (currentInput.isEmpty() || isNewCalculation) {
            currentInput = isNewCalculation ? String.valueOf(lastAnswer) : "0";
            isNewCalculation = false;
        }
        try {
            double val = Double.parseDouble(currentInput);
            double result;
            switch (func) {
                case "sin": result = isDegree ? Math.sin(Math.toRadians(val)) : Math.sin(val); break;
                case "cos": result = isDegree ? Math.cos(Math.toRadians(val)) : Math.cos(val); break;
                case "tan": result = isDegree ? Math.tan(Math.toRadians(val)) : Math.tan(val); break;
                case "log": if (val <= 0) { showError("Math ERROR"); return; } result = Math.log10(val); break;
                case "ln": if (val <= 0) { showError("Math ERROR"); return; } result = Math.log(val); break;
                case "sqrt": if (val < 0) { showError("Math ERROR"); return; } result = Math.sqrt(val); break;
                case "inv": if (val == 0) { showError("Math ERROR"); return; } result = 1.0/val; break;
                case "abs": result = Math.abs(val); break;
                default: return;
            }
            if (historyDisplay != null) historyDisplay.setText(func + "(" + currentInput + ") =");
            history.add(0, func + "(" + currentInput + ") = " + formatResult(result));
            lastAnswer = result;
            currentInput = formatResult(result);
            isNewCalculation = true;
            updateDisplay();
        } catch (NumberFormatException e) {
            // wrap current expression
            currentInput = func + "(" + currentInput + ")";
            updateDisplay();
        }
    }

    private void clearAll() {
        currentInput = ""; isNewCalculation = false;
        if (historyDisplay != null) historyDisplay.setText("");
        updateDisplay();
    }

    private void backspace() {
        // BACK button: go to previous screen state first
        if (!screenStack.isEmpty()) {
            String prevState = screenStack.pop();
            currentInput = prevState;
            updateDisplay();
            return;
        }
        if (!currentInput.isEmpty()) {
            currentInput = currentInput.substring(0, currentInput.length()-1);
            updateDisplay();
        }
    }

    private void percent() {
        try {
            double val = Double.parseDouble(currentInput) / 100.0;
            currentInput = formatResult(val); isNewCalculation = true; updateDisplay();
        } catch (Exception e) {}
    }

    private void toggleSign() {
        try {
            double val = -Double.parseDouble(currentInput);
            currentInput = formatResult(val); updateDisplay();
        } catch (Exception e) {
            if (currentInput.startsWith("-")) currentInput = currentInput.substring(1);
            else currentInput = "-" + currentInput;
            updateDisplay();
        }
    }

    private void memoryAdd() { memory += lastAnswer; updateModeDisplay(); Toast.makeText(this, "M+ = "+formatResult(memory), Toast.LENGTH_SHORT).show(); }
    private void memorySubtract() { memory -= lastAnswer; updateModeDisplay(); Toast.makeText(this, "M- = "+formatResult(memory), Toast.LENGTH_SHORT).show(); }
    private void memoryRecall() { screenStack.push(currentInput); currentInput = formatResult(memory); isNewCalculation = true; updateDisplay(); }
    private void memoryClear() { memory = 0; updateModeDisplay(); Toast.makeText(this, "Memory cleared", Toast.LENGTH_SHORT).show(); }

    private void showFractionDialog() {
        EditText num = new EditText(this); num.setHint("Numerator"); num.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL|android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);
        EditText den = new EditText(this); den.setHint("Denominator"); den.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        android.widget.LinearLayout ll = new android.widget.LinearLayout(this);
        ll.setOrientation(android.widget.LinearLayout.VERTICAL); ll.setPadding(32,16,32,8); ll.addView(num); ll.addView(den);
        new AlertDialog.Builder(this).setTitle("Enter Fraction").setView(ll)
            .setPositiveButton("Calculate", (d,w) -> {
                try {
                    double n = Double.parseDouble(num.getText().toString());
                    double de = Double.parseDouble(den.getText().toString());
                    if (de == 0) { showError("Math ERROR"); return; }
                    double result = n/de;
                    String frac = simplifyFraction((long)n, (long)de);
                    currentInput = frac.isEmpty() ? formatResult(result) : frac;
                    lastAnswer = result; isNewCalculation = true; updateDisplay();
                    if (historyDisplay != null) historyDisplay.setText(num.getText()+"/"+den.getText()+" = "+frac);
                } catch (Exception e) { showError("Syntax ERROR"); }
            }).setNegativeButton("Cancel", null).show();
    }

    private String simplifyFraction(long num, long den) {
        if (den == 0) return "";
        long g = gcd(Math.abs(num), Math.abs(den));
        long n = num/g, d = den/g;
        if (d == 1) return String.valueOf(n);
        return n + "/" + d;
    }

    private long gcd(long a, long b) { return b == 0 ? a : gcd(b, a%b); }

    private void showShiftMenu() {
        String[] opts = {"sin-1 (asin)", "cos-1 (acos)", "tan-1 (atan)", "10^x", "e^x", "x! (factorial)", "nPr (permutation)", "nCr (combination)", "Degree-Radian Toggle"};
        new AlertDialog.Builder(this).setTitle("SHIFT Functions").setItems(opts, (d,w) -> {
            try {
                double val = currentInput.isEmpty() ? lastAnswer : Double.parseDouble(currentInput);
                switch(w) {
                    case 0: { double r=Math.asin(val); currentInput=formatResult(isDegree?Math.toDegrees(r):r); break; }
                    case 1: { double r=Math.acos(val); currentInput=formatResult(isDegree?Math.toDegrees(r):r); break; }
                    case 2: { double r=Math.atan(val); currentInput=formatResult(isDegree?Math.toDegrees(r):r); break; }
                    case 3: { currentInput=formatResult(Math.pow(10,val)); break; }
                    case 4: { currentInput=formatResult(Math.exp(val)); break; }
                    case 5: { if(val<0||val>20){showError("Math ERROR");return;} currentInput=formatResult(factorial((int)val)); break; }
                    case 6: showPermCombDialog(true); return;
                    case 7: showPermCombDialog(false); return;
                    case 8: isDegree=!isDegree; updateModeDisplay(); Toast.makeText(this,(isDegree?"DEG":"RAD")+" mode",Toast.LENGTH_SHORT).show(); return;
                }
                lastAnswer=Double.parseDouble(currentInput); isNewCalculation=true; updateDisplay();
            } catch(Exception e){ showError("Math ERROR"); }
        }).show();
    }

    private void showPermCombDialog(boolean isPerm) {
        EditText n=new EditText(this); n.setHint("n"); n.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        EditText r=new EditText(this); r.setHint("r"); r.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        android.widget.LinearLayout ll=new android.widget.LinearLayout(this);
        ll.setOrientation(android.widget.LinearLayout.VERTICAL); ll.setPadding(32,16,32,8); ll.addView(n); ll.addView(r);
        new AlertDialog.Builder(this).setTitle(isPerm?"Permutation nPr":"Combination nCr").setView(ll)
            .setPositiveButton("Calculate",(d,w)->{
                try {
                    int nv=Integer.parseInt(n.getText().toString()), rv=Integer.parseInt(r.getText().toString());
                    double result=isPerm?permutation(nv,rv):combination(nv,rv);
                    currentInput=formatResult(result); lastAnswer=result; isNewCalculation=true; updateDisplay();
                } catch(Exception e){showError("Math ERROR");}
            }).setNegativeButton("Cancel",null).show();
    }

    private double factorial(int n) { if(n<=1)return 1; return n*factorial(n-1); }
    private double permutation(int n,int r) { if(r>n)return 0; return factorial(n)/factorial(n-r); }
    private double combination(int n,int r) { if(r>n)return 0; return factorial(n)/(factorial(r)*factorial(n-r)); }

    private void showAlphaMenu() {
        String[] vars = {"A","B","C","X","Y","M"};
        double[] vals = new double[vars.length];
        for(int i=0;i<vars.length;i++) vals[i]=variables.getOrDefault(vars[i],0.0);
        String[] items=new String[vars.length*2+1];
        for(int i=0;i<vars.length;i++) items[i]="Store to "+vars[i]+" (currently "+formatResult(vals[i])+")";
        for(int i=0;i<vars.length;i++) items[vars.length+i]="Recall "+vars[i]+" = "+formatResult(vals[i]);
        items[vars.length*2]="Clear All Variables";
        new AlertDialog.Builder(this).setTitle("Variable Memory").setItems(items,(d,w)->{
            if(w<vars.length){ variables.put(vars[w],lastAnswer); Toast.makeText(this,vars[w]+"="+formatResult(lastAnswer),Toast.LENGTH_SHORT).show(); }
            else if(w<vars.length*2){ screenStack.push(currentInput); currentInput=formatResult(vals[w-vars.length]); isNewCalculation=true; updateDisplay(); }
            else { variables.clear(); variables.put("pi",Math.PI); variables.put("e",Math.E); Toast.makeText(this,"Variables cleared",Toast.LENGTH_SHORT).show(); }
        }).show();
    }

    private void showModeMenu() {
        String[] modes={"COMP (Standard)","STAT (Statistics)","TABLE (Function Table)","BASE-N (Number Base)","EQN (Equation Solver)"};
        new AlertDialog.Builder(this).setTitle("Calculator Mode").setItems(modes,(d,w)->{
            switch(w){
                case 0: currentMode="COMP"; break;
                case 1: currentMode="STAT"; showStatDialog(); return;
                case 2: currentMode="TABLE"; showTableDialog(); return;
                case 3: currentMode="BASE-N"; showBaseNDialog(); return;
                case 4: currentMode="EQN"; showSolveDialog(); return;
            }
            updateModeDisplay(); Toast.makeText(this,modes[w]+" mode",Toast.LENGTH_SHORT).show();
        }).show();
    }

    private void showCalcMenu() {
        String[] opts={"View History","Clear History","Scientific Constants","Unit Converter","Complex Number","Replay Last"};
        new AlertDialog.Builder(this).setTitle("CALC Menu").setItems(opts,(d,w)->{
            switch(w){
                case 0: showHistory(); break;
                case 1: history.clear(); Toast.makeText(this,"History cleared",Toast.LENGTH_SHORT).show(); break;
                case 2: showConstants(); break;
                case 3: showUnitConverter(); break;
                case 4: showComplexDialog(); break;
                case 5: replayLast(); break;
            }
        }).show();
    }

    private void showHistory() {
        if(history.isEmpty()){Toast.makeText(this,"No history",Toast.LENGTH_SHORT).show();return;}
        String[] items=history.toArray(new String[0]);
        new AlertDialog.Builder(this).setTitle("Calculation History").setItems(items,(d,w)->{
            String entry=items[w];
            String expr=entry.split("=")[0].trim();
            screenStack.push(currentInput); currentInput=expr; isNewCalculation=false; updateDisplay();
        }).show();
    }

    private void showConstants() {
        String[] names={"Speed of light (c)","Planck constant (h)","Electron charge (e)","Avogadro (Na)","Boltzmann (k)","Gravity (g)","Pi","Euler (e)"};
        double[] vals={299792458,6.626e-34,1.602e-19,6.022e23,1.381e-23,9.80665,Math.PI,Math.E};
        new AlertDialog.Builder(this).setTitle("Scientific Constants").setItems(names,(d,w)->{
            screenStack.push(currentInput); currentInput=String.valueOf(vals[w]); isNewCalculation=true; updateDisplay();
        }).show();
    }

    private void showUnitConverter() {
        String[] cats={"Length","Mass","Temperature","Area","Volume","Speed"};
        new AlertDialog.Builder(this).setTitle("Unit Converter").setItems(cats,(d,w)->{
            showUnitConversion(w);
        }).show();
    }

    private void showUnitConversion(int cat) {
        String[][] units={
            {"m","km","cm","mm","inch","foot","mile"},
            {"kg","g","lb","oz","ton"},
            {"C to F","F to C","C to K","K to C"},
            {"m2","km2","cm2","ft2","acre"},
            {"L","mL","m3","gallon","cup"},
            {"m/s","km/h","mph","knot"}
        };
        try {
            final double val=Double.parseDouble(currentInput);
            new AlertDialog.Builder(this).setTitle("Convert "+val+" from?").setItems(units[cat],(d,w)->{
                new AlertDialog.Builder(this).setTitle("Convert to?").setItems(units[cat],(d2,w2)->{
                    double result=convertUnit(cat,val,w,w2);
                    currentInput=formatResult(result); lastAnswer=result; isNewCalculation=true; updateDisplay();
                    Toast.makeText(this,val+" "+units[cat][w]+" = "+formatResult(result)+" "+units[cat][w2],Toast.LENGTH_LONG).show();
                }).show();
            }).show();
        } catch(Exception e){Toast.makeText(this,"Enter a value first",Toast.LENGTH_SHORT).show();}
    }

    private double convertUnit(int cat, double val, int from, int to) {
        // Convert to base unit then to target
        double[][] toBase={{1,1000,0.01,0.001,0.0254,0.3048,1609.34},
                           {1,0.001,0.453592,0.0283495,1000},
                           {1,1,1,1},{1,1e-6,1e-4,0.092903,4046.86},
                           {1,0.001,1000,3.78541,0.236588},{1,1/3.6,0.44704,0.514444}};
        if(cat==2) { // Temperature special
            double c=from==0?val:from==1?(val-32)*5/9:from==2?val-273.15:val;
            return to==0?c:to==1?c*9/5+32:to==2?c+273.15:c;
        }
        if(cat<toBase.length&&from<toBase[cat].length&&to<toBase[cat].length)
            return val*toBase[cat][from]/toBase[cat][to];
        return val;
    }

    private void showComplexDialog() {
        EditText r=new EditText(this); r.setHint("Real part (a)"); r.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL|android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);
        EditText im=new EditText(this); im.setHint("Imaginary part (b)"); im.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL|android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);
        android.widget.LinearLayout ll=new android.widget.LinearLayout(this);
        ll.setOrientation(android.widget.LinearLayout.VERTICAL); ll.setPadding(32,16,32,8); ll.addView(r); ll.addView(im);
        new AlertDialog.Builder(this).setTitle("Complex Number a+bi").setView(ll)
            .setPositiveButton("Calculate",(d,w)->{
                try {
                    double a=Double.parseDouble(r.getText().toString()), b=Double.parseDouble(im.getText().toString());
                    double mod=Math.sqrt(a*a+b*b);
                    double arg=Math.atan2(b,a);
                    String result="a+bi = "+a+(b>=0?"+":"")+b+"i\n|z| = "+formatResult(mod)+"\narg(z) = "+formatResult(isDegree?Math.toDegrees(arg):arg)+(isDegree?" deg":" rad");
                    new AlertDialog.Builder(this).setTitle("Complex Result").setMessage(result).setPositiveButton("OK",null).show();
                    lastAnswer=mod; currentInput=formatResult(mod); isNewCalculation=true; updateDisplay();
                } catch(Exception e){showError("Syntax ERROR");}
            }).setNegativeButton("Cancel",null).show();
    }

    private void replayLast() {
        if(history.isEmpty()){Toast.makeText(this,"No history to replay",Toast.LENGTH_SHORT).show();return;}
        String last=history.get(0);
        String expr=last.split("=")[0].trim();
        screenStack.push(currentInput); currentInput=expr; isNewCalculation=false; updateDisplay();
        Toast.makeText(this,"Replaying: "+expr,Toast.LENGTH_SHORT).show();
    }

    private void showIntegralDialog() {
        android.widget.LinearLayout ll=new android.widget.LinearLayout(this);
        ll.setOrientation(android.widget.LinearLayout.VERTICAL); ll.setPadding(32,16,32,8);
        EditText expr=new EditText(this); expr.setHint("Expression (e.g. x^2)");
        EditText lower=new EditText(this); lower.setHint("Lower bound (a)"); lower.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL|android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);
        EditText upper=new EditText(this); upper.setHint("Upper bound (b)"); upper.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL|android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);
        ll.addView(expr); ll.addView(lower); ll.addView(upper);
        new AlertDialog.Builder(this).setTitle("Definite Integral").setView(ll)
            .setPositiveButton("Calculate",(d,w)->{
                try {
                    double a=Double.parseDouble(lower.getText().toString()), b=Double.parseDouble(upper.getText().toString());
                    String ex=expr.getText().toString().replace("x","");
                    // Numerical integration using Simpson's rule
                    double result=simpsonIntegral(expr.getText().toString(), a, b, 1000);
                    String msg="Integral of "+expr.getText()+"\nfrom "+a+" to "+b+"\n= "+formatResult(result);
                    new AlertDialog.Builder(this).setTitle("Integral Result").setMessage(msg).setPositiveButton("OK",null).show();
                    lastAnswer=result; currentInput=formatResult(result); isNewCalculation=true; updateDisplay();
                } catch(Exception e){showError("Syntax ERROR");}
            }).setNegativeButton("Cancel",null).show();
    }

    private double simpsonIntegral(String expr, double a, double b, int n) {
        if(n%2!=0) n++;
        double h=(b-a)/n, sum=evalAtX(expr,a)+evalAtX(expr,b);
        for(int i=1;i<n;i++) sum+=(i%2==0?2:4)*evalAtX(expr,a+i*h);
        return sum*h/3;
    }

    private double evalAtX(String expr, double x) {
        String e=expr.replace("x",String.valueOf(x));
        try { return new ExpressionEvaluator(isDegree).eval(e); } catch(Exception ex){ return 0; }
    }

    private void showDerivativeDialog() {
        EditText expr=new EditText(this); expr.setHint("Expression (e.g. x^2)");
        EditText at=new EditText(this); at.setHint("At x ="); at.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL|android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);
        android.widget.LinearLayout ll=new android.widget.LinearLayout(this);
        ll.setOrientation(android.widget.LinearLayout.VERTICAL); ll.setPadding(32,16,32,8); ll.addView(expr); ll.addView(at);
        new AlertDialog.Builder(this).setTitle("Numerical Derivative d/dx").setView(ll)
            .setPositiveButton("Calculate",(d,w)->{
                try {
                    double x=Double.parseDouble(at.getText().toString());
                    double h=1e-7;
                    double result=(evalAtX(expr.getText().toString(),x+h)-evalAtX(expr.getText().toString(),x-h))/(2*h);
                    String msg="d/dx ["+expr.getText()+"] at x="+x+"\n= "+formatResult(result);
                    new AlertDialog.Builder(this).setTitle("Derivative").setMessage(msg).setPositiveButton("OK",null).show();
                    lastAnswer=result; currentInput=formatResult(result); isNewCalculation=true; updateDisplay();
                } catch(Exception e){showError("Syntax ERROR");}
            }).setNegativeButton("Cancel",null).show();
    }

    private void showSolveDialog() {
        String[] types={"Quadratic: ax2+bx+c=0","Linear: ax+b=0","Custom f(x)=0"};
        new AlertDialog.Builder(this).setTitle("Equation Solver").setItems(types,(d,w)->{
            switch(w){
                case 0: solveQuadratic(); break;
                case 1: solveLinear(); break;
                case 2: solveCustom(); break;
            }
        }).show();
    }

    private void solveQuadratic() {
        android.widget.LinearLayout ll=new android.widget.LinearLayout(this);
        ll.setOrientation(android.widget.LinearLayout.VERTICAL); ll.setPadding(32,16,32,8);
        EditText a=new EditText(this); a.setHint("a"); a.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL|android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);
        EditText b=new EditText(this); b.setHint("b"); b.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL|android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);
        EditText c=new EditText(this); c.setHint("c"); c.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL|android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);
        ll.addView(a); ll.addView(b); ll.addView(c);
        new AlertDialog.Builder(this).setTitle("ax2+bx+c=0").setView(ll)
            .setPositiveButton("Solve",(d,w)->{
                try {
                    double av=Double.parseDouble(a.getText().toString()), bv=Double.parseDouble(b.getText().toString()), cv=Double.parseDouble(c.getText().toString());
                    double disc=bv*bv-4*av*cv;
                    String msg;
                    if(disc<0) msg="No real solutions\nDiscriminant = "+formatResult(disc);
                    else if(disc==0) msg="x = "+formatResult(-bv/(2*av));
                    else msg="x1 = "+formatResult((-bv+Math.sqrt(disc))/(2*av))+"\nx2 = "+formatResult((-bv-Math.sqrt(disc))/(2*av));
                    new AlertDialog.Builder(this).setTitle("Quadratic Solution").setMessage(msg).setPositiveButton("OK",null).show();
                } catch(Exception e){showError("Syntax ERROR");}
            }).setNegativeButton("Cancel",null).show();
    }

    private void solveLinear() {
        android.widget.LinearLayout ll=new android.widget.LinearLayout(this);
        ll.setOrientation(android.widget.LinearLayout.VERTICAL); ll.setPadding(32,16,32,8);
        EditText a=new EditText(this); a.setHint("a (coefficient)"); a.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL|android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);
        EditText b=new EditText(this); b.setHint("b (constant)"); b.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL|android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);
        ll.addView(a); ll.addView(b);
        new AlertDialog.Builder(this).setTitle("ax+b=0").setView(ll)
            .setPositiveButton("Solve",(d,w)->{
                try {
                    double av=Double.parseDouble(a.getText().toString()), bv=Double.parseDouble(b.getText().toString());
                    if(av==0){showError("Math ERROR");return;}
                    double x=-bv/av;
                    lastAnswer=x; currentInput=formatResult(x); isNewCalculation=true; updateDisplay();
                    Toast.makeText(this,"x = "+formatResult(x),Toast.LENGTH_SHORT).show();
                } catch(Exception e){showError("Syntax ERROR");}
            }).setNegativeButton("Cancel",null).show();
    }

    private void solveCustom() {
        EditText expr=new EditText(this); expr.setHint("f(x) = 0, enter f(x)");
        new AlertDialog.Builder(this).setTitle("Solve f(x)=0").setView(expr)
            .setPositiveButton("Solve",(d,w)->{
                try {
                    // Newton-Raphson method
                    double x=1.0, h=1e-7;
                    for(int i=0;i<100;i++){
                        double fx=evalAtX(expr.getText().toString(),x);
                        double dfx=(evalAtX(expr.getText().toString(),x+h)-evalAtX(expr.getText().toString(),x-h))/(2*h);
                        if(Math.abs(dfx)<1e-15) break;
                        x=x-fx/dfx;
                        if(Math.abs(fx)<1e-10) break;
                    }
                    lastAnswer=x; currentInput=formatResult(x); isNewCalculation=true; updateDisplay();
                    Toast.makeText(this,"x = "+formatResult(x),Toast.LENGTH_LONG).show();
                } catch(Exception e){showError("Syntax ERROR");}
            }).setNegativeButton("Cancel",null).show();
    }

    private void showMatrixDialog() {
        String[] opts={"2x2 Matrix Operations","3x3 Determinant","Matrix Inverse (2x2)"};
        new AlertDialog.Builder(this).setTitle("Matrix Calculations").setItems(opts,(d,w)->{
            switch(w){
                case 0: showMatrix2x2(); break;
                case 1: showMatrix3x3Det(); break;
                case 2: showMatrix2x2Inverse(); break;
            }
        }).show();
    }

    private void showMatrix2x2() {
        android.widget.LinearLayout ll=new android.widget.LinearLayout(this);
        ll.setOrientation(android.widget.LinearLayout.VERTICAL); ll.setPadding(32,16,32,8);
        ll.addView(makeLabel("Matrix A:"));
        EditText[] aVals=new EditText[4]; EditText[] bVals=new EditText[4];
        for(int i=0;i<4;i++){aVals[i]=new EditText(this);aVals[i].setHint("A["+(i/2)+"]["+(i%2)+"]");aVals[i].setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL|android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);ll.addView(aVals[i]);}
        ll.addView(makeLabel("Matrix B:"));
        for(int i=0;i<4;i++){bVals[i]=new EditText(this);bVals[i].setHint("B["+(i/2)+"]["+(i%2)+"]");bVals[i].setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL|android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);ll.addView(bVals[i]);}
        String[] ops={"A+B","A-B","A*B","det(A)","det(B)"};
        new AlertDialog.Builder(this).setTitle("2x2 Matrix").setView(new android.widget.ScrollView(this){{addView(ll);}}).setItems(ops,(d,w)->{
            try {
                double[][] A=new double[2][2], B=new double[2][2];
                for(int i=0;i<4;i++){A[i/2][i%2]=Double.parseDouble(aVals[i].getText().toString());B[i/2][i%2]=Double.parseDouble(bVals[i].getText().toString());}
                String result="";
                switch(w){
                    case 0: result="[["+(A[0][0]+B[0][0])+","+(A[0][1]+B[0][1])+"],[+"+(A[1][0]+B[1][0])+","+(A[1][1]+B[1][1])+"]]"; break;
                    case 1: result="[["+(A[0][0]-B[0][0])+","+(A[0][1]-B[0][1])+"],[["+(A[1][0]-B[1][0])+","+(A[1][1]-B[1][1])+"]]"; break;
                    case 2: double c00=A[0][0]*B[0][0]+A[0][1]*B[1][0],c01=A[0][0]*B[0][1]+A[0][1]*B[1][1],c10=A[1][0]*B[0][0]+A[1][1]*B[1][0],c11=A[1][0]*B[0][1]+A[1][1]*B[1][1]; result="[["+c00+","+c01+"],["+c10+","+c11+"]]"; break;
                    case 3: result="det(A) = "+formatResult(A[0][0]*A[1][1]-A[0][1]*A[1][0]); break;
                    case 4: result="det(B) = "+formatResult(B[0][0]*B[1][1]-B[0][1]*B[1][0]); break;
                }
                new AlertDialog.Builder(this).setTitle("Result").setMessage(result).setPositiveButton("OK",null).show();
            } catch(Exception e){showError("Syntax ERROR");}
        }).show();
    }

    private TextView makeLabel(String t){TextView tv=new TextView(this);tv.setText(t);tv.setTextColor(0xFF212121);tv.setPadding(0,8,0,4);return tv;}

    private void showMatrix3x3Det() {
        android.widget.LinearLayout ll=new android.widget.LinearLayout(this);
        ll.setOrientation(android.widget.LinearLayout.VERTICAL); ll.setPadding(32,16,32,8);
        EditText[] v=new EditText[9];
        for(int i=0;i<9;i++){v[i]=new EditText(this);v[i].setHint("["+(i/3)+"]["+(i%3)+"]");v[i].setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL|android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);ll.addView(v[i]);}
        new AlertDialog.Builder(this).setTitle("3x3 Determinant").setView(ll)
            .setPositiveButton("Calculate",(d,w)->{
                try {
                    double[][] m=new double[3][3];
                    for(int i=0;i<9;i++) m[i/3][i%3]=Double.parseDouble(v[i].getText().toString());
                    double det=m[0][0]*(m[1][1]*m[2][2]-m[1][2]*m[2][1])-m[0][1]*(m[1][0]*m[2][2]-m[1][2]*m[2][0])+m[0][2]*(m[1][0]*m[2][1]-m[1][1]*m[2][0]);
                    lastAnswer=det; currentInput=formatResult(det); isNewCalculation=true; updateDisplay();
                    Toast.makeText(this,"det = "+formatResult(det),Toast.LENGTH_SHORT).show();
                } catch(Exception e){showError("Syntax ERROR");}
            }).setNegativeButton("Cancel",null).show();
    }

    private void showMatrix2x2Inverse() {
        android.widget.LinearLayout ll=new android.widget.LinearLayout(this);
        ll.setOrientation(android.widget.LinearLayout.VERTICAL); ll.setPadding(32,16,32,8);
        EditText[] v=new EditText[4];
        String[] labels={"a","b","c","d"};
        for(int i=0;i<4;i++){v[i]=new EditText(this);v[i].setHint(labels[i]);v[i].setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL|android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);ll.addView(v[i]);}
        new AlertDialog.Builder(this).setTitle("Inverse of [[a,b],[c,d]]").setView(ll)
            .setPositiveButton("Calculate",(d,w)->{
                try {
                    double a=Double.parseDouble(v[0].getText().toString()),b=Double.parseDouble(v[1].getText().toString()),c=Double.parseDouble(v[2].getText().toString()),de=Double.parseDouble(v[3].getText().toString());
                    double det=a*de-b*c;
                    if(det==0){showError("Singular matrix");return;}
                    String result="1/"+formatResult(det)+" * [["+de+","+(-b)+"],["+(-c)+","+a+"]]";
                    new AlertDialog.Builder(this).setTitle("Inverse Matrix").setMessage(result).setPositiveButton("OK",null).show();
                } catch(Exception e){showError("Syntax ERROR");}
            }).setNegativeButton("Cancel",null).show();
    }

    private void showStatDialog() {
        EditText input=new EditText(this); input.setHint("Enter values separated by commas");
        new AlertDialog.Builder(this).setTitle("Statistical Calculations").setView(input)
            .setPositiveButton("Calculate",(d,w)->{
                try {
                    String[] parts=input.getText().toString().split(",");
                    double[] data=new double[parts.length];
                    for(int i=0;i<parts.length;i++) data[i]=Double.parseDouble(parts[i].trim());
                    double sum=0,mean,variance=0,sd;
                    for(double x:data) sum+=x;
                    mean=sum/data.length;
                    for(double x:data) variance+=(x-mean)*(x-mean);
                    variance/=data.length; sd=Math.sqrt(variance);
                    double min=data[0],max=data[0];
                    for(double x:data){if(x<min)min=x;if(x>max)max=x;}
                    String msg="n = "+data.length+"\nSum = "+formatResult(sum)+"\nMean = "+formatResult(mean)+"\nVariance = "+formatResult(variance)+"\nStd Dev = "+formatResult(sd)+"\nMin = "+formatResult(min)+"\nMax = "+formatResult(max)+"\nRange = "+formatResult(max-min);
                    new AlertDialog.Builder(this).setTitle("Statistics").setMessage(msg).setPositiveButton("OK",null).show();
                } catch(Exception e){showError("Syntax ERROR");}
            }).setNegativeButton("Cancel",null).show();
    }

    private void showTableDialog() {
        android.widget.LinearLayout ll=new android.widget.LinearLayout(this);
        ll.setOrientation(android.widget.LinearLayout.VERTICAL); ll.setPadding(32,16,32,8);
        EditText expr=new EditText(this); expr.setHint("f(x) = (e.g. x^2)");
        EditText start=new EditText(this); start.setHint("Start x"); start.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL|android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);
        EditText end=new EditText(this); end.setHint("End x"); end.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL|android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);
        EditText step=new EditText(this); step.setHint("Step"); step.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        ll.addView(expr); ll.addView(start); ll.addView(end); ll.addView(step);
        new AlertDialog.Builder(this).setTitle("Function Table y=f(x)").setView(ll)
            .setPositiveButton("Generate",(d,w)->{
                try {
                    double s=Double.parseDouble(start.getText().toString()), e=Double.parseDouble(end.getText().toString()), st=Double.parseDouble(step.getText().toString());
                    if(st<=0||s>e){showError("Invalid range");return;}
                    StringBuilder sb=new StringBuilder("x\t\tf(x)\n");
                    for(double x=s;x<=e+st/2;x+=st) sb.append(formatResult(x)).append("\t\t").append(formatResult(evalAtX(expr.getText().toString(),x))).append("\n");
                    new AlertDialog.Builder(this).setTitle("Table: y="+expr.getText()).setMessage(sb.toString()).setPositiveButton("OK",null).show();
                } catch(Exception ex){showError("Syntax ERROR");}
            }).setNegativeButton("Cancel",null).show();
    }

    private void showBaseNDialog() {
        try {
            long val=(long)Double.parseDouble(currentInput);
            String msg="Decimal: "+val+"\nBinary:  "+Long.toBinaryString(val)+"\nOctal:   "+Long.toOctalString(val)+"\nHex:     "+Long.toHexString(val).toUpperCase();
            new AlertDialog.Builder(this).setTitle("Base-N Conversion").setMessage(msg).setPositiveButton("OK",null).show();
        } catch(Exception e){
            EditText input=new EditText(this); input.setHint("Enter decimal number");
            input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
            new AlertDialog.Builder(this).setTitle("Base-N Conversion").setView(input)
                .setPositiveButton("Convert",(d,w)->{
                    try { long n=Long.parseLong(input.getText().toString()); String msg="Dec: "+n+"\nBin: "+Long.toBinaryString(n)+"\nOct: "+Long.toOctalString(n)+"\nHex: "+Long.toHexString(n).toUpperCase(); new AlertDialog.Builder(this).setTitle("Base-N").setMessage(msg).setPositiveButton("OK",null).show(); } catch(Exception ex){}
                }).setNegativeButton("Cancel",null).show();
        }
    }

    private void showError(String msg) {
        if(display!=null) display.setText(msg);
        currentInput=""; isNewCalculation=true;
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }

    private String formatResult(double v) {
        if(Double.isNaN(v)) return "Math ERROR";
        if(Double.isInfinite(v)) return v>0?"Overflow":"Overflow";
        if(v==(long)v&&Math.abs(v)<1e15) return String.valueOf((long)v);
        return String.format(Locale.US, "%.10g", v).replaceAll("0+$","").replaceAll("\\\\.$","");
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if(item.getItemId()==android.R.id.home) { finish(); return true; }
        return super.onOptionsItemSelected(item);
    }
}
""")

# Expression Evaluator helper class
write("app/src/main/java/com/example/tool/tools/calculator/ExpressionEvaluator.java", """package com.example.tool.tools.calculator;

public class ExpressionEvaluator {
    private String expr;
    private int pos;
    private boolean isDegree;

    public ExpressionEvaluator(boolean isDegree) { this.isDegree = isDegree; }

    public double eval(String expression) {
        expr = expression.trim().replace(" ","").replace("x","*").replace("X","*");
        pos = 0;
        double result = parseExpr();
        if (pos < expr.length()) throw new RuntimeException("Unexpected: " + expr.charAt(pos));
        return result;
    }

    private double parseExpr() {
        double x = parseTerm();
        while (pos < expr.length()) {
            char c = expr.charAt(pos);
            if (c == '+') { pos++; x += parseTerm(); }
            else if (c == '-') { pos++; x -= parseTerm(); }
            else break;
        }
        return x;
    }

    private double parseTerm() {
        double x = parsePower();
        while (pos < expr.length()) {
            char c = expr.charAt(pos);
            if (c == '*') { pos++; x *= parsePower(); }
            else if (c == '/') { pos++; double d=parsePower(); if(d==0) throw new ArithmeticException("div0"); x /= d; }
            else break;
        }
        return x;
    }

    private double parsePower() {
        double x = parseUnary();
        if (pos < expr.length() && expr.charAt(pos) == '^') {
            pos++;
            double exp = parseUnary();
            x = Math.pow(x, exp);
        }
        return x;
    }

    private double parseUnary() {
        if (pos < expr.length() && expr.charAt(pos) == '-') { pos++; return -parsePrimary(); }
        if (pos < expr.length() && expr.charAt(pos) == '+') { pos++; return parsePrimary(); }
        return parsePrimary();
    }

    private double parsePrimary() {
        if (pos < expr.length() && expr.charAt(pos) == '(') {
            pos++;
            double x = parseExpr();
            if (pos < expr.length() && expr.charAt(pos) == ')') pos++;
            return x;
        }
        // Check for functions
        String[] funcs = {"sin","cos","tan","asin","acos","atan","log","ln","sqrt","abs","exp"};
        for (String f : funcs) {
            if (expr.startsWith(f, pos)) {
                pos += f.length();
                if (pos < expr.length() && expr.charAt(pos) == '(') pos++;
                double arg = parseExpr();
                if (pos < expr.length() && expr.charAt(pos) == ')') pos++;
                return applyFunc(f, arg);
            }
        }
        // Constants
        if (expr.startsWith("3.14159265358979", pos)) { pos += 16; return Math.PI; }
        if (expr.startsWith("2.71828182845905", pos)) { pos += 16; return Math.E; }
        // Number
        int start = pos;
        if (pos < expr.length() && (Character.isDigit(expr.charAt(pos)) || expr.charAt(pos) == '.')) {
            while (pos < expr.length() && (Character.isDigit(expr.charAt(pos)) || expr.charAt(pos) == '.' || expr.charAt(pos) == 'E' || (expr.charAt(pos)=='-'&&pos>start&&expr.charAt(pos-1)=='E'))) pos++;
            return Double.parseDouble(expr.substring(start, pos));
        }
        throw new RuntimeException("Unexpected char at " + pos);
    }

    private double applyFunc(String f, double arg) {
        switch(f) {
            case "sin": return isDegree ? Math.sin(Math.toRadians(arg)) : Math.sin(arg);
            case "cos": return isDegree ? Math.cos(Math.toRadians(arg)) : Math.cos(arg);
            case "tan": return isDegree ? Math.tan(Math.toRadians(arg)) : Math.tan(arg);
            case "asin": double r1=Math.asin(arg); return isDegree?Math.toDegrees(r1):r1;
            case "acos": double r2=Math.acos(arg); return isDegree?Math.toDegrees(r2):r2;
            case "atan": double r3=Math.atan(arg); return isDegree?Math.toDegrees(r3):r3;
            case "log": return Math.log10(arg);
            case "ln": return Math.log(arg);
            case "sqrt": return Math.sqrt(arg);
            case "abs": return Math.abs(arg);
            case "exp": return Math.exp(arg);
            default: return arg;
        }
    }
}
""")

print("Calculator built!")
