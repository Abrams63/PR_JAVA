package dut.java.pr4.storage;

import dut.java.pr4.processing.InvalidOrderException;
import dut.java.pr4.processing.model.Order;
import dut.java.pr4.processing.model.OrderStatus;
import dut.java.pr4.processing.model.Product;
import dut.java.pr4.processing.validation.OrderValidator;
import dut.java.pr4.storage.internal.OrderIndex;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class OrderRepository<T extends Product> {
    private final OrderIndex<Order<? extends T>> index = new OrderIndex<>(Order::getId);

    public void save(Order<? extends T> order) throws InvalidOrderException {
        OrderValidator.validate(order);
        if (!index.add(order)) {
            throw new InvalidOrderException("Замовлення #" + order.getId() + " вже збережене");
        }
    }

    public int saveAll(Collection<? extends Order<? extends T>> orders, Consumer<InvalidOrderException> onError) {
        int saved = 0;
        for (Order<? extends T> order : orders) {
            try {
                save(order);
                saved++;
            } catch (InvalidOrderException e) {
                onError.accept(e);
            }
        }
        return saved;
    }

    public Optional<Order<? extends T>> findById(long id) {
        return index.get(id);
    }

    public List<Order<? extends T>> findAll() {
        return index.snapshot();
    }

    public List<Order<? extends T>> findBy(Predicate<? super Order<? extends T>> condition) {
        return index.snapshot().stream()
                .filter(condition)
                .collect(Collectors.toList());
    }

    public List<Order<? extends T>> findByStatus(OrderStatus status) {
        return findBy(order -> order.getStatus() == status);
    }

    public <S extends T> List<Order<S>> findByType(Class<S> type) {
        return index.snapshot().stream()
                .filter(order -> order.isOf(type))
                .map(order -> order.as(type))
                .collect(Collectors.toList());
    }

    public int size() {
        return index.size();
    }
}
