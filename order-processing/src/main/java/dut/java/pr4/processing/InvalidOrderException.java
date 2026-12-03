package dut.java.pr4.processing;

public class InvalidOrderException extends OrderProcessingException {
    public InvalidOrderException(String message) {
        super(message);
    }
}
