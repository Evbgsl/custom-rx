package evbgsl.customrx.internal;

import evbgsl.customrx.core.Emitter;
import evbgsl.customrx.core.Observer;

// Реализация Emitter с контролем жизненного цикла и безопасной передачей событий
public class SafeEmitter<T> implements Emitter<T> {

    private final Observer<T> observer;
    private boolean terminated;

    public SafeEmitter(Observer<T> observer) {
        this.observer = observer;
    }

    @Override
    public void onNext(T item) {
        if (terminated) {
            return;
        }

        try {
            observer.onNext(item);
        } catch (Throwable t) {
            onError(t);
        }
    }

    // Завершает поток с ошибкой и уведомляет Observer
    @Override
    public void onError(Throwable t) {
        if (terminated) {
            return;
        }

        terminated = true;
        observer.onError(t);
    }

    // Завершает поток и уведомляет Observer об окончании
    @Override
    public void onComplete() {
        if (terminated) {
            return;
        }

        terminated = true;
        observer.onComplete();
    }
}