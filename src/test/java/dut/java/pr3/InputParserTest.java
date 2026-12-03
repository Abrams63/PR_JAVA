package dut.java.pr3;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InputParserTest {
    @Test
    void parsesValidNumbers() throws InvalidInputException {
        assertEquals(42.0, InputParser.parseNumber("42"));
        assertEquals(-2.5, InputParser.parseNumber(" -2.5 "));
        assertEquals(2.5, InputParser.parseNumber("2,5"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc", "два", "1.2.3", "12a", "--5"})
    void textInsteadOfNumberThrowsInvalidInput(String text) {
        InvalidInputException e = assertThrows(InvalidInputException.class, () -> InputParser.parseNumber(text));
        assertInstanceOf(NumberFormatException.class, e.getCause());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void emptyInputThrowsInvalidInput(String text) {
        assertThrows(InvalidInputException.class, () -> InputParser.parseNumber(text));
    }

    @Test
    void nullThrowsInvalidInput() {
        assertThrows(InvalidInputException.class, () -> InputParser.parseNumber(null));
    }

    @ParameterizedTest
    @ValueSource(strings = {"NaN", "Infinity", "-Infinity"})
    void nonFiniteValuesThrowInvalidInput(String text) {
        assertThrows(InvalidInputException.class, () -> InputParser.parseNumber(text));
    }
}
