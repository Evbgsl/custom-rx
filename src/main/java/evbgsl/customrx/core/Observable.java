package evbgsl.customrx.core;

import evbgsl.customrx.internal.SafeEmitter;

import java.util.Objects;

// Основной класс реактивного потока, управляющий подпиской и запуском источника данных
public class Observable<T> {

    private final ObservableOnSubscribe<T> source;

    private Observable(ObservableOnSubscribe<T> source) {
        this.source = source;
    }

    // Фабричный метод создания Observable на основе пользовательской логики
    public static <T> Observable<T> create(ObservableOnSubscribe<T> source) {
        Objects.requireNonNull(source, "source must not be null");
        return new Observable<>(source);
    }

    // Подписывает Observer и запускает процесс передачи событий
    public void subscribe(Observer<T> observer) {
        Objects.requireNonNull(observer, "observer must not be null");

        SafeEmitter<T> emitter = new SafeEmitter<>(observer);

        try {
            source.subscribe(emitter);
        } catch (Throwable t) {
            emitter.onError(t);
        }
    }
}