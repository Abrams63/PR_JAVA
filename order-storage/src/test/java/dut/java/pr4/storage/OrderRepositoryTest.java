package dut.java.pr4.storage;

import dut.java.pr4.processing.InvalidOrderException;
import dut.java.pr4.processing.model.Clothing;
import dut.java.pr4.processing.model.Electronics;
import dut.java.pr4.processing.model.Order;
import dut.java.pr4.processing.model.OrderStatus;
import dut.java.pr4.processing.model.Product;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrderRepositoryTest {
    private static Order<Electronics> electronicsOrder() {
        return Order.<Electronics>builder()
                .product(Electronics.builder().name("Телефон").price(10_000).brand("X").warrantyMonths(12).build())
                .quantity(1).customer("Покупець").build();
    }

    private static Order<Clothing> clothingOrder() {
        return Order.<Clothing>builder()
                .product(Clothing.builder().name("Футболка").price(500).size("M").material("Бавовна").build())
                .quantity(2).customer("Покупець").build();
    }

    @Test
    void findByTypeReturnsTypedOrders() throws InvalidOrderException {
        OrderRepository<Product> repository = new OrderRepository<>();
        repository.save(electronicsOrder());
        repository.save(clothingOrder());
        repository.save(clothingOrder());

        List<Order<Clothing>> clothing = repository.findByType(Clothing.class);

        assertEquals(2, clothing.size());
        assertEquals("Футболка", clothing.get(0).getProduct().getName());
        assertEquals(1, repository.findByType(Electronics.class).size());
        assertEquals(3, repository.findByType(Product.class).size());
    }

    @Test
    void invalidOrderIsRejected() {
        OrderRepository<Product> repository = new OrderRepository<>();
        Order<Clothing> invalid = Order.<Clothing>builder()
                .product(Clothing.builder().name("Ш").price(-5).size("S").material("—").build())
                .quantity(1).customer("X").build();

        assertThrows(InvalidOrderException.class, () -> repository.save(invalid));
        assertEquals(0, repository.size());
    }

    @Test
    void duplicateIsRejected() throws InvalidOrderException {
        OrderRepository<Product> repository = new OrderRepository<>();
        Order<Electronics> order = electronicsOrder();
        repository.save(order);

        assertThrows(InvalidOrderException.class, () -> repository.save(order));
        assertEquals(1, repository.size());
    }

    @Test
    void saveAllReportsErrorsThroughCallback() {
        OrderRepository<Product> repository = new OrderRepository<>();
        List<String> errors = new ArrayList<>();
        Order<Electronics> zero = Order.<Electronics>builder()
                .product(electronicsOrder().getProduct()).quantity(0).customer("X").build();

        int saved = repository.saveAll(List.of(electronicsOrder(), zero, clothingOrder()),
                e -> errors.add(e.getMessage()));

        assertEquals(2, saved);
        assertEquals(1, errors.size());
    }

    @Test
    void findByStatus() throws InvalidOrderException {
        OrderRepository<Product> repository = new OrderRepository<>();
        Order<Electronics> done = electronicsOrder();
        repository.save(done);
        repository.save(clothingOrder());
        done.changeStatus(OrderStatus.NEW, OrderStatus.COMPLETED);

        assertEquals(1, repository.findByStatus(OrderStatus.COMPLETED).size());
        assertEquals(1, repository.findByStatus(OrderStatus.NEW).size());
    }

    @Test
    void concurrentSavesAreNotLost() throws InterruptedException {
        OrderRepository<Product> repository = new OrderRepository<>();
        List<Thread> threads = new ArrayList<>();
        for (int t = 0; t < 8; t++) {
            Thread thread = new Thread(() -> {
                for (int i = 0; i < 200; i++) {
                    try {
                        repository.save(i % 2 == 0 ? electronicsOrder() : clothingOrder());
                    } catch (InvalidOrderException e) {
                        throw new AssertionError(e);
                    }
                }
            });
            threads.add(thread);
            thread.start();
        }
        for (Thread thread : threads) {
            thread.join();
        }

        assertEquals(1600, repository.size());
        assertEquals(800, repository.findByType(Electronics.class).size());
    }

    @Test
    void internalPackageIsNotExported() {
        Module module = OrderRepository.class.getModule();
        if (module.isNamed()) {
            assertTrue(module.isExported("dut.java.pr4.storage"));
            assertTrue(!module.isExported("dut.java.pr4.storage.internal"));
        }
    }
}
