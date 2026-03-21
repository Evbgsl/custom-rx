package evbgsl.customrx.core;

// Интерфейс управления подпиской, позволяющий отменить получение событий
public interface Disposable {
    void dispose();

    boolean isDisposed();
}