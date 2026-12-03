package dut.java.pr4.concurrency;

import dut.java.pr4.concurrency.internal.NamedThreadFactory;
import dut.java.pr4.processing.OrderProcessingException;
import dut.java.pr4.processing.OrderProcessor;
import dut.java.pr4.processing.model.Order;
import dut.java.pr4.processing.model.Product;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class OrderDispatcher implements AutoCloseable {
    private final ExecutorService pool;
    private final List<OrderProcessor<? extends Product>> processors = new CopyOnWriteArrayList<>();

    public OrderDispatcher(int threads) {
        if (threads <= 0) {
            throw new IllegalArgumentException("Кількість потоків має бути додатною: " + threads);
        }
        this.pool = Executors.newFixedThreadPool(threads, new NamedThreadFactory("order-worker"));
    }

    public OrderDispatcher register(OrderProcessor<? extends Product> processor) {
        processors.add(processor);
        return this;
    }

    public Optional<OrderProcessor<? extends Product>> findProcessor(Order<?> order) {
        return processors.stream()
                .filter(processor -> processor.supports(order))
                .findFirst();
    }

    public DispatchReport dispatch(Collection<? extends Order<?>> orders) throws InterruptedException {
        long start = System.currentTimeMillis();
        AtomicInteger processed = new AtomicInteger();
        AtomicInteger failed = new AtomicInteger();
        List<String> errors = Collections.synchronizedList(new ArrayList<>());
        List<Future<?>> futures = new ArrayList<>();
        int skipped = 0;

        for (Order<?> order : orders) {
            Optional<OrderProcessor<? extends Product>> processor = findProcessor(order);
            if (processor.isEmpty()) {
                skipped++;
                errors.add("Немає обробника для замовлення #" + order.getId());
                continue;
            }
            Callable<Order<?>> task = () -> processor.get().processAny(order);
            futures.add(pool.submit(task));
        }

        for (Future<?> future : futures) {
            try {
                future.get();
                processed.incrementAndGet();
            } catch (ExecutionException e) {
                failed.incrementAndGet();
                Throwable cause = e.getCause();
                errors.add(cause instanceof OrderProcessingException ? cause.getMessage() : String.valueOf(cause));
            }
        }
        return new DispatchReport(processed.get(), failed.get(), skipped, errors,
                System.currentTimeMillis() - start);
    }

    public Future<?> submit(Runnable task) {
        return pool.submit(task);
    }

    @Override
    public void close() {
        pool.shutdown();
        try {
            if (!pool.awaitTermination(10, TimeUnit.SECONDS)) {
                pool.shutdownNow();
            }
        } catch (InterruptedException e) {
            pool.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
