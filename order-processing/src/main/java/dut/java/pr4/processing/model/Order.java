package dut.java.pr4.processing.model;

import dut.java.pr4.processing.ProductTypeMismatchException;
import lombok.Builder;
import lombok.Getter;

import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

@Getter
public class Order<T extends Product> {
    private static final AtomicLong SEQUENCE = new AtomicLong(1);

    private final long id;
    private final T product;
    private final int quantity;
    private final String customer;
    @Getter(lombok.AccessLevel.NONE)
    private final AtomicReference<OrderStatus> status = new AtomicReference<>(OrderStatus.NEW);

    @Builder
    public Order(T product, int quantity, String customer) {
        this.id = SEQUENCE.getAndIncrement();
        this.product = product;
        this.quantity = quantity;
        this.customer = customer;
    }

    public OrderStatus getStatus() {
        return status.get();
    }

    public double getTotal() {
        return product == null ? 0 : product.getPrice() * quantity;
    }

    public boolean changeStatus(OrderStatus expected, OrderStatus next) {
        return status.compareAndSet(expected, next);
    }

    public boolean isOf(Class<? extends Product> type) {
        return type.isInstance(product);
    }

    @SuppressWarnings("unchecked")
    public <S extends Product> Order<S> as(Class<S> type) {
        if (!isOf(type)) {
            throw new ProductTypeMismatchException(type, product);
        }
        return (Order<S>) this;
    }

    @Override
    public String toString() {
        return "Замовлення #" + id + " [" + getStatus() + "] " + customer + ": " + product
                + " × " + quantity + " = " + String.format("%.2f", getTotal()) + " грн";
    }
}
