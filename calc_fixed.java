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
        setupButtons(); updateMode();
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
        b(R.id.btnSqrt, () -> wrapFunc("sqrt"));
        b(R.id.btnSquare, () -> append("^2"));
        b(R.id.btnInverse, () -> wrapFunc("inv"));
        b(R.id.btnAbs, () -> wrapFunc("abs"));
        b(R.id.btnSin, () -> wrapFunc("sin"));
        b(R.id.btnCos, () -> wrapFunc("cos"));
        b(R.id.btnTan, () -> wrapFunc("tan"));
        b(R.id.btnLog, () -> wrapFunc("log"));
        b(R.id.btnLn, () -> wrapFunc("ln"));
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
    // wrapFunc: wraps currentInput in function call then evaluates
    private void wrapFunc(String f) {
        if (currentInput.isEmpty()) { currentInput = "0"; isNewCalculation = false; }
        String expr;
        if (f.equals("inv")) {
            expr = "1/(" + (isNewCalculation ? fmt(lastAnswer) : currentInput) + ")";
        } else {
            expr = f + "(" + (isNewCalculation ? fmt(lastAnswer) : currentInput) + ")";
        }
        try {
            double result = evalExpr(expr);
            if (Double.isNaN(result) || Double.isInfinite(result)) { err("Math ERROR"); return; }
            if (historyDisplay != null) historyDisplay.setText(expr + " =");
            history.add(0, expr + " = " + fmt(result));
            if (history.size() > 20) history.remove(history.size()-1);
            lastAnswer = result; currentInput = fmt(result); isNewCalculation = true; updateDisplay();
        } catch (Exception e) { err("Math ERROR: " + e.getMessage()); }
    }
    private void updateDisplay() { if (display != null) display.setText(currentInput.isEmpty() ? "0" : currentInput); }
    private void updateMode() {
        if (txtMode != null) txtMode.setText(currentMode + "  " + (isDegree ? "DEG" : "RAD") + "  NORM1");
        if (txtMemory != null) txtMemory.setText(memory != 0 ? "M=" + fmt(memory) : "");
    }
    private void calculate() {
        if (currentInput.isEmpty()) return;
        try {
            double result = evalExpr(currentInput);
            if (Double.isNaN(result) || Double.isInfinite(result)) { err("Math ERROR"); return; }
            String entry = currentInput + " = " + fmt(result);
            history.add(0, entry); if (history.size() > 20) history.remove(history.size()-1);
            if (historyDisplay != null) historyDisplay.setText(currentInput + " =");
            lastAnswer = result; currentInput = fmt(result); isNewCalculation = true; updateDisplay();
        } catch (Exception e) { err("Syntax ERROR: " + e.getMessage()); }
    }
    private double evalExpr(String expr) {
        expr = expr.trim().replace("pi", "3.14159265358979");
        if (expr.contains(":")) { double r = 0; for (String p : expr.split(":")) r = evalExpr(p.trim()); return r; }
        return new ExpressionEvaluator(isDegree).eval(expr);
    }
    private double getDisplayValue() {
        if (currentInput.isEmpty()) return lastAnswer;
        try { return Double.parseDouble(currentInput); }
        catch (Exception e) { try { return evalExpr(currentInput); } catch (Exception e2) { return lastAnswer; } }
    }
    private void clearAll() { currentInput = ""; isNewCalculation = false; if (historyDisplay != null) historyDisplay.setText(""); updateDisplay(); }
    private void backspace() {
        if (!screenStack.isEmpty()) { currentInput = screenStack.pop(); updateDisplay(); return; }
        if (!currentInput.isEmpty()) { currentInput = currentInput.substring(0, currentInput.length()-1); updateDisplay(); }
    }
    private void percent() {
        try { double v = getDisplayValue(); currentInput = fmt(v/100); isNewCalculation = true; updateDisplay(); } catch (Exception e) {}
    }
    private void toggleSign() {
        try { double v = getDisplayValue(); currentInput = fmt(-v); updateDisplay(); }
        catch (Exception e) { currentInput = currentInput.startsWith("-") ? currentInput.substring(1) : "-"+currentInput; updateDisplay(); }
    }
    private void showFractionDialog() {
        EditText n = new EditText(this); n.setHint("Numerator"); n.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL|android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);
        EditText d = new EditText(this); d.setHint("Denominator"); d.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        android.widget.LinearLayout ll = new android.widget.LinearLayout(this); ll.setOrientation(android.widget.LinearLayout.VERTICAL); ll.setPadding(32,16,32,8); ll.addView(n); ll.addView(d);
        new AlertDialog.Builder(this).setTitle("Fraction a/b").setView(ll).setPositiveButton("Calculate", (x,y) -> {
            try {
                double nv = Double.parseDouble(n.getText().toString()), dv = Double.parseDouble(d.getText().toString());
                if (dv==0){err("Math ERROR: div by 0");return;}
                double r=nv/dv; currentInput=fmt(r); lastAnswer=r; isNewCalculation=true; updateDisplay();
                if (historyDisplay != null) historyDisplay.setText(nv+"/"+dv+" =");
            } catch (Exception e) { err("Syntax ERROR"); }
        }).setNegativeButton("Cancel", null).show();
    }
    private void showShiftMenu() {
        String[] opts = {"sin⁻¹ (asin)","cos⁻¹ (acos)","tan⁻¹ (atan)","10^x","e^x","x! factorial","nPr permutation","nCr combination","Toggle DEG/RAD","Hyperbolic sinh","Hyperbolic cosh","Hyperbolic tanh"};
        new AlertDialog.Builder(this).setTitle("SHIFT Functions").setItems(opts, (d,w) -> {
            double v = getDisplayValue();
            double r;
            try {
                switch(w) {
                    case 0: r=Math.asin(v); currentInput=fmt(isDegree?Math.toDegrees(r):r); lastAnswer=Double.parseDouble(currentInput); isNewCalculation=true; updateDisplay(); break;
                    case 1: r=Math.acos(v); currentInput=fmt(isDegree?Math.toDegrees(r):r); lastAnswer=Double.parseDouble(currentInput); isNewCalculation=true; updateDisplay(); break;
                    case 2: r=Math.atan(v); currentInput=fmt(isDegree?Math.toDegrees(r):r); lastAnswer=Double.parseDouble(currentInput); isNewCalculation=true; updateDisplay(); break;
                    case 3: r=Math.pow(10,v); currentInput=fmt(r); lastAnswer=r; isNewCalculation=true; updateDisplay(); break;
                    case 4: r=Math.exp(v); currentInput=fmt(r); lastAnswer=r; isNewCalculation=true; updateDisplay(); break;
                    case 5: if(v<0||v>20){err("Math ERROR");return;} r=factorial((int)v); currentInput=fmt(r); lastAnswer=r; isNewCalculation=true; updateDisplay(); break;
                    case 6: showPermCombDialog(true); return;
                    case 7: showPermCombDialog(false); return;
                    case 8: isDegree=!isDegree; updateMode(); toast(isDegree?"DEG mode":"RAD mode"); return;
                    case 9: r=Math.sinh(v); currentInput=fmt(r); lastAnswer=r; isNewCalculation=true; updateDisplay(); break;
                    case 10: r=Math.cosh(v); currentInput=fmt(r); lastAnswer=r; isNewCalculation=true; updateDisplay(); break;
                    case 11: r=Math.tanh(v); currentInput=fmt(r); lastAnswer=r; isNewCalculation=true; updateDisplay(); break;
                    default: return;
                }
            } catch(Exception e){ err("Math ERROR: "+e.getMessage()); }
        }).show();
    }
    private void showPermCombDialog(boolean isPerm) {
        EditText n=new EditText(this); n.setHint("n"); n.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        EditText r=new EditText(this); r.setHint("r"); r.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        android.widget.LinearLayout ll=new android.widget.LinearLayout(this); ll.setOrientation(android.widget.LinearLayout.VERTICAL); ll.setPadding(32,16,32,8); ll.addView(n); ll.addView(r);
        new AlertDialog.Builder(this).setTitle(isPerm?"nPr Permutation":"nCr Combination").setView(ll).setPositiveButton("Calculate",(d,w)->{
            try {
                int nv=Integer.parseInt(n.getText().toString()), rv=Integer.parseInt(r.getText().toString());
                if(rv>nv){err("Error: r > n");return;}
                double res=isPerm?factorial(nv)/factorial(nv-rv):factorial(nv)/(factorial(rv)*factorial(nv-rv));
                currentInput=fmt(res); lastAnswer=res; isNewCalculation=true; updateDisplay();
                toast((isPerm?"P(":"C(")+nv+","+rv+") = "+fmt(res));
            } catch(Exception e){err("Syntax ERROR");}
        }).setNegativeButton("Cancel",null).show();
    }
    private double factorial(int n) { if(n<=1)return 1; double r=1; for(int i=2;i<=n;i++) r*=i; return r; }
    private void showAlphaMenu() {
        String[] vars={"A","B","C","X","Y","M"};
        String[] items=new String[vars.length*2+1];
        for(int i=0;i<vars.length;i++) items[i]="Store ANS to "+vars[i]+" (="+fmt(variables.getOrDefault(vars[i],0.0))+")";
        for(int i=0;i<vars.length;i++) items[vars.length+i]="Recall "+vars[i]+" = "+fmt(variables.getOrDefault(vars[i],0.0));
        items[vars.length*2]="Clear All Variables";
        new AlertDialog.Builder(this).setTitle("Variable Memory A-M").setItems(items,(d,w)->{
            if(w<vars.length){variables.put(vars[w],lastAnswer);toast(vars[w]+"="+fmt(lastAnswer));}
            else if(w<vars.length*2){screenStack.push(currentInput);currentInput=fmt(variables.getOrDefault(vars[w-vars.length],0.0));isNewCalculation=true;updateDisplay();}
            else{variables.clear();variables.put("pi",Math.PI);variables.put("e",Math.E);toast("Variables cleared");}
        }).show();
    }
    private void showModeMenu() {
        String[] modes={"COMP - Standard Calculator","STAT - Statistics Mode","TABLE - Function Table","BASE-N - Number Base","EQN - Equation Solver","CMPLX - Complex Numbers"};
        new AlertDialog.Builder(this).setTitle("Calculator Mode").setItems(modes,(d,w)->{
            switch(w){
                case 0: currentMode="COMP"; updateMode(); toast("COMP mode"); break;
                case 1: currentMode="STAT"; updateMode(); showStatDialog(); break;
                case 2: currentMode="TABLE"; updateMode(); showTableDialog(); break;
                case 3: currentMode="BASE-N"; updateMode(); showBaseNDialog(); break;
                case 4: currentMode="EQN"; updateMode(); showSolveDialog(); break;
                case 5: currentMode="CMPLX"; updateMode(); showComplexDialog(); break;
            }
        }).show();
    }
    private void showCalcMenu() {
        String[] opts={"View History","Clear History","Scientific Constants","Unit Converter","Replay Last Calculation","Copy Result","Paste to Input"};
        new AlertDialog.Builder(this).setTitle("CALC Menu").setItems(opts,(d,w)->{
            switch(w){
                case 0: showHistory(); break;
                case 1: history.clear(); toast("History cleared"); break;
                case 2: showConstants(); break;
                case 3: showUnitConverter(); break;
                case 4: replayLast(); break;
                case 5:
                    android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
                    cm.setPrimaryClip(android.content.ClipData.newPlainText("result",currentInput));
                    toast("Copied: "+currentInput); break;
                case 6:
                    android.content.ClipboardManager cm2=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
                    if(cm2.hasPrimaryClip()&&cm2.getPrimaryClip()!=null){
                        String txt=cm2.getPrimaryClip().getItemAt(0).coerceToText(this).toString();
                        currentInput=txt; isNewCalculation=false; updateDisplay();
                    } break;
            }
        }).show();
    }
    private void showHistory() {
        if(history.isEmpty()){toast("No history yet");return;}
        new AlertDialog.Builder(this).setTitle("Calculation History").setItems(history.toArray(new String[0]),(d,w)->{
            String expr=history.get(w).split("=")[0].trim();
            screenStack.push(currentInput); currentInput=expr; isNewCalculation=false; updateDisplay();
            toast("Loaded: "+expr);
        }).show();
    }
    private void showConstants() {
        String[] names={"Speed of light c = 2.998e8 m/s","Planck h = 6.626e-34 J·s","Electron charge e = 1.602e-19 C","Avogadro Na = 6.022e23 /mol","Boltzmann k = 1.381e-23 J/K","Gravity g = 9.80665 m/s²","Pi π = 3.14159...","Euler e = 2.71828...","Golden ratio φ = 1.61803...","sqrt(2) = 1.41421..."};
        double[] vals={299792458,6.626e-34,1.602e-19,6.022e23,1.381e-23,9.80665,Math.PI,Math.E,1.6180339887,Math.sqrt(2)};
        new AlertDialog.Builder(this).setTitle("Scientific Constants").setItems(names,(d,w)->{
            screenStack.push(currentInput); currentInput=String.valueOf(vals[w]); isNewCalculation=true; updateDisplay();
            toast("Loaded: "+names[w].split("=")[0].trim());
        }).show();
    }
    private void showUnitConverter() {
        String[] cats={"Length","Mass","Temperature","Area","Volume","Speed","Energy","Pressure"};
        new AlertDialog.Builder(this).setTitle("Unit Converter").setItems(cats,(d,w)->showUnitConv(w)).show();
    }
    private void showUnitConv(int cat) {
        String[][] units={
            {"m","km","cm","mm","inch","foot","yard","mile"},
            {"kg","g","mg","lb","oz","ton"},
            {"°C to °F","°F to °C","°C to K","K to °C","°F to K","K to °F"},
            {"m²","km²","cm²","ft²","acre","hectare"},
            {"L","mL","m³","gallon (US)","cup","fl oz"},
            {"m/s","km/h","mph","knot","ft/s"},
            {"J","kJ","cal","kcal","Wh","eV"},
            {"Pa","kPa","MPa","bar","atm","psi"}
        };
        try {
            final double val=getDisplayValue();
            new AlertDialog.Builder(this).setTitle("From unit (val="+fmt(val)+")").setItems(units[cat],(d,f)->{
                new AlertDialog.Builder(this).setTitle("To unit").setItems(units[cat],(d2,t)->{
                    try {
                        double res=convUnit(cat,val,f,t);
                        currentInput=fmt(res); lastAnswer=res; isNewCalculation=true; updateDisplay();
                        toast(fmt(val)+" "+units[cat][f]+" = "+fmt(res)+" "+units[cat][t]);
                    } catch(Exception e){err("Conversion error");}
                }).show();
            }).show();
        } catch(Exception e){toast("Enter a number first");}
    }
    private double convUnit(int cat,double v,int f,int t) {
        if(cat==2) {
            double c;
            switch(f){case 0:c=v;break;case 1:c=(v-32)*5/9;break;case 2:c=v-273.15;break;case 3:c=v+273.15;break;case 4:c=(v-32)*5/9-273.15;break;case 5:c=v-273.15;break;default:c=v;}
            switch(t){case 0:return c;case 1:return c*9/5+32;case 2:return c+273.15;case 3:return c-273.15;case 4:return (c+273.15)*9/5+32;case 5:return c+273.15;default:return c;}
        }
        double[][] bases={
            {1,1000,0.01,0.001,0.0254,0.3048,0.9144,1609.344},
            {1,0.001,0.000001,0.453592,0.0283495,1000},
            {1,1,1,1,1,1},
            {1,1e6,0.0001,0.092903,4046.86,10000},
            {1,0.001,1000,3.78541,0.236588,0.0295735},
            {1,1/3.6,0.44704,0.514444,0.3048},
            {1,0.001,0.239006,0.000239,0.000278,6.242e18},
            {1,0.001,0.000001,0.00001,0.00000987,0.000145}
        };
        if(cat<bases.length&&f<bases[cat].length&&t<bases[cat].length) return v*bases[cat][f]/bases[cat][t];
        return v;
    }
    private void showComplexDialog() {
        EditText re=new EditText(this); re.setHint("Real part (a)"); re.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL|android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);
        EditText im=new EditText(this); im.setHint("Imaginary part (b)"); im.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL|android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);
        EditText re2=new EditText(this); re2.setHint("Real part 2 (c)"); re2.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL|android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);
        EditText im2=new EditText(this); im2.setHint("Imaginary part 2 (d)"); im2.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL|android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);
        android.widget.LinearLayout ll=new android.widget.LinearLayout(this); ll.setOrientation(android.widget.LinearLayout.VERTICAL); ll.setPadding(32,16,32,8);
        ll.addView(makeLabel("Number 1: a+bi")); ll.addView(re); ll.addView(im);
        ll.addView(makeLabel("Number 2: c+di")); ll.addView(re2); ll.addView(im2);
        String[] ops={"Add","Subtract","Multiply","Divide","Magnitude |z1|","Argument arg(z1)","Conjugate z1*"};
        new AlertDialog.Builder(this).setTitle("Complex Numbers").setView(ll).setItems(ops,(d,w)->{
            try {
                double a=parseOrZero(re.getText().toString()), bv=parseOrZero(im.getText().toString());
                double c=parseOrZero(re2.getText().toString()), dv=parseOrZero(im2.getText().toString());
                String result;
                switch(w){
                    case 0: result=fmtComplex(a+c,bv+dv); break;
                    case 1: result=fmtComplex(a-c,bv-dv); break;
                    case 2: result=fmtComplex(a*c-bv*dv,a*dv+bv*c); break;
                    case 3: double den=c*c+dv*dv; if(den==0){err("Div by 0");return;} result=fmtComplex((a*c+bv*dv)/den,(bv*c-a*dv)/den); break;
                    case 4: result="| z1 | = "+fmt(Math.sqrt(a*a+bv*bv)); break;
                    case 5: double arg=Math.atan2(bv,a); result="arg(z1) = "+fmt(isDegree?Math.toDegrees(arg):arg)+(isDegree?"°":"rad"); break;
                    case 6: result=fmtComplex(a,-bv)+" (conjugate)"; break;
                    default: return;
                }
                new AlertDialog.Builder(this).setTitle("Complex Result").setMessage(result).setPositiveButton("OK",null).show();
                lastAnswer=Math.sqrt(a*a+bv*bv); currentInput=fmt(lastAnswer); isNewCalculation=true; updateDisplay();
            } catch(Exception e){err("Error: "+e.getMessage());}
        }).show();
    }
    private String fmtComplex(double r, double i) { return fmt(r)+(i>=0?"+":"")+fmt(i)+"i"; }
    private double parseOrZero(String s) { try{return Double.parseDouble(s.trim());}catch(Exception e){return 0;} }
    private void replayLast() {
        if(history.isEmpty()){toast("No history");return;}
        String expr=history.get(0).split("=")[0].trim();
        screenStack.push(currentInput); currentInput=expr; isNewCalculation=false; updateDisplay();
        toast("Replaying: "+expr);
    }
    private double atX(String expr,double x) {
        try{ return evalExpr(expr.replace("x",String.valueOf(x)).replace("X",String.valueOf(x))); }
        catch(Exception e){return 0;}
    }
    private void showIntegralDialog() {
        EditText ex=new EditText(this); ex.setHint("f(x) e.g. x^2 or sin(x)");
        EditText lo=new EditText(this); lo.setHint("Lower bound a"); lo.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL|android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);
        EditText hi=new EditText(this); hi.setHint("Upper bound b"); hi.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL|android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);
        android.widget.LinearLayout ll=new android.widget.LinearLayout(this); ll.setOrientation(android.widget.LinearLayout.VERTICAL); ll.setPadding(32,16,32,8);
        ll.addView(makeLabel("∫ f(x) dx from a to b")); ll.addView(ex); ll.addView(lo); ll.addView(hi);
        new AlertDialog.Builder(this).setTitle("Definite Integral").setView(ll).setPositiveButton("Calculate",(d,w)->{
            try {
                double a=Double.parseDouble(lo.getText().toString()), b2=Double.parseDouble(hi.getText().toString());
                String fn=ex.getText().toString().trim();
                if(fn.isEmpty()){err("Enter f(x)");return;}
                double result=simpson(fn,a,b2,1000);
                String msg="∫("+fn+") dx\nfrom "+a+" to "+b2+"\n= "+fmt(result);
                new AlertDialog.Builder(this).setTitle("Integral Result").setMessage(msg).setPositiveButton("OK",null).show();
                lastAnswer=result; currentInput=fmt(result); isNewCalculation=true; updateDisplay();
            } catch(Exception e){err("Error: "+e.getMessage());}
        }).setNegativeButton("Cancel",null).show();
    }
    private double simpson(String fn,double a,double b,int n) {
        if(n%2!=0)n++; double h=(b-a)/n,sum=atX(fn,a)+atX(fn,b);
        for(int i=1;i<n;i++) sum+=(i%2==0?2:4)*atX(fn,a+i*h);
        return sum*h/3;
    }
    private void showDerivDialog() {
        EditText ex=new EditText(this); ex.setHint("f(x) e.g. x^2+3*x");
        EditText at=new EditText(this); at.setHint("At x ="); at.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL|android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);
        android.widget.LinearLayout ll=new android.widget.LinearLayout(this); ll.setOrientation(android.widget.LinearLayout.VERTICAL); ll.setPadding(32,16,32,8);
        ll.addView(makeLabel("Numerical derivative d/dx f(x)")); ll.addView(ex); ll.addView(at);
        new AlertDialog.Builder(this).setTitle("Derivative").setView(ll).setPositiveButton("Calculate",(d,w)->{
            try {
                double xv=Double.parseDouble(at.getText().toString()), h=1e-7;
                String fn=ex.getText().toString().trim();
                if(fn.isEmpty()){err("Enter f(x)");return;}
                double result=(atX(fn,xv+h)-atX(fn,xv-h))/(2*h);
                String msg="d/dx ["+fn+"]\nat x="+xv+"\n= "+fmt(result);
                new AlertDialog.Builder(this).setTitle("Derivative").setMessage(msg).setPositiveButton("OK",null).show();
                lastAnswer=result; currentInput=fmt(result); isNewCalculation=true; updateDisplay();
            } catch(Exception e){err("Error: "+e.getMessage());}
        }).setNegativeButton("Cancel",null).show();
    }
    private void showSolveDialog() {
        String[] types={"Linear: ax+b=0","Quadratic: ax²+bx+c=0","Cubic: ax³+bx²+cx+d=0","System 2x2","Numerical f(x)=0"};
        new AlertDialog.Builder(this).setTitle("Equation Solver").setItems(types,(d,w)->{
            switch(w){case 0:solveLin();break;case 1:solveQuad();break;case 2:solveCubic();break;case 3:solveSystem2x2();break;case 4:solveCust();break;}
        }).show();
    }
    private void solveLin() {
        EditText a=new EditText(this); a.setHint("a (coefficient of x)"); a.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL|android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);
        EditText b=new EditText(this); b.setHint("b (constant)"); b.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL|android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);
        android.widget.LinearLayout ll=new android.widget.LinearLayout(this); ll.setOrientation(android.widget.LinearLayout.VERTICAL); ll.setPadding(32,16,32,8);
        ll.addView(makeLabel("Solve: ax + b = 0")); ll.addView(a); ll.addView(b);
        new AlertDialog.Builder(this).setTitle("Linear Equation").setView(ll).setPositiveButton("Solve",(d,w)->{
            try {
                double av=Double.parseDouble(a.getText().toString()),bv=Double.parseDouble(b.getText().toString());
                if(av==0){err("a cannot be 0");return;}
                double x=-bv/av;
                lastAnswer=x; currentInput=fmt(x); isNewCalculation=true; updateDisplay();
                toast("x = "+fmt(x));
            } catch(Exception e){err("Syntax ERROR");}
        }).setNegativeButton("Cancel",null).show();
    }
    private void solveQuad() {
        android.widget.LinearLayout ll=new android.widget.LinearLayout(this); ll.setOrientation(android.widget.LinearLayout.VERTICAL); ll.setPadding(32,16,32,8);
        EditText a=new EditText(this); a.setHint("a"); EditText b=new EditText(this); b.setHint("b"); EditText c=new EditText(this); c.setHint("c");
        for(EditText et:new EditText[]{a,b,c}){et.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL|android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);}
        ll.addView(makeLabel("Solve: ax² + bx + c = 0")); ll.addView(a); ll.addView(b); ll.addView(c);
        new AlertDialog.Builder(this).setTitle("Quadratic Equation").setView(ll).setPositiveButton("Solve",(d,w)->{
            try {
                double av=Double.parseDouble(a.getText().toString()),bv=Double.parseDouble(b.getText().toString()),cv=Double.parseDouble(c.getText().toString());
                double disc=bv*bv-4*av*cv;
                String msg="a="+av+", b="+bv+", c="+cv+"\nDiscriminant = "+fmt(disc)+"\n\n";
                if(disc<0) msg+="No real solutions\nComplex: x = "+fmtComplex(-bv/(2*av),Math.sqrt(-disc)/(2*av));
                else if(disc==0) msg+="One solution:\nx = "+fmt(-bv/(2*av));
                else msg+="Two solutions:\nx1 = "+fmt((-bv+Math.sqrt(disc))/(2*av))+"\nx2 = "+fmt((-bv-Math.sqrt(disc))/(2*av));
                new AlertDialog.Builder(this).setTitle("Quadratic Solution").setMessage(msg).setPositiveButton("OK",null).show();
                if(disc>=0){lastAnswer=(-bv+Math.sqrt(disc))/(2*av);currentInput=fmt(lastAnswer);isNewCalculation=true;updateDisplay();}
            } catch(Exception e){err("Syntax ERROR");}
        }).setNegativeButton("Cancel",null).show();
    }
    private void solveCubic() {
        android.widget.LinearLayout ll=new android.widget.LinearLayout(this); ll.setOrientation(android.widget.LinearLayout.VERTICAL); ll.setPadding(32,16,32,8);
        EditText a=new EditText(this); a.setHint("a"); EditText b=new EditText(this); b.setHint("b"); EditText c=new EditText(this); c.setHint("c"); EditText e2=new EditText(this); e2.setHint("d");
        for(EditText et:new EditText[]{a,b,c,e2}) et.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL|android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);
        ll.addView(makeLabel("Solve: ax³ + bx² + cx + d = 0")); ll.addView(a); ll.addView(b); ll.addView(c); ll.addView(e2);
        new AlertDialog.Builder(this).setTitle("Cubic Equation").setView(ll).setPositiveButton("Solve",(d,w)->{
            try {
                // Numerical root finding using Newton-Raphson for cubic
                double av=Double.parseDouble(a.getText().toString()),bv=Double.parseDouble(b.getText().toString()),cv=Double.parseDouble(c.getText().toString()),dv=Double.parseDouble(e2.getText().toString());
                String fn="("+av+")*x^3+("+bv+")*x^2+("+cv+")*x+("+dv+")";
                double x1=newtonRaphson(fn,1),x2=newtonRaphson(fn,-1),x3=newtonRaphson(fn,10);
                String msg="Approximate roots:\nx1 ≈ "+fmt(x1)+"\nx2 ≈ "+fmt(x2)+"\nx3 ≈ "+fmt(x3)+"\n(Numerical approximation)";
                new AlertDialog.Builder(this).setTitle("Cubic Solution").setMessage(msg).setPositiveButton("OK",null).show();
            } catch(Exception e){err("Error: "+e.getMessage());}
        }).setNegativeButton("Cancel",null).show();
    }
    private double newtonRaphson(String fn, double x0) {
        double x=x0,h=1e-7;
        for(int i=0;i<200;i++){double fx=atX(fn,x),dfx=(atX(fn,x+h)-atX(fn,x-h))/(2*h);if(Math.abs(dfx)<1e-15)break;x=x-fx/dfx;if(Math.abs(fx)<1e-12)break;}
        return x;
    }
    private void solveSystem2x2() {
        android.widget.LinearLayout ll=new android.widget.LinearLayout(this); ll.setOrientation(android.widget.LinearLayout.VERTICAL); ll.setPadding(32,16,32,8);
        EditText a1=new EditText(this); a1.setHint("a1 (coeff x, eq1)");
        EditText b1=new EditText(this); b1.setHint("b1 (coeff y, eq1)");
        EditText c1=new EditText(this); c1.setHint("c1 (constant, eq1)");
        EditText a2=new EditText(this); a2.setHint("a2 (coeff x, eq2)");
        EditText b2=new EditText(this); b2.setHint("b2 (coeff y, eq2)");
        EditText c2=new EditText(this); c2.setHint("c2 (constant, eq2)");
        for(EditText et:new EditText[]{a1,b1,c1,a2,b2,c2}) et.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL|android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);
        ll.addView(makeLabel("a1*x + b1*y = c1")); ll.addView(a1); ll.addView(b1); ll.addView(c1);
        ll.addView(makeLabel("a2*x + b2*y = c2")); ll.addView(a2); ll.addView(b2); ll.addView(c2);
        new AlertDialog.Builder(this).setTitle("System of 2 Equations").setView(new android.widget.ScrollView(this){{addView(ll);}}).setPositiveButton("Solve",(d,w)->{
            try {
                double av1=Double.parseDouble(a1.getText().toString()),bv1=Double.parseDouble(b1.getText().toString()),cv1=Double.parseDouble(c1.getText().toString());
                double av2=Double.parseDouble(a2.getText().toString()),bv2=Double.parseDouble(b2.getText().toString()),cv2=Double.parseDouble(c2.getText().toString());
                double det=av1*bv2-av2*bv1;
                if(Math.abs(det)<1e-12){new AlertDialog.Builder(this).setTitle("Result").setMessage("No unique solution (det=0)").setPositiveButton("OK",null).show();return;}
                double x=(cv1*bv2-cv2*bv1)/det, y=(av1*cv2-av2*cv1)/det;
                String msg="x = "+fmt(x)+"\ny = "+fmt(y);
                new AlertDialog.Builder(this).setTitle("System Solution").setMessage(msg).setPositiveButton("OK",null).show();
                lastAnswer=x; currentInput=fmt(x); isNewCalculation=true; updateDisplay();
            } catch(Exception e){err("Syntax ERROR");}
        }).setNegativeButton("Cancel",null).show();
    }
    private void solveCust() {
        EditText ex=new EditText(this); ex.setHint("f(x) e.g. x^3-2*x-5");
        EditText guess=new EditText(this); guess.setHint("Initial guess x0 (default=1)"); guess.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL|android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);
        android.widget.LinearLayout ll=new android.widget.LinearLayout(this); ll.setOrientation(android.widget.LinearLayout.VERTICAL); ll.setPadding(32,16,32,8);
        ll.addView(makeLabel("Find x where f(x) = 0")); ll.addView(ex); ll.addView(guess);
        new AlertDialog.Builder(this).setTitle("Solve f(x)=0").setView(ll).setPositiveButton("Solve",(d,w)->{
            try {
                String fn=ex.getText().toString().trim();
                double x0=guess.getText().toString().isEmpty()?1:Double.parseDouble(guess.getText().toString());
                double x=newtonRaphson(fn,x0);
                lastAnswer=x; currentInput=fmt(x); isNewCalculation=true; updateDisplay();
                double check=atX(fn,x);
                toast("x ≈ "+fmt(x)+" (f(x)="+fmt(check)+")");
            } catch(Exception e){err("Error: "+e.getMessage());}
        }).setNegativeButton("Cancel",null).show();
    }
    private void showMatrixDialog() {
        String[] opts={"2x2 Determinant","3x3 Determinant","2x2 Inverse","2x2 Add/Multiply","2x2 Eigenvalues"};
        new AlertDialog.Builder(this).setTitle("Matrix Calculations").setItems(opts,(d,w)->{
            switch(w){case 0:matrix2x2det();break;case 1:matrix3x3det();break;case 2:matrix2x2inv();break;case 3:matrix2x2ops();break;case 4:matrix2x2eigen();break;}
        }).show();
    }
    private EditText[] makeMatrixInputs(android.widget.LinearLayout ll, int n, String prefix) {
        EditText[] v=new EditText[n*n];
        for(int i=0;i<n*n;i++){v[i]=new EditText(this);v[i].setHint(prefix+"["+i/n+"]["+i%n+"]");v[i].setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL|android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);ll.addView(v[i]);}
        return v;
    }
    private void matrix2x2det() {
        android.widget.LinearLayout ll=new android.widget.LinearLayout(this); ll.setOrientation(android.widget.LinearLayout.VERTICAL); ll.setPadding(32,16,32,8); ll.addView(makeLabel("Matrix [[a,b],[c,d]]"));
        EditText[] v=makeMatrixInputs(ll,2,"");
        new AlertDialog.Builder(this).setTitle("2x2 Determinant").setView(ll).setPositiveButton("Calculate",(d,w)->{
            try {
                double a=p(v[0]),b=p(v[1]),c=p(v[2]),e=p(v[3]);
                double det=a*e-b*c;
                lastAnswer=det; currentInput=fmt(det); isNewCalculation=true; updateDisplay();
                toast("det = "+fmt(det));
            } catch(Exception e){err("Syntax ERROR");}
        }).setNegativeButton("Cancel",null).show();
    }
    private void matrix3x3det() {
        android.widget.LinearLayout ll=new android.widget.LinearLayout(this); ll.setOrientation(android.widget.LinearLayout.VERTICAL); ll.setPadding(32,16,32,8); ll.addView(makeLabel("3x3 Matrix"));
        EditText[] v=makeMatrixInputs(ll,3,"");
        new AlertDialog.Builder(this).setTitle("3x3 Determinant").setView(new android.widget.ScrollView(this){{addView(ll);}}).setPositiveButton("Calculate",(d,w)->{
            try {
                double[][] m=new double[3][3]; for(int i=0;i<9;i++) m[i/3][i%3]=p(v[i]);
                double det=m[0][0]*(m[1][1]*m[2][2]-m[1][2]*m[2][1])-m[0][1]*(m[1][0]*m[2][2]-m[1][2]*m[2][0])+m[0][2]*(m[1][0]*m[2][1]-m[1][1]*m[2][0]);
                lastAnswer=det; currentInput=fmt(det); isNewCalculation=true; updateDisplay();
                toast("det = "+fmt(det));
            } catch(Exception e){err("Syntax ERROR");}
        }).setNegativeButton("Cancel",null).show();
    }
    private void matrix2x2inv() {
        android.widget.LinearLayout ll=new android.widget.LinearLayout(this); ll.setOrientation(android.widget.LinearLayout.VERTICAL); ll.setPadding(32,16,32,8); ll.addView(makeLabel("Matrix [[a,b],[c,d]]"));
        EditText[] v=makeMatrixInputs(ll,2,"");
        new AlertDialog.Builder(this).setTitle("2x2 Inverse").setView(ll).setPositiveButton("Calculate",(d,w)->{
            try {
                double a=p(v[0]),b=p(v[1]),c=p(v[2]),e=p(v[3]);
                double det=a*e-b*c;
                if(Math.abs(det)<1e-12){err("Singular matrix (det=0)");return;}
                String msg="det = "+fmt(det)+"\n\nInverse = 1/"+fmt(det)+" *\n[["+fmt(e)+", "+fmt(-b)+"]\n ["+fmt(-c)+", "+fmt(a)+"]]"+"\n\n= [["+fmt(e/det)+", "+fmt(-b/det)+"]\n   ["+fmt(-c/det)+", "+fmt(a/det)+"]]";
                new AlertDialog.Builder(this).setTitle("2x2 Inverse").setMessage(msg).setPositiveButton("OK",null).show();
            } catch(Exception e){err("Syntax ERROR");}
        }).setNegativeButton("Cancel",null).show();
    }
    private void matrix2x2ops() {
        android.widget.LinearLayout ll=new android.widget.LinearLayout(this); ll.setOrientation(android.widget.LinearLayout.VERTICAL); ll.setPadding(32,16,32,8);
        ll.addView(makeLabel("Matrix A:")); EditText[] va=makeMatrixInputs(ll,2,"A");
        ll.addView(makeLabel("Matrix B:")); EditText[] vb=makeMatrixInputs(ll,2,"B");
        String[] ops={"A+B","A-B","A*B","A*scalar"};
        new AlertDialog.Builder(this).setTitle("Matrix Operations").setView(new android.widget.ScrollView(this){{addView(ll);}}).setItems(ops,(d,w)->{
            try {
                double a1=p(va[0]),a2=p(va[1]),a3=p(va[2]),a4=p(va[3]);
                double b1=p(vb[0]),b2=p(vb[1]),b3=p(vb[2]),b4=p(vb[3]);
                String msg;
                switch(w){
                    case 0: msg="A+B =\n[["+fmt(a1+b1)+", "+fmt(a2+b2)+"]\n ["+fmt(a3+b3)+", "+fmt(a4+b4)+"]]"; break;
                    case 1: msg="A-B =\n[["+fmt(a1-b1)+", "+fmt(a2-b2)+"]\n ["+fmt(a3-b3)+", "+fmt(a4-b4)+"]]"; break;
                    case 2: msg="A*B =\n[["+fmt(a1*b1+a2*b3)+", "+fmt(a1*b2+a2*b4)+"]\n ["+fmt(a3*b1+a4*b3)+", "+fmt(a3*b2+a4*b4)+"]]"; break;
                    case 3: msg="A*"+fmt(b1)+" =\n[["+fmt(a1*b1)+", "+fmt(a2*b1)+"]\n ["+fmt(a3*b1)+", "+fmt(a4*b1)+"]]"; break;
                    default: return;
                }
                new AlertDialog.Builder(this).setTitle("Matrix Result").setMessage(msg).setPositiveButton("OK",null).show();
            } catch(Exception e){err("Error: "+e.getMessage());}
        }).show();
    }
    private void matrix2x2eigen() {
        android.widget.LinearLayout ll=new android.widget.LinearLayout(this); ll.setOrientation(android.widget.LinearLayout.VERTICAL); ll.setPadding(32,16,32,8); ll.addView(makeLabel("Matrix [[a,b],[c,d]]"));
        EditText[] v=makeMatrixInputs(ll,2,"");
        new AlertDialog.Builder(this).setTitle("2x2 Eigenvalues").setView(ll).setPositiveButton("Calculate",(d,w)->{
            try {
                double a=p(v[0]),b=p(v[1]),c=p(v[2]),e=p(v[3]);
                double trace=a+e, det=a*e-b*c;
                double disc=trace*trace-4*det;
                String msg="trace = "+fmt(trace)+"\ndet = "+fmt(det)+"\nDisc = "+fmt(disc)+"\n\n";
                if(disc>=0){msg+="λ1 = "+fmt((trace+Math.sqrt(disc))/2)+"\nλ2 = "+fmt((trace-Math.sqrt(disc))/2);}
                else{msg+="Complex eigenvalues:\nλ = "+fmtComplex(trace/2,Math.sqrt(-disc)/2)+"\nλ* = "+fmtComplex(trace/2,-Math.sqrt(-disc)/2);}
                new AlertDialog.Builder(this).setTitle("Eigenvalues").setMessage(msg).setPositiveButton("OK",null).show();
            } catch(Exception e){err("Syntax ERROR");}
        }).setNegativeButton("Cancel",null).show();
    }
    private double p(EditText et) { try{return Double.parseDouble(et.getText().toString().trim());}catch(Exception e){return 0;} }
    private void showStatDialog() {
        EditText inp=new EditText(this); inp.setHint("Values separated by commas e.g. 1,2,3,4,5");
        new AlertDialog.Builder(this).setTitle("Statistical Calculations").setView(inp).setPositiveButton("Calculate",(d,w)->{
            try {
                String[] parts=inp.getText().toString().split(",");
                double[] data=new double[parts.length];
                for(int i=0;i<parts.length;i++) data[i]=Double.parseDouble(parts[i].trim());
                double sum=0,mean,variance=0,sd,min=data[0],max=data[0];
                for(double x:data){sum+=x;if(x<min)min=x;if(x>max)max=x;}
                mean=sum/data.length;
                for(double x:data) variance+=(x-mean)*(x-mean);
                variance/=data.length; sd=Math.sqrt(variance);
                double median=getMedian(data.clone());
                String msg="n = "+data.length+"\nSum = "+fmt(sum)+"\nMean = "+fmt(mean)+"\nMedian = "+fmt(median)+"\nStd Dev (σ) = "+fmt(sd)+"\nVariance = "+fmt(variance)+"\nMin = "+fmt(min)+"\nMax = "+fmt(max)+"\nRange = "+fmt(max-min);
                new AlertDialog.Builder(this).setTitle("Statistics Results").setMessage(msg).setPositiveButton("OK",null).show();
                lastAnswer=mean; currentInput=fmt(mean); isNewCalculation=true; updateDisplay();
            } catch(Exception e){err("Error: check input format");}
        }).setNegativeButton("Cancel",null).show();
    }
    private double getMedian(double[] data) {
        java.util.Arrays.sort(data);
        int n=data.length;
        return n%2==0?(data[n/2-1]+data[n/2])/2:data[n/2];
    }
    private void showTableDialog() {
        EditText ex=new EditText(this); ex.setHint("f(x) e.g. x^2 or sin(x)");
        EditText st=new EditText(this); st.setHint("Start x"); st.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL|android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);
        EditText en=new EditText(this); en.setHint("End x"); en.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL|android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);
        EditText sp=new EditText(this); sp.setHint("Step (e.g. 1 or 0.5)"); sp.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        android.widget.LinearLayout ll=new android.widget.LinearLayout(this); ll.setOrientation(android.widget.LinearLayout.VERTICAL); ll.setPadding(32,16,32,8);
        ll.addView(makeLabel("Generate table y = f(x)")); ll.addView(ex); ll.addView(st); ll.addView(en); ll.addView(sp);
        new AlertDialog.Builder(this).setTitle("Function Table").setView(ll).setPositiveButton("Generate",(d,w)->{
            try {
                double s=Double.parseDouble(st.getText().toString()),e2=Double.parseDouble(en.getText().toString()),step=Double.parseDouble(sp.getText().toString());
                String fn=ex.getText().toString().trim();
                if(fn.isEmpty()){err("Enter f(x)");return;}
                if(step<=0||s>e2){err("Invalid range");return;}
                int maxRows=20;
                StringBuilder sb=new StringBuilder("x\t\tf(x)\n");
                sb.append("----\t\t----\n");
                int count=0;
                for(double x=s;x<=e2+step/2&&count<maxRows;x+=step,count++) sb.append(fmt(x)).append("\t\t").append(fmt(atX(fn,x))).append("\n");
                if((e2-s)/step>maxRows) sb.append("... (showing first "+maxRows+" rows)");
                new AlertDialog.Builder(this).setTitle("y = "+fn).setMessage(sb.toString()).setPositiveButton("OK",null).show();
            } catch(Exception e){err("Error: "+e.getMessage());}
        }).setNegativeButton("Cancel",null).show();
    }
    private void showBaseNDialog() {
        String[] opts={"Decimal to all bases","Binary to Decimal","Octal to Decimal","Hex to Decimal","Enter number for conversion"};
        new AlertDialog.Builder(this).setTitle("Base-N Conversion").setItems(opts,(d,w)->{
            if(w==0){
                try {
                    long val=(long)getDisplayValue();
                    String msg="Decimal: "+val+"\nBinary:  "+Long.toBinaryString(val)+"\nOctal:   "+Long.toOctalString(val)+"\nHex:     "+Long.toHexString(val).toUpperCase()+"\n\nAs signed 32-bit: "+Integer.toBinaryString((int)val);
                    new AlertDialog.Builder(this).setTitle("Base-N: "+val).setMessage(msg).setPositiveButton("OK",null).show();
                } catch(Exception e){err("Enter integer first");}
            } else {
                EditText inp=new EditText(this); int[] bases={0,2,8,16,10};
                inp.setHint(w==1?"Binary (e.g. 1010)":w==2?"Octal (e.g. 17)":w==3?"Hex (e.g. FF)":"Number to convert");
                new AlertDialog.Builder(this).setTitle(opts[w]).setView(inp).setPositiveButton("Convert",(d2,w2)->{
                    try {
                        long n=Long.parseLong(inp.getText().toString().trim(), w<4?bases[w]:10);
                        String msg="Decimal: "+n+"\nBinary:  "+Long.toBinaryString(n)+"\nOctal:   "+Long.toOctalString(n)+"\nHex:     "+Long.toHexString(n).toUpperCase();
                        new AlertDialog.Builder(this).setTitle("Base-N").setMessage(msg).setPositiveButton("OK",null).show();
                        lastAnswer=n; currentInput=String.valueOf(n); isNewCalculation=true; updateDisplay();
                    } catch(Exception e){err("Invalid input for base "+bases[w]);}
                }).setNegativeButton("Cancel",null).show();
            }
        }).show();
    }
    private void err(String msg) { if(display!=null) display.setText(msg); currentInput=""; isNewCalculation=true; toast(msg); }
    private void toast(String msg) { Toast.makeText(this,msg,Toast.LENGTH_SHORT).show(); }
    private TextView makeLabel(String t){TextView tv=new TextView(this);tv.setText(t);tv.setTextColor(0xFF212121);tv.setPadding(0,8,0,2);tv.setTypeface(null,android.graphics.Typeface.BOLD);return tv;}
    private String fmt(double v) {
        if(Double.isNaN(v)) return "Error"; if(Double.isInfinite(v)) return v>0?"Overflow":"-Overflow";
        if(v==(long)v&&Math.abs(v)<1e15) return String.valueOf((long)v);
        return String.format(Locale.US,"%.10g",v).replaceAll("0+$","").replaceAll("\\.$","");
    }
    @Override public boolean onOptionsItemSelected(MenuItem item){if(item.getItemId()==android.R.id.home){finish();return true;}return super.onOptionsItemSelected(item);}
}