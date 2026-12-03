package dut.java.pr3;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MainTest {
    private final ByteArrayOutputStream buffer = new ByteArrayOutputStream();
    private final PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8);

    private String output() {
        return buffer.toString(StandardCharsets.UTF_8);
    }

    @Test
    void successfulRequest() {
        Double result = Main.handleRequest("6", "*", "7", out);

        assertEquals(42.0, result);
        assertTrue(output().contains("Результат: 42"));
        assertTrue(output().contains(Main.FINISHED));
    }

    @Test
    void divisionByZeroIsReported() {
        Double result = Main.handleRequest("5", "/", "0", out);

        assertNull(result);
        assertTrue(output().contains("Помилка обчислення"));
        assertTrue(output().contains(Main.FINISHED), "finally має виконатися і при помилці");
    }

    @Test
    void textInsteadOfNumberIsReported() {
        Double result = Main.handleRequest("п'ять", "+", "2", out);

        assertNull(result);
        assertTrue(output().contains("Некоректні вхідні дані"));
        assertTrue(output().contains("не є числом"));
        assertTrue(output().contains(Main.FINISHED));
    }

    @Test
    void negativeSqrtIsReported() {
        Double result = Main.handleRequest("-9", "sqrt", "", out);

        assertNull(result);
        assertTrue(output().contains("Некоректні вхідні дані"));
        assertTrue(output().contains(Main.FINISHED));
    }

    @Test
    void unknownOperationIsReported() {
        Main.handleRequest("1", "^", "2", out);

        assertTrue(output().contains("Невідома операція"));
        assertTrue(output().contains(Main.FINISHED));
    }

    @Test
    void finallyMessagePrintedExactlyOnce() {
        Main.handleRequest("1", "+", "1", out);

        String text = output();
        assertEquals(text.indexOf(Main.FINISHED), text.lastIndexOf(Main.FINISHED));
    }
}
