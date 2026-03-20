package evbgsl.customrx.core;

// Интерфейс подписчика, получающего события от Observable
public interface Observer<T> {
    void onNext(T item);

    void onError(Throwable t);

    void onComplete();
}