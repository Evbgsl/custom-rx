package evbgsl.customrx.schedulers;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// Scheduler с одним потоком (последовательное выполнение задач)
public class SingleThreadScheduler implements Scheduler {

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    public void execute(Runnable task) {
        executor.submit(task);
    }

    @Override
    public void shutdown() {
        executor.shutdown();
    }
}