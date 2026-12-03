package dut.java.pr4.processing;

import lombok.Getter;

@Getter
public class ProductTypeMismatchException extends RuntimeException {
    private final Class<?> expectedType;
    private final Class<?> actualType;

    public ProductTypeMismatchException(Class<?> expectedType, Object actual) {
        super("Очікувався товар типу " + expectedType.getSimpleName() + ", отримано "
                + (actual == null ? "null" : actual.getClass().getSimpleName()));
        this.expectedType = expectedType;
        this.actualType = actual == null ? null : actual.getClass();
    }
}
