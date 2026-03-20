package evbgsl.customrx.internal;

import evbgsl.customrx.core.Disposable;
import evbgsl.customrx.core.Emitter;
import evbgsl.customrx.core.Observer;

// Реализация Emitter с контролем жизненного цикла, ошибок и отмены подписки
public class SafeEmitter<T> implements Emitter<T>, Disposable {

    private final Observer<T> observer;
    private volatile boolean terminated;
    private volatile boolean disposed;

    public SafeEmitter(Observer<T> observer) {
        this.observer = observer;
    }

    @Override
    public void onNext(T item) {
        if (terminated || disposed) {
            return;
        }

        try {
            observer.onNext(item);
        } catch (Throwable t) {
            onError(t);
        }
    }

    @Override
    public void onError(Throwable t) {
        if (terminated || disposed) {
            return;
        }

        terminated = true;
        observer.onError(t);
    }

    @Override
    public void onComplete() {
        if (terminated || disposed) {
            return;
        }

        terminated = true;
        observer.onComplete();
    }

    @Override
    public void dispose() {
        disposed = true;
    }

    @Override
    public boolean isDisposed() {
        return disposed;
    }
}