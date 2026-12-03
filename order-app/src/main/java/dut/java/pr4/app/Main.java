package dut.java.pr4.app;

import dut.java.pr4.concurrency.DispatchReport;
import dut.java.pr4.concurrency.OrderDispatcher;
import dut.java.pr4.processing.OrderProcessingException;
import dut.java.pr4.processing.OrderProcessor;
import dut.java.pr4.processing.model.Clothing;
import dut.java.pr4.processing.model.Electronics;
import dut.java.pr4.processing.model.Order;
import dut.java.pr4.processing.model.OrderStatus;
import dut.java.pr4.processing.model.Product;
import dut.java.pr4.storage.OrderRepository;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        OrderRepository<Product> repository = new OrderRepository<>();

        section("1. Генерація замовлень у двох потоках (JavaFaker + Builder)");
        AtomicInteger rejected = new AtomicInteger();
        Thread electronicsProducer = new Thread(() -> {
            OrderGenerator generator = new OrderGenerator();
            repository.saveAll(generator.orders(6, generator::electronics), e -> rejected.incrementAndGet());
        }, "producer-electronics");
        Thread clothingProducer = new Thread(() -> {
            OrderGenerator generator = new OrderGenerator();
            repository.saveAll(generator.orders(6, generator::clothing), e -> rejected.incrementAndGet());
        }, "producer-clothing");
        electronicsProducer.start();
        clothingProducer.start();
        electronicsProducer.join();
        clothingProducer.join();
        System.out.println("Збережено замовлень: " + repository.size() + ", відхилено: " + rejected.get());

        section("2. Некоректні замовлення");
        Order<Clothing> zeroQuantity = Order.<Clothing>builder()
                .product(Clothing.builder().name("Шкарпетки").price(99).size("M").material("Бавовна").build())
                .quantity(0).customer("Тест").build();
        Order<Electronics> noProduct = Order.<Electronics>builder().quantity(1).customer("Тест").build();
        repository.saveAll(List.of(zeroQuantity, noProduct),
                e -> System.out.println("Відхилено: " + e.getMessage()));

        section("3. Перелік замовлень: forEach(OrderProcessor::processOrder)");
        repository.findAll().forEach(OrderProcessor::processOrder);

        section("4. Фільтрація за типом товару (лямбди)");
        List<Order<Electronics>> electronics = repository.findByType(Electronics.class);
        List<Order<Clothing>> clothing = repository.findByType(Clothing.class);
        System.out.printf("Електроніка: %d замовлень на %.2f грн%n", electronics.size(), sum(electronics));
        System.out.printf("Одяг: %d замовлень на %.2f грн%n", clothing.size(), sum(clothing));
        electronics.stream()
                .filter(order -> order.getProduct().getWarrantyMonths() >= 24)
                .map(Order::getProduct)
                .forEach(item -> System.out.println("  з гарантією від 2 років: " + item.getName()));

        OrderProcessor<Electronics> electronicsProcessor =
                new OrderProcessor<>(Electronics.class, OrderHandlers::checkWarranty, 200);
        OrderProcessor<Clothing> clothingProcessor =
                new OrderProcessor<>(Clothing.class, item -> "підібрано розмір " + item.getSize(), 200);

        section("5. Паралельна обробка в пулі з 4 потоків");
        try (OrderDispatcher dispatcher = new OrderDispatcher(4)) {
            dispatcher.register(electronicsProcessor).register(clothingProcessor);
            DispatchReport report = dispatcher.dispatch(repository.findAll());
            System.out.println(report);
            report.errors().forEach(error -> System.out.println("  помилка: " + error));
        }

        section("6. Обробка виключень з узагальненими типами");
        if (!clothing.isEmpty()) {
            Order<?> someClothingOrder = clothing.get(0);
            try {
                electronicsProcessor.processAny(someClothingOrder);
            } catch (OrderProcessingException e) {
                System.out.println("Очікувана помилка: " + e.getMessage());
                System.out.println("  причина: " + e.getCause().getClass().getSimpleName());
            }
        }
        if (!electronics.isEmpty()) {
            try {
                electronicsProcessor.process(electronics.get(0));
            } catch (OrderProcessingException e) {
                System.out.println("Очікувана помилка: " + e.getMessage());
            }
        }

        section("7. Статуси після обробки");
        for (OrderStatus status : OrderStatus.values()) {
            System.out.println(status + ": " + repository.findByStatus(status).size());
        }

        section("8. Контроль доступу модулів");
        Module storage = OrderRepository.class.getModule();
        Module processing = Order.class.getModule();
        Module app = Main.class.getModule();
        System.out.println(storage.getName() + " експортує dut.java.pr4.storage: "
                + storage.isExported("dut.java.pr4.storage"));
        System.out.println(storage.getName() + " експортує dut.java.pr4.storage.internal: "
                + storage.isExported("dut.java.pr4.storage.internal"));
        System.out.println(processing.getName() + " експортує validation модулю order.storage: "
                + processing.isExported("dut.java.pr4.processing.validation", storage));
        System.out.println(processing.getName() + " експортує validation модулю " + app.getName() + ": "
                + processing.isExported("dut.java.pr4.processing.validation", app));
    }

    private static double sum(List<? extends Order<?>> orders) {
        return orders.stream().mapToDouble(Order::getTotal).sum();
    }

    private static void section(String title) {
        System.out.println();
        System.out.println("=== " + title + " ===");
    }
}
