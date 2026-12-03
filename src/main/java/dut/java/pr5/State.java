package dut.java.pr5;

public enum State {
    S0("0"),
    S1("1"),
    S2("2"),
    S3("3"),
    F("F");

    private final String label;

    State(String label) {
        this.label = label;
    }

    public static State fromLabel(String label) {
        for (State state : values()) {
            if (state.label.equals(label)) {
                return state;
            }
        }
        throw new IllegalArgumentException("Невідомий стан: " + label);
    }

    @Override
    public String toString() {
        return label;
    }
}
