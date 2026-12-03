package dut.java.pr4.processing;

import dut.java.pr4.processing.model.Clothing;
import dut.java.pr4.processing.model.Electronics;
import dut.java.pr4.processing.model.Order;
import dut.java.pr4.processing.model.OrderStatus;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrderProcessorTest {
    private static Electronics laptop() {
        return Electronics.builder().name("Ноутбук").price(25_000).brand("Lenovo").warrantyMonths(24).build();
    }

    private static Clothing jacket() {
        return Clothing.builder().name("Куртка").price(3_200).size("L").material("Бавовна").build();
    }

    private static <T extends dut.java.pr4.processing.model.Product> Order<T> order(T product, int quantity) {
        return Order.<T>builder().product(product).quantity(quantity).customer("Іван Петренко").build();
    }

    @Test
    void builderFillsAllFields() {
        Electronics e = laptop();
        assertEquals("Ноутбук", e.getName());
        assertEquals(25_000, e.getPrice());
        assertEquals("Lenovo", e.getBrand());
        assertEquals(24, e.getWarrantyMonths());
        assertEquals(50_000, order(e, 2).getTotal());
    }

    @Test
    void processCompletesOrder() throws OrderProcessingException {
        List<String> seen = new ArrayList<>();
        OrderProcessor<Electronics> processor = new OrderProcessor<>(Electronics.class, item -> {
            seen.add(item.getBrand());
            return "ok";
        });
        Order<Electronics> order = order(laptop(), 1);

        Order<Electronics> result = processor.process(order);

        assertSame(order, result);
        assertEquals(OrderStatus.COMPLETED, order.getStatus());
        assertEquals(List.of("Lenovo"), seen);
    }

    @Test
    void invalidOrderThrowsAndMarksFailed() {
        OrderProcessor<Electronics> processor = new OrderProcessor<>(Electronics.class, item -> "ok");
        Order<Electronics> order = order(laptop(), 0);

        assertThrows(InvalidOrderException.class, () -> processor.process(order));
        assertEquals(OrderStatus.FAILED, order.getStatus());
    }

    @Test
    void orderWithoutProductIsInvalid() {
        OrderProcessor<Electronics> processor = new OrderProcessor<>(Electronics.class, item -> "ok");
        Order<Electronics> order = Order.<Electronics>builder().quantity(1).customer("X").build();

        assertThrows(InvalidOrderException.class, () -> processor.process(order));
    }

    @Test
    void castToWrongTypeThrowsGenericSpecificException() {
        Order<?> unknown = order(jacket(), 1);

        assertTrue(unknown.isOf(Clothing.class));
        assertFalse(unknown.isOf(Electronics.class));
        ProductTypeMismatchException e = assertThrows(ProductTypeMismatchException.class,
                () -> unknown.as(Electronics.class));
        assertEquals(Electronics.class, e.getExpectedType());
        assertEquals(Clothing.class, e.getActualType());
    }

    @Test
    void processAnyWithWrongTypeWrapsMismatch() {
        OrderProcessor<Electronics> processor = new OrderProcessor<>(Electronics.class, item -> "ok");
        Order<Clothing> clothingOrder = order(jacket(), 1);

        assertFalse(processor.supports(clothingOrder));
        OrderProcessingException e = assertThrows(OrderProcessingException.class,
                () -> processor.processAny(clothingOrder));
        assertInstanceOf(ProductTypeMismatchException.class, e.getCause());
        assertEquals(OrderStatus.NEW, clothingOrder.getStatus(), "Чуже замовлення не повинно змінюватися");
    }

    @Test
    void processAnyWithRightTypeWorks() throws OrderProcessingException {
        OrderProcessor<Clothing> processor = new OrderProcessor<>(Clothing.class, Clothing::getSize);
        Order<?> unknown = order(jacket(), 1);

        processor.processAny(unknown);

        assertEquals(OrderStatus.COMPLETED, unknown.getStatus());
    }

    @Test
    void secondProcessingIsRejected() throws OrderProcessingException {
        OrderProcessor<Electronics> processor = new OrderProcessor<>(Electronics.class, item -> "ok");
        Order<Electronics> order = order(laptop(), 1);
        processor.process(order);

        assertThrows(OrderProcessingException.class, () -> processor.process(order));
    }

    @Test
    void handlerFailureIsWrappedAndMarksFailed() {
        OrderProcessor<Electronics> processor = new OrderProcessor<>(Electronics.class, item -> {
            throw new IllegalStateException("склад недоступний");
        });
        Order<Electronics> order = order(laptop(), 1);

        OrderProcessingException e = assertThrows(OrderProcessingException.class, () -> processor.process(order));
        assertInstanceOf(IllegalStateException.class, e.getCause());
        assertEquals(OrderStatus.FAILED, order.getStatus());
    }

    @Test
    void sameOrderFromManyThreadsIsProcessedOnce() throws Exception {
        OrderProcessor<Electronics> processor = new OrderProcessor<>(Electronics.class, item -> "ok", 50);
        Order<Electronics> order = order(laptop(), 1);
        ExecutorService pool = Executors.newFixedThreadPool(8);
        try {
            List<Callable<Boolean>> tasks = new ArrayList<>();
            for (int i = 0; i < 8; i++) {
                tasks.add(() -> {
                    try {
                        processor.process(order);
                        return true;
                    } catch (OrderProcessingException e) {
                        return false;
                    }
                });
            }
            int successes = 0;
            for (Future<Boolean> f : pool.invokeAll(tasks)) {
                if (f.get()) {
                    successes++;
                }
            }
            assertEquals(1, successes);
            assertEquals(OrderStatus.COMPLETED, order.getStatus());
        } finally {
            pool.shutdownNow();
        }
    }
}
