package dut.java.pr3;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CalculatorTest {
    private final Calculator calculator = new Calculator();

    @Test
    void add() throws InvalidInputException {
        assertEquals(5.5, calculator.add(2, 3.5));
    }

    @Test
    void subtract() throws InvalidInputException {
        assertEquals(-1.0, calculator.subtract(2, 3));
    }

    @Test
    void multiply() throws InvalidInputException {
        assertEquals(-7.5, calculator.multiply(2.5, -3));
    }

    @Test
    void divide() throws InvalidInputException {
        assertEquals(2.5, calculator.divide(5, 2));
    }

    @Test
    void sqrt() throws InvalidInputException {
        assertEquals(3.0, calculator.sqrt(9));
        assertEquals(0.0, calculator.sqrt(0));
    }

    @Test
    void divideByZeroThrowsArithmeticException() {
        ArithmeticException e = assertThrows(ArithmeticException.class, () -> calculator.divide(10, 0));
        assertTrue(e.getMessage().contains("нуль"));
    }

    @Test
    void divideByNegativeZeroThrowsArithmeticException() {
        assertThrows(ArithmeticException.class, () -> calculator.divide(10, -0.0));
    }

    @Test
    void divideByZeroViaCalculate() {
        assertThrows(ArithmeticException.class, () -> calculator.calculate("/", 1, 0));
    }

    @Test
    void sqrtOfNegativeThrowsInvalidInput() {
        InvalidInputException e = assertThrows(InvalidInputException.class, () -> calculator.sqrt(-4));
        assertTrue(e.getMessage().contains("від'ємного"));
    }

    @Test
    void nanArgumentThrowsInvalidInput() {
        assertThrows(InvalidInputException.class, () -> calculator.add(Double.NaN, 1));
        assertThrows(InvalidInputException.class, () -> calculator.divide(1, Double.NaN));
    }

    @Test
    void infiniteArgumentThrowsInvalidInput() {
        assertThrows(InvalidInputException.class, () -> calculator.multiply(Double.POSITIVE_INFINITY, 2));
        assertThrows(InvalidInputException.class, () -> calculator.sqrt(Double.POSITIVE_INFINITY));
    }

    @Test
    void unknownOperationThrowsInvalidInput() {
        assertThrows(InvalidInputException.class, () -> calculator.calculate("%", 1, 2));
        assertThrows(InvalidInputException.class, () -> calculator.calculate(null, 1, 2));
    }

    @Test
    void overflowThrowsArithmeticException() {
        assertThrows(ArithmeticException.class, () -> calculator.multiply(Double.MAX_VALUE, 2));
    }

    @Test
    void calculateDispatchesOperations() throws InvalidInputException {
        assertEquals(7.0, calculator.calculate("+", 3, 4));
        assertEquals(-1.0, calculator.calculate(" - ", 3, 4));
        assertEquals(12.0, calculator.calculate("*", 3, 4));
        assertEquals(4.0, calculator.calculate("SQRT", 16, 0));
    }
}
