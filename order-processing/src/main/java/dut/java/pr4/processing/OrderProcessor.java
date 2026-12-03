package dut.java.pr4.processing;

import dut.java.pr4.processing.model.Order;
import dut.java.pr4.processing.model.OrderStatus;
import dut.java.pr4.processing.model.Product;
import dut.java.pr4.processing.validation.OrderValidator;
import lombok.Getter;

import java.util.function.Function;

public class OrderProcessor<T extends Product> {
    @Getter
    private final Class<T> productType;
    private final Function<? super T, String> handler;
    private final long workMillis;

    public OrderProcessor(Class<T> productType, Function<? super T, String> handler) {
        this(productType, handler, 0);
    }

    public OrderProcessor(Class<T> productType, Function<? super T, String> handler, long workMillis) {
        this.productType = productType;
        this.handler = handler;
        this.workMillis = workMillis;
    }

    public boolean supports(Order<?> order) {
        return order != null && order.isOf(productType);
    }

    public <S extends T> Order<S> process(Order<S> order) throws OrderProcessingException {
        try {
            OrderValidator.validate(order);
        } catch (InvalidOrderException e) {
            if (order != null) {
                order.changeStatus(OrderStatus.NEW, OrderStatus.FAILED);
            }
            throw e;
        }
        if (!order.changeStatus(OrderStatus.NEW, OrderStatus.PROCESSING)) {
            throw new OrderProcessingException("Замовлення #" + order.getId()
                    + " вже має статус «" + order.getStatus() + "»");
        }
        try {
            if (workMillis > 0) {
                Thread.sleep(workMillis);
            }
            String result = handler.apply(order.getProduct());
            order.changeStatus(OrderStatus.PROCESSING, OrderStatus.COMPLETED);
            System.out.printf("[%s] #%d %s → %s%n",
                    Thread.currentThread().getName(), order.getId(), order.getProduct().getName(), result);
            return order;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            order.changeStatus(OrderStatus.PROCESSING, OrderStatus.FAILED);
            throw new OrderProcessingException("Обробку замовлення #" + order.getId() + " перервано", e);
        } catch (RuntimeException e) {
            order.changeStatus(OrderStatus.PROCESSING, OrderStatus.FAILED);
            throw new OrderProcessingException("Помилка під час обробки замовлення #" + order.getId()
                    + ": " + e.getMessage(), e);
        }
    }

    public Order<T> processAny(Order<?> order) throws OrderProcessingException {
        Order<T> typed;
        try {
            typed = order.as(productType);
        } catch (ProductTypeMismatchException e) {
            throw new OrderProcessingException("Обробник " + productType.getSimpleName()
                    + " не може обробити замовлення #" + order.getId() + ": " + e.getMessage(), e);
        }
        return process(typed);
    }

    public static void processOrder(Order<? extends Product> order) {
        System.out.println("Processing order for: " + order.getProduct().getName()
                + " (" + order.getProduct().getCategory() + ")");
    }
}
