package evbgsl.customrx.internal;

import evbgsl.customrx.core.Disposable;

// Реализация Disposable на основе булевого флага
public class BooleanDisposable implements Disposable {

    private volatile boolean disposed;

    @Override
    public void dispose() {
        disposed = true;
    }

    @Override
    public boolean isDisposed() {
        return disposed;
    }
}