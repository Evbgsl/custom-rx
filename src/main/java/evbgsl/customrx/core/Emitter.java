package evbgsl.customrx.core;

// Интерфейс отправителя событий, передающего данные от источника к Observer
public interface Emitter<T> {
    void onNext(T item);

    void onError(Throwable t);

    void onComplete();
}