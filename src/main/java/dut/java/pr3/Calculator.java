package dut.java.pr3;

public class Calculator {
    public double add(double a, double b) throws InvalidInputException {
        validate(a, b);
        return checkResult(a + b);
    }

    public double subtract(double a, double b) throws InvalidInputException {
        validate(a, b);
        return checkResult(a - b);
    }

    public double multiply(double a, double b) throws InvalidInputException {
        validate(a, b);
        return checkResult(a * b);
    }

    public double divide(double a, double b) throws InvalidInputException {
        validate(a, b);
        if (b == 0) {
            throw new ArithmeticException("Ділення на нуль неможливе");
        }
        return checkResult(a / b);
    }

    public double sqrt(double a) throws InvalidInputException {
        validate(a);
        if (a < 0) {
            throw new InvalidInputException("Квадратний корінь з від'ємного числа (" + a + ") не визначений");
        }
        return Math.sqrt(a);
    }

    public double calculate(String operation, double a, double b) throws InvalidInputException {
        if (operation == null) {
            throw new InvalidInputException("Операцію не задано");
        }
        switch (operation.strip().toLowerCase()) {
            case "+":
                return add(a, b);
            case "-":
                return subtract(a, b);
            case "*":
                return multiply(a, b);
            case "/":
                return divide(a, b);
            case "sqrt":
                return sqrt(a);
            default:
                throw new InvalidInputException("Невідома операція: \"" + operation + "\"");
        }
    }

    public static boolean isUnary(String operation) {
        return operation != null && operation.strip().equalsIgnoreCase("sqrt");
    }

    private static void validate(double... values) throws InvalidInputException {
        for (double v : values) {
            if (Double.isNaN(v) || Double.isInfinite(v)) {
                throw new InvalidInputException("Некоректне число: " + v);
            }
        }
    }

    private static double checkResult(double result) {
        if (Double.isInfinite(result)) {
            throw new ArithmeticException("Результат завеликий (переповнення double)");
        }
        return result;
    }
}
