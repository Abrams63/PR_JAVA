package dut.java.pr4.app;

import com.github.javafaker.Faker;
import dut.java.pr4.processing.model.Clothing;
import dut.java.pr4.processing.model.Electronics;
import dut.java.pr4.processing.model.Order;
import dut.java.pr4.processing.model.Product;

import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class OrderGenerator {
    private static final String[] SIZES = {"XS", "S", "M", "L", "XL", "XXL"};
    private static final Integer[] WARRANTIES = {6, 12, 24, 36};
    private static final String[] DEVICES = {"Ноутбук", "Смартфон", "Планшет", "Навушники", "Монітор", "Телевізор"};
    private static final String[] GARMENTS = {"Куртка", "Футболка", "Светр", "Сорочка", "Джинси", "Сукня"};
    private static final String[] COLORS = {"чорн.", "біл.", "син.", "сір.", "зелен.", "червон."};

    private final Faker faker;

    public OrderGenerator() {
        this.faker = new Faker(Locale.forLanguageTag("uk"));
    }

    public Electronics electronics() {
        return Electronics.builder()
                .name(faker.options().option(DEVICES) + " " + faker.bothify("??-###").toUpperCase())
                .price(faker.number().randomDouble(2, 1_000, 60_000))
                .brand(faker.company().name())
                .warrantyMonths(faker.options().option(WARRANTIES))
                .build();
    }

    public Clothing clothing() {
        return Clothing.builder()
                .name(faker.options().option(GARMENTS) + " (" + faker.options().option(COLORS) + ")")
                .price(faker.number().randomDouble(2, 300, 8_000))
                .size(faker.options().option(SIZES))
                .material(faker.commerce().material())
                .build();
    }

    public <T extends Product> Order<T> order(Supplier<? extends T> productSupplier) {
        return Order.<T>builder()
                .product(productSupplier.get())
                .quantity(faker.number().numberBetween(1, 5))
                .customer(faker.name().fullName())
                .build();
    }

    public <T extends Product> List<Order<T>> orders(int count, Supplier<? extends T> productSupplier) {
        return Stream.generate(() -> this.<T>order(productSupplier))
                .limit(count)
                .collect(Collectors.toList());
    }
}
