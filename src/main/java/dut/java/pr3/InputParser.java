package dut.java.pr3;

public final class InputParser {
    private InputParser() {
    }

    public static double parseNumber(String text) throws InvalidInputException {
        if (text == null || text.isBlank()) {
            throw new InvalidInputException("Число не введено");
        }
        String normalized = text.strip().replace(',', '.');
        try {
            double value = Double.parseDouble(normalized);
            if (Double.isNaN(value) || Double.isInfinite(value)) {
                throw new InvalidInputException("\"" + text.strip() + "\" не є скінченним числом");
            }
            return value;
        } catch (NumberFormatException e) {
            throw new InvalidInputException("\"" + text.strip() + "\" не є числом", e);
        }
    }
}
