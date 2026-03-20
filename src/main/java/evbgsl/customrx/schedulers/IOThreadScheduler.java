package evbgsl.customrx.schedulers;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// Scheduler для IO-задач (пул с динамическим количеством потоков)
public class IOThreadScheduler implements Scheduler {

    private final ExecutorService executor = Executors.newCachedThreadPool();

    @Override
    public void execute(Runnable task) {
        executor.submit(task);
    }

    @Override
    public void shutdown() {
        executor.shutdown();
    }
}

