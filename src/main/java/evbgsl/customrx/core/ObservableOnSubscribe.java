package evbgsl.customrx.core;

// Интерфейс, определяющий логику генерации и отправки событий через Emitter
@FunctionalInterface
public interface ObservableOnSubscribe<T> {
    void subscribe(Emitter<T> emitter);
}