package evbgsl.customrx.schedulers;

// Интерфейс планировщика задач, определяющий выполнение Runnable в потоке
public interface Scheduler {
    void execute(Runnable task);

    void shutdown();
}