package dut.java.pr4.concurrency;

import dut.java.pr4.processing.OrderProcessor;
import dut.java.pr4.processing.model.Clothing;
import dut.java.pr4.processing.model.Electronics;
import dut.java.pr4.processing.model.Order;
import dut.java.pr4.processing.model.OrderStatus;
import dut.java.pr4.processing.model.Product;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrderDispatcherTest {
    private static Order<Electronics> electronics() {
        return Order.<Electronics>builder()
                .product(Electronics.builder().name("Планшет").price(9_000).brand("Y").warrantyMonths(12).build())
                .quantity(1).customer("Покупець").build();
    }

    private static Order<Clothing> clothing() {
        return Order.<Clothing>builder()
                .product(Clothing.builder().name("Светр").price(1_200).size("S").material("Вовна").build())
                .quantity(1).customer("Покупець").build();
    }

    @Test
    void dispatchesEachOrderToMatchingProcessor() throws InterruptedException {
        List<Order<? extends Product>> orders = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            orders.add(electronics());
            orders.add(clothing());
        }

        DispatchReport report;
        try (OrderDispatcher dispatcher = new OrderDispatcher(4)) {
            dispatcher.register(new OrderProcessor<>(Electronics.class, Electronics::getBrand))
                    .register(new OrderProcessor<>(Clothing.class, Clothing::getSize));
            report = dispatcher.dispatch(orders);
        }

        assertEquals(10, report.processed());
        assertEquals(0, report.failed());
        assertTrue(orders.stream().allMatch(o -> o.getStatus() == OrderStatus.COMPLETED));
    }

    @Test
    void ordersWithoutProcessorAreSkipped() throws InterruptedException {
        DispatchReport report;
        try (OrderDispatcher dispatcher = new OrderDispatcher(2)) {
            dispatcher.register(new OrderProcessor<>(Electronics.class, Electronics::getBrand));
            report = dispatcher.dispatch(List.of(electronics(), clothing()));
        }

        assertEquals(1, report.processed());
        assertEquals(1, report.skipped());
        assertEquals(1, report.errors().size());
    }

    @Test
    void failuresAreCountedAndDoNotStopOthers() throws InterruptedException {
        Order<Clothing> invalid = Order.<Clothing>builder()
                .product(clothing().getProduct()).quantity(-1).customer("X").build();

        DispatchReport report;
        try (OrderDispatcher dispatcher = new OrderDispatcher(2)) {
            dispatcher.register(new OrderProcessor<>(Clothing.class, Clothing::getSize));
            report = dispatcher.dispatch(List.of(clothing(), invalid, clothing()));
        }

        assertEquals(2, report.processed());
        assertEquals(1, report.failed());
    }

    @Test
    void ordersAreProcessedInParallel() throws InterruptedException {
        Set<String> threadNames = ConcurrentHashMap.newKeySet();
        List<Order<Electronics>> orders = List.of(electronics(), electronics(), electronics(), electronics());

        DispatchReport report;
        try (OrderDispatcher dispatcher = new OrderDispatcher(4)) {
            dispatcher.register(new OrderProcessor<>(Electronics.class, item -> {
                threadNames.add(Thread.currentThread().getName());
                return "ok";
            }, 300));
            report = dispatcher.dispatch(orders);
        }

        assertEquals(4, report.processed());
        assertTrue(report.millis() < 1000, "Обробка мала йти паралельно, тривала " + report.millis() + " мс");
        assertTrue(threadNames.size() > 1, "Мало бути задіяно кілька потоків");
        assertTrue(threadNames.stream().allMatch(name -> name.startsWith("order-worker-")));
    }

    @Test
    void invalidThreadCountIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new OrderDispatcher(0));
    }
}
