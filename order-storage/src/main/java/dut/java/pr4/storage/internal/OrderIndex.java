package dut.java.pr4.storage.internal;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.ToLongFunction;

public class OrderIndex<V> {
    private final ConcurrentMap<Long, V> items = new ConcurrentHashMap<>();
    private final ToLongFunction<? super V> idExtractor;

    public OrderIndex(ToLongFunction<? super V> idExtractor) {
        this.idExtractor = idExtractor;
    }

    public boolean add(V item) {
        return items.putIfAbsent(idExtractor.applyAsLong(item), item) == null;
    }

    public Optional<V> get(long id) {
        return Optional.ofNullable(items.get(id));
    }

    public List<V> snapshot() {
        List<V> copy = new ArrayList<>(items.values());
        copy.sort(Comparator.comparingLong(idExtractor));
        return copy;
    }

    public int size() {
        return items.size();
    }
}
