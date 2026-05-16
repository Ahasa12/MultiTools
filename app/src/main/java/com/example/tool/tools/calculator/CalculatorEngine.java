package com.example.tool.tools.calculator;

public class CalculatorEngine {
    private double firstOperand;
    private double secondOperand;
    private String operation;
    
    public CalculatorEngine() {
        reset();
    }
    
    public void reset() {
        firstOperand = 0;
        secondOperand = 0;
        operation = "";
    }
    
    public double calculate() {
        switch (operation) {
            case "+":
                return firstOperand + secondOperand;
            case "-":
                return firstOperand - secondOperand;
            case "*":
                return firstOperand * secondOperand;
            case "/":
                if (secondOperand != 0) {
                    return firstOperand / secondOperand;
                } else {
                    throw new ArithmeticException("Division by zero");
                }
            default:
                return firstOperand;
        }
    }
    
    // Getters and Setters
    public double getFirstOperand() { return firstOperand; }
    public void setFirstOperand(double firstOperand) { this.firstOperand = firstOperand; }
    
    public double getSecondOperand() { return secondOperand; }
    public void setSecondOperand(double secondOperand) { this.secondOperand = secondOperand; }
    
    public String getOperation() { return operation; }
    public void setOperation(String operation) { this.operation = operation; }
}









