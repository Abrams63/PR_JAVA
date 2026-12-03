package dut.java.pr4.concurrency;

import java.util.List;

public record DispatchReport(int processed, int failed, int skipped, List<String> errors, long millis) {
    public DispatchReport {
        errors = List.copyOf(errors);
    }

    public int total() {
        return processed + failed + skipped;
    }

    @Override
    public String toString() {
        return "Оброблено: " + processed + ", з помилкою: " + failed + ", пропущено: " + skipped
                + " (усього " + total() + ", " + millis + " мс)";
    }
}
