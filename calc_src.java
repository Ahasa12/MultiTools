package com.example.tool.tools.calculator;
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
    private double lastAnswer = 0, memory = 0;
    private List<String> history = new ArrayList<>();
    private boolean isNewCalculation = true, isDegree = true;
    private Stack<String> screenStack = new Stack<>();
    private String currentMode = "COMP";
    private Map<String, Double> variables = new HashMap<>();
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calculator);
        Toolbar tb = findViewById(R.id.toolbar);
        if (tb != null) { setSupportActionBar(tb); if (getSupportActionBar() != null) { getSupportActionBar().setDisplayHomeAsUpEnabled(true); getSupportActionBar().setHomeButtonEnabled(true); } }
        display = findViewById(R.id.display);
        historyDisplay = findViewById(R.id.historyDisplay);
        txtMode = findViewById(R.id.txtMode);
        txtMemory = findViewById(R.id.txtMemory);
        variables.put("pi", Math.PI); variables.put("e", Math.E);
        setupButtons();
        updateMode();
    }
    private void b(int id, Runnable r) { View v = findViewById(id); if (v != null) v.setOnClickListener(x -> r.run()); }
    private void setupButtons() {
        int[] nums = {R.id.btn0,R.id.btn1,R.id.btn2,R.id.btn3,R.id.btn4,R.id.btn5,R.id.btn6,R.id.btn7,R.id.btn8,R.id.btn9};
        for (int id : nums) { View v = findViewById(id); if (v != null) v.setOnClickListener(x -> append(x.getTag().toString())); }
        b(R.id.btnAdd, () -> append("+"));
        b(R.id.btnSubtract, () -> append("-"));
        b(R.id.btnMultiply, () -> append("*"));
        b(R.id.btnDivide, () -> append("/"));
        b(R.id.btnDot, () -> appendDot());
        b(R.id.btnEquals, () -> calculate());
        b(R.id.btnClearEntry, () -> clearAll());
        b(R.id.btnBackspace, () -> backspace());
        b(R.id.btnPercent, () -> percent());
        b(R.id.btnSign, () -> toggleSign());
        b(R.id.btnOpenParen, () -> append("("));
        b(R.id.btnCloseParen, () -> append(")"));
        b(R.id.btnAns, () -> append(fmt(lastAnswer)));
        b(R.id.btnPi, () -> append("3.14159265358979"));
        b(R.id.btnE, () -> append("*10^"));
        b(R.id.btnPow, () -> append("^"));
        b(R.id.btnSqrt, () -> func("sqrt"));
        b(R.id.btnSquare, () -> append("^2"));
        b(R.id.btnInverse, () -> func("inv"));
        b(R.id.btnAbs, () -> func("abs"));
        b(R.id.btnSin, () -> func("sin"));
        b(R.id.btnCos, () -> func("cos"));
        b(R.id.btnTan, () -> func("tan"));
        b(R.id.btnLog, () -> func("log"));
        b(R.id.btnLn, () -> func("ln"));
        b(R.id.btnMPlus, () -> { memory += lastAnswer; updateMode(); toast("M+=" + fmt(memory)); });
        b(R.id.btnMMinus, () -> { memory -= lastAnswer; updateMode(); toast("M-=" + fmt(memory)); });
        b(R.id.btnMR, () -> { screenStack.push(currentInput); currentInput = fmt(memory); isNewCalculation = true; updateDisplay(); });
        b(R.id.btnMC, () -> { memory = 0; updateMode(); toast("Memory cleared"); });
        b(R.id.btnFraction, () -> showFractionDialog());
        b(R.id.btnShift, () -> showShiftMenu());
        b(R.id.btnAlpha, () -> showAlphaMenu());
        b(R.id.btnMode, () -> showModeMenu());
        b(R.id.btnCalc, () -> showCalcMenu());
        b(R.id.btnOn, () -> clearAll());
        b(R.id.btnIntegral, () -> showIntegralDialog());
        b(R.id.btnDerivative, () -> showDerivDialog());
        b(R.id.btnSolve, () -> showSolveDialog());
        b(R.id.btnMatrix, () -> showMatrixDialog());
        b(R.id.btnStat, () -> showStatDialog());
    }
    private void append(String s) {
        if (isNewCalculation && !"+*/".contains(s) && !s.equals("-")) { currentInput = ""; isNewCalculation = false; }
        else if (isNewCalculation) { currentInput = fmt(lastAnswer); isNewCalculation = false; }
        currentInput += s; updateDisplay();
    }
    private void appendDot() {
        String[] p = currentInput.split("[+\\-*/^(]");
        if (p.length == 0 || !p[p.length-1].contains(".")) append(".");
    }
    private void updateDisplay() { if (display != null) display.setText(currentInput.isEmpty() ? "0" : currentInput); }
    private void updateMode() {
        if (txtMode != null) txtMode.setText(currentMode + "  " + (isDegree ? "DEG" : "RAD") + "  NORM1");
        if (txtMemory != null) txtMemory.setText(memory != 0 ? "M=" + fmt(memory) : "");
    }
    private void calculate() {
        if (currentInput.isEmpty()) return;
        try {
            double result = eval(currentInput);
            if (Double.isNaN(result) || Double.isInfinite(result)) { err("Math ERROR"); return; }
            String entry = currentInput + " = " + fmt(result);
            history.add(0, entry); if (history.size() > 20) history.remove(history.size()-1);
            if (historyDisplay != null) historyDisplay.setText(currentInput + " =");
            lastAnswer = result; currentInput = fmt(result); isNewCalculation = true; updateDisplay();
        } catch (Exception e) { err("Syntax ERROR"); }
    }
    private double eval(String expr) {
        expr = expr.replace("pi", "3.14159265358979").replace("x", "*");
        if (expr.contains(":")) { double r = 0; for (String p : expr.split(":")) r = eval(p.trim()); return r; }
        return new ExpressionEvaluator(isDegree).eval(expr);
    }
    private void func(String f) {
        if (currentInput.isEmpty() || isNewCalculation) { currentInput = isNewCalculation ? fmt(lastAnswer) : "0"; isNewCalculation = false; }
        try {
            double v = Double.parseDouble(currentInput), r;
            switch (f) {
                case "sin": r = isDegree ? Math.sin(Math.toRadians(v)) : Math.sin(v); break;
                case "cos": r = isDegree ? Math.cos(Math.toRadians(v)) : Math.cos(v); break;
                case "tan": r = isDegree ? Math.tan(Math.toRadians(v)) : Math.tan(v); break;
                case "log": if (v <= 0) { err("Math ERROR"); return; } r = Math.log10(v); break;
                case "ln": if (v <= 0) { err("Math ERROR"); return; } r = Math.log(v); break;
                case "sqrt": if (v < 0) { err("Math ERROR"); return; } r = Math.sqrt(v); break;
                case "inv": if (v == 0) { err("Math ERROR"); return; } r = 1.0/v; break;
                case "abs": r = Math.abs(v); break;
                default: return;
            }
            if (historyDisplay != null) historyDisplay.setText(f + "(" + currentInput + ") =");
            history.add(0, f + "(" + currentInput + ") = " + fmt(r));
            lastAnswer = r; currentInput = fmt(r); isNewCalculation = true; updateDisplay();
        } catch (NumberFormatException e) { currentInput = f + "(" + currentInput + ")"; updateDisplay(); }
    }
    private void clearAll() { currentInput = ""; isNewCalculation = false; if (historyDisplay != null) historyDisplay.setText(""); updateDisplay(); }
    private void backspace() {
        if (!screenStack.isEmpty()) { currentInput = screenStack.pop(); updateDisplay(); return; }
        if (!currentInput.isEmpty()) { currentInput = currentInput.substring(0, currentInput.length()-1); updateDisplay(); }
    }
    private void percent() { try { currentInput = fmt(Double.parseDouble(currentInput)/100); isNewCalculation = true; updateDisplay(); } catch (Exception e) {} }
    private void toggleSign() { try { currentInput = fmt(-Double.parseDouble(currentInput)); updateDisplay(); } catch (Exception e) { currentInput = currentInput.startsWith("-") ? currentInput.substring(1) : "-"+currentInput; updateDisplay(); } }
    private void showFractionDialog() {
        EditText n = new EditText(this); n.setHint("Numerator"); n.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL|android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);
        EditText d = new EditText(this); d.setHint("Denominator"); d.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        android.widget.LinearLayout ll = new android.widget.LinearLayout(this); ll.setOrientation(android.widget.LinearLayout.VERTICAL); ll.setPadding(32,16,32,8); ll.addView(n); ll.addView(d);
        new AlertDialog.Builder(this).setTitle("Fraction a/b").setView(ll).setPositiveButton("Calculate", (x,y) -> {
            try { double nv = Double.parseDouble(n.getText().toString()), dv = Double.parseDouble(d.getText().toString()); if (dv==0){err("Math ERROR");return;} double r=nv/dv; currentInput=fmt(r); lastAnswer=r; isNewCalculation=true; updateDisplay(); } catch (Exception e) { err("Syntax ERROR"); }
        }).setNegativeButton("Cancel", null).show();
    }
    private void showShiftMenu() {
        String[] opts = {"asin","acos","atan","10^x","e^x","x! factorial","nPr","nCr","Toggle DEG/RAD"};
        new AlertDialog.Builder(this).setTitle("SHIFT Functions").setItems(opts, (d,w) -> {
            try {
                double v = currentInput.isEmpty() ? lastAnswer : Double.parseDouble(currentInput); double r;
                switch(w) {
                    case 0: r=Math.asin(v); currentInput=fmt(isDegree?Math.toDegrees(r):r); break;
                    case 1: r=Math.acos(v); currentInput=fmt(isDegree?Math.toDegrees(r):r); break;
                    case 2: r=Math.atan(v); currentInput=fmt(isDegree?Math.toDegrees(r):r); break;
                    case 3: currentInput=fmt(Math.pow(10,v)); break;
                    case 4: currentInput=fmt(Math.exp(v)); break;
                    case 5: if(v<0||v>20){err("Math ERROR");return;} currentInput=fmt(fact((int)v)); break;
                    case 6: showPCDialog(true); return;
                    case 7: showPCDialog(false); return;
                    case 8: isDegree=!isDegree; updateMode(); toast(isDegree?"DEG mode":"RAD mode"); return;
                    default: return;
                }
                lastAnswer=Double.parseDouble(currentInput); isNewCalculation=true; updateDisplay();
            } catch(Exception e){ err("Math ERROR"); }
        }).show();
    }
    private void showPCDialog(boolean isPerm) {
        EditText n=new EditText(this); n.setHint("n"); n.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        EditText r=new EditText(this); r.setHint("r"); r.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        android.widget.LinearLayout ll=new android.widget.LinearLayout(this); ll.setOrientation(android.widget.LinearLayout.VERTICAL); ll.setPadding(32,16,32,8); ll.addView(n); ll.addView(r);
        new AlertDialog.Builder(this).setTitle(isPerm?"nPr":"nCr").setView(ll).setPositiveButton("Calc",(d,w)->{
            try { int nv=Integer.parseInt(n.getText().toString()),rv=Integer.parseInt(r.getText().toString()); double res=isPerm?fact(nv)/fact(nv-rv):fact(nv)/(fact(rv)*fact(nv-rv)); currentInput=fmt(res); lastAnswer=res; isNewCalculation=true; updateDisplay(); } catch(Exception e){err("Math ERROR");}
        }).setNegativeButton("Cancel",null).show();
    }
    private double fact(int n) { if(n<=1)return 1; double r=1; for(int i=2;i<=n;i++) r*=i; return r; }
    private void showAlphaMenu() {
        String[] vars={"A","B","C","X","Y","M"};
        String[] items=new String[vars.length*2+1];
        for(int i=0;i<vars.length;i++) items[i]="Store ANS to "+vars[i]+" (="+fmt(variables.getOrDefault(vars[i],0.0))+")";
        for(int i=0;i<vars.length;i++) items[vars.length+i]="Recall "+vars[i]+" = "+fmt(variables.getOrDefault(vars[i],0.0));
        items[vars.length*2]="Clear All Variables";
        new AlertDialog.Builder(this).setTitle("Variables").setItems(items,(d,w)->{
            if(w<vars.length){variables.put(vars[w],lastAnswer);toast(vars[w]+"="+fmt(lastAnswer));}
            else if(w<vars.length*2){screenStack.push(currentInput);currentInput=fmt(variables.getOrDefault(vars[w-vars.length],0.0));isNewCalculation=true;updateDisplay();}
            else{variables.clear();variables.put("pi",Math.PI);variables.put("e",Math.E);toast("Variables cleared");}
        }).show();
    }
    private void showModeMenu() {
        String[] modes={"COMP (Standard)","STAT (Statistics)","TABLE (Function Table)","BASE-N","EQN (Equation)"};
        new AlertDialog.Builder(this).setTitle("Mode").setItems(modes,(d,w)->{
            switch(w){case 0:currentMode="COMP";updateMode();break;case 1:showStatDialog();return;case 2:showTableDialog();return;case 3:showBaseNDialog();return;case 4:showSolveDialog();return;}
        }).show();
    }
    private void showCalcMenu() {
        String[] opts={"View History","Clear History","Constants","Unit Converter","Complex Number","Replay Last"};
        new AlertDialog.Builder(this).setTitle("CALC").setItems(opts,(d,w)->{
            switch(w){case 0:showHistory();break;case 1:history.clear();toast("History cleared");break;case 2:showConstants();break;case 3:showUnitConverter();break;case 4:showComplexDialog();break;case 5:replayLast();break;}
        }).show();
    }
    private void showHistory() {
        if(history.isEmpty()){toast("No history");return;}
        new AlertDialog.Builder(this).setTitle("History").setItems(history.toArray(new String[0]),(d,w)->{
            String expr=history.get(w).split("=")[0].trim(); screenStack.push(currentInput); currentInput=expr; isNewCalculation=false; updateDisplay();
        }).show();
    }
    private void showConstants() {
        String[] names={"Speed of light (c)","Planck (h)","Electron charge","Avogadro","Boltzmann","Gravity g","Pi","Euler e"};
        double[] vals={299792458,6.626e-34,1.602e-19,6.022e23,1.381e-23,9.80665,Math.PI,Math.E};
        new AlertDialog.Builder(this).setTitle("Constants").setItems(names,(d,w)->{screenStack.push(currentInput);currentInput=String.valueOf(vals[w]);isNewCalculation=true;updateDisplay();}).show();
    }
    private void showUnitConverter() {
        String[] cats={"Length","Mass","Temperature","Speed"};
        new AlertDialog.Builder(this).setTitle("Unit Converter").setItems(cats,(d,w)->showUnitConv(w)).show();
    }
    private void showUnitConv(int cat) {
        String[][] units={{"m","km","cm","mm","inch","foot"},{"kg","g","lb","oz"},{"C to F","F to C","C to K"},{"m/s","km/h","mph"}};
        try {
            final double val=Double.parseDouble(currentInput);
            new AlertDialog.Builder(this).setTitle("Convert "+val).setItems(units[cat],(d,f)->{
                new AlertDialog.Builder(this).setTitle("To?").setItems(units[cat],(d2,t)->{
                    double res=convUnit(cat,val,f,t); currentInput=fmt(res); lastAnswer=res; isNewCalculation=true; updateDisplay();
                    toast(val+" "+units[cat][f]+" = "+fmt(res)+" "+units[cat][t]);
                }).show();
            }).show();
        } catch(Exception e){toast("Enter a value first");}
    }
    private double convUnit(int cat,double v,int f,int t) {
        double[][] bases={{1,1000,0.01,0.001,0.0254,0.3048},{1,0.001,0.453592,0.0283495},{1,1,1},{1,1/3.6,0.44704}};
        if(cat==2){double c=f==0?v:f==1?(v-32)*5/9:v-273.15;return t==0?c:t==1?c*9/5+32:c+273.15;}
        if(cat<bases.length&&f<bases[cat].length&&t<bases[cat].length)return v*bases[cat][f]/bases[cat][t];
        return v;
    }
    private void showComplexDialog() {
        EditText re=new EditText(this); re.setHint("Real (a)"); re.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL|android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);
        EditText im=new EditText(this); im.setHint("Imaginary (b)"); im.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL|android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);
        android.widget.LinearLayout ll=new android.widget.LinearLayout(this); ll.setOrientation(android.widget.LinearLayout.VERTICAL); ll.setPadding(32,16,32,8); ll.addView(re); ll.addView(im);
        new AlertDialog.Builder(this).setTitle("Complex a+bi").setView(ll).setPositiveButton("Calculate",(d,w)->{
            try {
                double a=Double.parseDouble(re.getText().toString()), bv=Double.parseDouble(im.getText().toString());
                double mod=Math.sqrt(a*a+bv*bv), arg=Math.atan2(bv,a);
                String sign = bv>=0 ? "+" : "";
                String info = "a+bi = " + a + sign + bv + "i" + "\n|z| = " + fmt(mod) + "\narg = " + fmt(isDegree?Math.toDegrees(arg):arg) + (isDegree?" deg":" rad");
                new AlertDialog.Builder(this).setTitle("Complex Result").setMessage(info).setPositiveButton("OK",null).show();
                lastAnswer=mod; currentInput=fmt(mod); isNewCalculation=true; updateDisplay();
            } catch(Exception e){err("Syntax ERROR");}
        }).setNegativeButton("Cancel",null).show();
    }
    private void replayLast() { if(history.isEmpty()){toast("No history");return;} String expr=history.get(0).split("=")[0].trim(); screenStack.push(currentInput); currentInput=expr; isNewCalculation=false; updateDisplay(); }
    private void showIntegralDialog() {
        EditText ex=new EditText(this); ex.setHint("f(x) e.g. x^2");
        EditText lo=new EditText(this); lo.setHint("Lower bound a"); lo.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL|android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);
        EditText hi=new EditText(this); hi.setHint("Upper bound b"); hi.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL|android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);
        android.widget.LinearLayout ll=new android.widget.LinearLayout(this); ll.setOrientation(android.widget.LinearLayout.VERTICAL); ll.setPadding(32,16,32,8); ll.addView(ex); ll.addView(lo); ll.addView(hi);
        new AlertDialog.Builder(this).setTitle("Definite Integral").setView(ll).setPositiveButton("Calculate",(d,w)->{
            try {
                double a=Double.parseDouble(lo.getText().toString()), bv=Double.parseDouble(hi.getText().toString());
                double result=simpsonIntegral(ex.getText().toString(),a,bv,1000);
                String info = "Integral of " + ex.getText() + "\nfrom " + a + " to " + bv + "\n= " + fmt(result);
                new AlertDialog.Builder(this).setTitle("Integral").setMessage(info).setPositiveButton("OK",null).show();
                lastAnswer=result; currentInput=fmt(result); isNewCalculation=true; updateDisplay();
            } catch(Exception e){err("Syntax ERROR");}
        }).setNegativeButton("Cancel",null).show();
    }
    private double simpsonIntegral(String expr,double a,double b,int n) {
        if(n%2!=0)n++; double h=(b-a)/n,sum=atX(expr,a)+atX(expr,b);
        for(int i=1;i<n;i++) sum+=(i%2==0?2:4)*atX(expr,a+i*h);
        return sum*h/3;
    }
    private double atX(String expr,double x) { try{return new ExpressionEvaluator(isDegree).eval(expr.replace("x",String.valueOf(x)));}catch(Exception e){return 0;} }
    private void showDerivDialog() {
        EditText ex=new EditText(this); ex.setHint("f(x) e.g. x^2");
        EditText at=new EditText(this); at.setHint("At x ="); at.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL|android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);
        android.widget.LinearLayout ll=new android.widget.LinearLayout(this); ll.setOrientation(android.widget.LinearLayout.VERTICAL); ll.setPadding(32,16,32,8); ll.addView(ex); ll.addView(at);
        new AlertDialog.Builder(this).setTitle("Derivative d/dx").setView(ll).setPositiveButton("Calculate",(d,w)->{
            try {
                double x=Double.parseDouble(at.getText().toString()), h=1e-7;
                double result=(atX(ex.getText().toString(),x+h)-atX(ex.getText().toString(),x-h))/(2*h);
                String info = "d/dx [" + ex.getText() + "] at x=" + x + "\n= " + fmt(result);
                new AlertDialog.Builder(this).setTitle("Derivative").setMessage(info).setPositiveButton("OK",null).show();
                lastAnswer=result; currentInput=fmt(result); isNewCalculation=true; updateDisplay();
            } catch(Exception e){err("Syntax ERROR");}
        }).setNegativeButton("Cancel",null).show();
    }
    private void showSolveDialog() {
        new AlertDialog.Builder(this).setTitle("Equation Solver").setItems(new String[]{"Quadratic ax2+bx+c=0","Linear ax+b=0","Custom f(x)=0"},(d,w)->{
            switch(w){case 0:solveQuad();break;case 1:solveLin();break;case 2:solveCust();break;}
        }).show();
    }
    private void solveQuad() {
        EditText a=new EditText(this); a.setHint("a"); a.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL|android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);
        EditText b=new EditText(this); b.setHint("b"); b.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL|android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);
        EditText c=new EditText(this); c.setHint("c"); c.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL|android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);
        android.widget.LinearLayout ll=new android.widget.LinearLayout(this); ll.setOrientation(android.widget.LinearLayout.VERTICAL); ll.setPadding(32,16,32,8); ll.addView(a); ll.addView(b); ll.addView(c);
        new AlertDialog.Builder(this).setTitle("ax2+bx+c=0").setView(ll).setPositiveButton("Solve",(d,w)->{
            try {
                double av=Double.parseDouble(a.getText().toString()),bv=Double.parseDouble(b.getText().toString()),cv=Double.parseDouble(c.getText().toString());
                double disc=bv*bv-4*av*cv;
                String msg;
                if(disc<0) msg="No real solutions. Discriminant="+fmt(disc);
                else if(disc==0) msg="x = "+fmt(-bv/(2*av));
                else msg="x1 = "+fmt((-bv+Math.sqrt(disc))/(2*av))+"\nx2 = "+fmt((-bv-Math.sqrt(disc))/(2*av));
                new AlertDialog.Builder(this).setTitle("Solution").setMessage(msg).setPositiveButton("OK",null).show();
            } catch(Exception e){err("Syntax ERROR");}
        }).setNegativeButton("Cancel",null).show();
    }
    private void solveLin() {
        EditText a=new EditText(this); a.setHint("a"); a.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL|android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);
        EditText b=new EditText(this); b.setHint("b"); b.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL|android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);
        android.widget.LinearLayout ll=new android.widget.LinearLayout(this); ll.setOrientation(android.widget.LinearLayout.VERTICAL); ll.setPadding(32,16,32,8); ll.addView(a); ll.addView(b);
        new AlertDialog.Builder(this).setTitle("ax+b=0").setView(ll).setPositiveButton("Solve",(d,w)->{
            try { double av=Double.parseDouble(a.getText().toString()),bv=Double.parseDouble(b.getText().toString()); if(av==0){err("Math ERROR");return;} double x=-bv/av; lastAnswer=x; currentInput=fmt(x); isNewCalculation=true; updateDisplay(); toast("x = "+fmt(x)); } catch(Exception e){err("Syntax ERROR");}
        }).setNegativeButton("Cancel",null).show();
    }
    private void solveCust() {
        EditText ex=new EditText(this); ex.setHint("f(x) = 0");
        new AlertDialog.Builder(this).setTitle("Solve f(x)=0").setView(ex).setPositiveButton("Solve",(d,w)->{
            try { double x=1,h=1e-7; for(int i=0;i<100;i++){double fx=atX(ex.getText().toString(),x),dfx=(atX(ex.getText().toString(),x+h)-atX(ex.getText().toString(),x-h))/(2*h);if(Math.abs(dfx)<1e-15)break;x=x-fx/dfx;if(Math.abs(fx)<1e-10)break;} lastAnswer=x;currentInput=fmt(x);isNewCalculation=true;updateDisplay();toast("x = "+fmt(x)); } catch(Exception e){err("Syntax ERROR");}
        }).setNegativeButton("Cancel",null).show();
    }
    private void showMatrixDialog() {
        new AlertDialog.Builder(this).setTitle("Matrix").setItems(new String[]{"2x2 Operations","3x3 Determinant","2x2 Inverse"},(d,w)->{
            switch(w){case 0:matrix2x2();break;case 1:matrix3x3det();break;case 2:matrix2x2inv();break;}
        }).show();
    }
    private void matrix2x2() {
        android.widget.LinearLayout ll=new android.widget.LinearLayout(this); ll.setOrientation(android.widget.LinearLayout.VERTICAL); ll.setPadding(32,16,32,8);
        EditText[] av=new EditText[4]; for(int i=0;i<4;i++){av[i]=new EditText(this);av[i].setHint("A["+i/2+"]["+i%2+"]");av[i].setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL|android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);ll.addView(av[i]);}
        new AlertDialog.Builder(this).setTitle("Matrix A").setView(ll).setPositiveButton("det(A)",(d,w)->{
            try { double[][] A=new double[2][2]; for(int i=0;i<4;i++) A[i/2][i%2]=Double.parseDouble(av[i].getText().toString()); double det=A[0][0]*A[1][1]-A[0][1]*A[1][0]; lastAnswer=det;currentInput=fmt(det);isNewCalculation=true;updateDisplay();toast("det(A) = "+fmt(det)); } catch(Exception e){err("Syntax ERROR");}
        }).setNegativeButton("Cancel",null).show();
    }
    private void matrix3x3det() {
        android.widget.LinearLayout ll=new android.widget.LinearLayout(this); ll.setOrientation(android.widget.LinearLayout.VERTICAL); ll.setPadding(32,16,32,8);
        EditText[] v=new EditText[9]; for(int i=0;i<9;i++){v[i]=new EditText(this);v[i].setHint("["+i/3+"]["+i%3+"]");v[i].setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL|android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);ll.addView(v[i]);}
        new AlertDialog.Builder(this).setTitle("3x3 Determinant").setView(ll).setPositiveButton("Calculate",(d,w)->{
            try { double[][] m=new double[3][3]; for(int i=0;i<9;i++) m[i/3][i%3]=Double.parseDouble(v[i].getText().toString()); double det=m[0][0]*(m[1][1]*m[2][2]-m[1][2]*m[2][1])-m[0][1]*(m[1][0]*m[2][2]-m[1][2]*m[2][0])+m[0][2]*(m[1][0]*m[2][1]-m[1][1]*m[2][0]); lastAnswer=det;currentInput=fmt(det);isNewCalculation=true;updateDisplay();toast("det = "+fmt(det)); } catch(Exception e){err("Syntax ERROR");}
        }).setNegativeButton("Cancel",null).show();
    }
    private void matrix2x2inv() {
        android.widget.LinearLayout ll=new android.widget.LinearLayout(this); ll.setOrientation(android.widget.LinearLayout.VERTICAL); ll.setPadding(32,16,32,8);
        EditText[] v=new EditText[4]; String[] lbs={"a","b","c","d"}; for(int i=0;i<4;i++){v[i]=new EditText(this);v[i].setHint(lbs[i]);v[i].setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL|android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);ll.addView(v[i]);}
        new AlertDialog.Builder(this).setTitle("Inverse [[a,b],[c,d]]").setView(ll).setPositiveButton("Calculate",(d,w)->{
            try { double a=Double.parseDouble(v[0].getText().toString()),bv=Double.parseDouble(v[1].getText().toString()),c=Double.parseDouble(v[2].getText().toString()),de=Double.parseDouble(v[3].getText().toString()); double det=a*de-bv*c; if(det==0){err("Singular matrix");return;} String res="1/"+fmt(det)+" * [["+de+","+(-bv)+"],["+(-c)+","+a+"]]"; new AlertDialog.Builder(this).setTitle("Inverse").setMessage(res).setPositiveButton("OK",null).show(); } catch(Exception e){err("Syntax ERROR");}
        }).setNegativeButton("Cancel",null).show();
    }
    private void showStatDialog() {
        EditText inp=new EditText(this); inp.setHint("Values separated by commas");
        new AlertDialog.Builder(this).setTitle("Statistics").setView(inp).setPositiveButton("Calculate",(d,w)->{
            try {
                String[] parts=inp.getText().toString().split(","); double[] data=new double[parts.length];
                for(int i=0;i<parts.length;i++) data[i]=Double.parseDouble(parts[i].trim());
                double sum=0,mean,variance=0,sd,min=data[0],max=data[0];
                for(double x:data){sum+=x;if(x<min)min=x;if(x>max)max=x;}
                mean=sum/data.length; for(double x:data) variance+=(x-mean)*(x-mean); variance/=data.length; sd=Math.sqrt(variance);
                String msg="n="+data.length+"\nSum="+fmt(sum)+"\nMean="+fmt(mean)+"\nStdDev="+fmt(sd)+"\nVariance="+fmt(variance)+"\nMin="+fmt(min)+"\nMax="+fmt(max)+"\nRange="+fmt(max-min);
                new AlertDialog.Builder(this).setTitle("Statistics").setMessage(msg).setPositiveButton("OK",null).show();
            } catch(Exception e){err("Syntax ERROR");}
        }).setNegativeButton("Cancel",null).show();
    }
    private void showTableDialog() {
        EditText ex=new EditText(this); ex.setHint("f(x)");
        EditText st=new EditText(this); st.setHint("Start x"); st.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL|android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);
        EditText en=new EditText(this); en.setHint("End x"); en.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL|android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);
        EditText sp=new EditText(this); sp.setHint("Step"); sp.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        android.widget.LinearLayout ll=new android.widget.LinearLayout(this); ll.setOrientation(android.widget.LinearLayout.VERTICAL); ll.setPadding(32,16,32,8); ll.addView(ex); ll.addView(st); ll.addView(en); ll.addView(sp);
        new AlertDialog.Builder(this).setTitle("Function Table").setView(ll).setPositiveButton("Generate",(d,w)->{
            try {
                double s=Double.parseDouble(st.getText().toString()),e=Double.parseDouble(en.getText().toString()),step=Double.parseDouble(sp.getText().toString());
                if(step<=0||s>e){err("Invalid range");return;}
                StringBuilder sb=new StringBuilder("x\tf(x)\n");
                for(double x=s;x<=e+step/2;x+=step) sb.append(fmt(x)).append("\t").append(fmt(atX(ex.getText().toString(),x))).append("\n");
                new AlertDialog.Builder(this).setTitle("y="+ex.getText()).setMessage(sb.toString()).setPositiveButton("OK",null).show();
            } catch(Exception e){err("Syntax ERROR");}
        }).setNegativeButton("Cancel",null).show();
    }
    private void showBaseNDialog() {
        try {
            long val=(long)Double.parseDouble(currentInput);
            String msg="Dec: "+val+"\nBin: "+Long.toBinaryString(val)+"\nOct: "+Long.toOctalString(val)+"\nHex: "+Long.toHexString(val).toUpperCase();
            new AlertDialog.Builder(this).setTitle("Base-N").setMessage(msg).setPositiveButton("OK",null).show();
        } catch(Exception e) {
            EditText inp=new EditText(this); inp.setHint("Decimal number"); inp.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
            new AlertDialog.Builder(this).setTitle("Base-N Conversion").setView(inp).setPositiveButton("Convert",(d,w)->{
                try {
                    long n=Long.parseLong(inp.getText().toString());
                    String msg="Dec: "+n+"\nBin: "+Long.toBinaryString(n)+"\nOct: "+Long.toOctalString(n)+"\nHex: "+Long.toHexString(n).toUpperCase();
                    new AlertDialog.Builder(this).setTitle("Base-N").setMessage(msg).setPositiveButton("OK",null).show();
                } catch(Exception ex){}
            }).setNegativeButton("Cancel",null).show();
        }
    }
    private void err(String msg) { if(display!=null) display.setText(msg); currentInput=""; isNewCalculation=true; toast(msg); }
    private void toast(String msg) { Toast.makeText(this,msg,Toast.LENGTH_SHORT).show(); }
    private String fmt(double v) {
        if(Double.isNaN(v)) return "Error"; if(Double.isInfinite(v)) return "Overflow";
        if(v==(long)v&&Math.abs(v)<1e15) return String.valueOf((long)v);
        return String.format(Locale.US,"%.10g",v).replaceAll("0+$","").replaceAll("\\.$","");
    }
    @Override public boolean onOptionsItemSelected(MenuItem item){if(item.getItemId()==android.R.id.home){finish();return true;}return super.onOptionsItemSelected(item);}
}