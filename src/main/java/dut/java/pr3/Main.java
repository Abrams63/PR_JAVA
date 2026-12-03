package dut.java.pr3;

import java.io.PrintStream;
import java.util.Scanner;

public class Main {
    static final String FINISHED = "Обробку запиту завершено.";

    private static final Calculator calculator = new Calculator();

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Калькулятор. Операції: +  -  *  /  sqrt. Для виходу введіть q.");

        while (true) {
            System.out.print("\nПерше число: ");
            String first = readLine(scanner);
            if (first == null || isExit(first)) {
                break;
            }
            System.out.print("Операція (+ - * / sqrt): ");
            String operation = readLine(scanner);
            if (operation == null) {
                break;
            }
            String second = "";
            if (!Calculator.isUnary(operation)) {
                System.out.print("Друге число: ");
                second = readLine(scanner);
                if (second == null) {
                    break;
                }
            }
            handleRequest(first, operation, second, System.out);
        }
        System.out.println("До побачення!");
    }

    static Double handleRequest(String first, String operation, String second, PrintStream out) {
        try {
            double a = InputParser.parseNumber(first);
            double b = Calculator.isUnary(operation) ? 0 : InputParser.parseNumber(second);
            double result = calculator.calculate(operation, a, b);
            out.println("Результат: " + format(result));
            return result;
        } catch (ArithmeticException e) {
            out.println("Помилка обчислення: " + e.getMessage());
        } catch (InvalidInputException e) {
            out.println("Некоректні вхідні дані: " + e.getMessage());
        } catch (RuntimeException e) {
            out.println("Непередбачена помилка: " + e);
        } finally {
            out.println(FINISHED);
        }
        return null;
    }

    private static String format(double value) {
        if (value == Math.rint(value) && Math.abs(value) < 1e15) {
            return String.valueOf((long) value);
        }
        return String.valueOf(value);
    }

    private static boolean isExit(String text) {
        String t = text.strip().toLowerCase();
        return t.equals("q") || t.equals("exit") || t.equals("вихід");
    }

    private static String readLine(Scanner scanner) {
        return scanner.hasNextLine() ? scanner.nextLine() : null;
    }
}
