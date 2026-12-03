package dut.java.pr4.app;

import dut.java.pr4.processing.model.Electronics;

final class OrderHandlers {
    private OrderHandlers() {
    }

    static String checkWarranty(Electronics item) {
        return "тест пройдено, гарантійний талон на " + item.getWarrantyMonths() + " міс. (" + item.getBrand() + ")";
    }
}
