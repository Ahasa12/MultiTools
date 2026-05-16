package com.example.tool.tools.calculator;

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
