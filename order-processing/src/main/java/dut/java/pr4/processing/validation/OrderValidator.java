package dut.java.pr4.processing.validation;

import dut.java.pr4.processing.InvalidOrderException;
import dut.java.pr4.processing.model.Order;

public final class OrderValidator {
    private OrderValidator() {
    }

    public static void validate(Order<?> order) throws InvalidOrderException {
        if (order == null) {
            throw new InvalidOrderException("Замовлення відсутнє (null)");
        }
        if (order.getProduct() == null) {
            throw new InvalidOrderException("Замовлення #" + order.getId() + " не містить товару");
        }
        if (order.getQuantity() <= 0) {
            throw new InvalidOrderException("Замовлення #" + order.getId()
                    + ": кількість має бути додатною, отримано " + order.getQuantity());
        }
        if (order.getProduct().getPrice() <= 0) {
            throw new InvalidOrderException("Замовлення #" + order.getId()
                    + ": ціна товару має бути додатною");
        }
        if (order.getCustomer() == null || order.getCustomer().isBlank()) {
            throw new InvalidOrderException("Замовлення #" + order.getId() + ": не вказано покупця");
        }
    }
}
