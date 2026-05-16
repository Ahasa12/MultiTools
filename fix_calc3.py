with open("app/src/main/java/com/example/tool/tools/calculator/CalculatorActivity.java", "r", encoding="utf-8", errors="ignore") as f:
    content = f.read()

# Add handlers for new buttons after setupButtonListeners existing code
extra = """
        // Scientific buttons
        View btnSin = findViewById(R.id.btn_sin);
        if (btnSin != null) btnSin.setOnClickListener(v -> applyScientific("sin"));
        View btnCos = findViewById(R.id.btn_cos);
        if (btnCos != null) btnCos.setOnClickListener(v -> applyScientific("cos"));
        View btnTan = findViewById(R.id.btn_tan);
        if (btnTan != null) btnTan.setOnClickListener(v -> applyScientific("tan"));
        View btnLog = findViewById(R.id.btn_log);
        if (btnLog != null) btnLog.setOnClickListener(v -> applyScientific("log"));
        View btnLn = findViewById(R.id.btn_ln);
        if (btnLn != null) btnLn.setOnClickListener(v -> applyScientific("ln"));
        View btnSqrt = findViewById(R.id.btn_sqrt);
        if (btnSqrt != null) btnSqrt.setOnClickListener(v -> applyScientific("sqrt"));
        View btnSquare = findViewById(R.id.btn_square);
        if (btnSquare != null) btnSquare.setOnClickListener(v -> applyScientific("sq"));
        View btnInverse = findViewById(R.id.btn_inverse);
        if (btnInverse != null) btnInverse.setOnClickListener(v -> applyScientific("inv"));
        View btnPi = findViewById(R.id.btn_pi);
        if (btnPi != null) btnPi.setOnClickListener(v -> appendNumber("3.14159265"));
        View btnAbs = findViewById(R.id.btn_abs);
        if (btnAbs != null) btnAbs.setOnClickListener(v -> applyScientific("abs"));
        View btnOpenParen = findViewById(R.id.btn_open_paren);
        if (btnOpenParen != null) btnOpenParen.setOnClickListener(v -> appendNumber("("));
        View btnCloseParen = findViewById(R.id.btn_close_paren);
        if (btnCloseParen != null) btnCloseParen.setOnClickListener(v -> appendNumber(")"));
        View btnAns = findViewById(R.id.btn_ans);
        if (btnAns != null) btnAns.setOnClickListener(v -> { /* recall last answer */ });
        View btnPow = findViewById(R.id.btn_pow);
        if (btnPow != null) btnPow.setOnClickListener(v -> setOperation("^"));
"""

# Insert before the last closing brace of setupButtonListeners
content = content.replace(
    "// Memory buttons",
    extra + "        // Memory buttons"
)

# Add applyScientific method before the last closing brace of the class
scientific_method = """
    private void applyScientific(String func) {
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
            display.setText(String.valueOf(result));
            isNewCalculation = true;
        } catch (Exception e) {
            display.setText("Error");
        }
    }
"""

# Insert before last closing brace
last_brace = content.rfind("}")
content = content[:last_brace] + scientific_method + "\n}"

with open("app/src/main/java/com/example/tool/tools/calculator/CalculatorActivity.java", "w", encoding="utf-8") as f:
    f.write(content)
print("Done")
