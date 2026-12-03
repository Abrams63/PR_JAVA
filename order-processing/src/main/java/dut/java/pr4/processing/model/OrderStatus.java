package dut.java.pr4.processing.model;

public enum OrderStatus {
    NEW("Нове"),
    PROCESSING("Обробляється"),
    COMPLETED("Виконане"),
    FAILED("Помилка");

    private final String title;

    OrderStatus(String title) {
        this.title = title;
    }

    @Override
    public String toString() {
        return title;
    }
}
