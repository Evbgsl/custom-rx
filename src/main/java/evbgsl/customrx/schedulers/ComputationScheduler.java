package evbgsl.customrx.schedulers;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// Scheduler для CPU-задач (фиксированное количество потоков)
public class ComputationScheduler implements Scheduler {

    private final ExecutorService executor =
            Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());

    @Override
    public void execute(Runnable task) {
        executor.submit(task);
    }

    @Override
    public void shutdown() {
        executor.shutdown();
    }
}