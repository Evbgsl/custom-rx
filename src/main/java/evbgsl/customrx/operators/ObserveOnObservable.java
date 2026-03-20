package evbgsl.customrx.operators;

import evbgsl.customrx.core.*;
import evbgsl.customrx.schedulers.Scheduler;

// Оператор, переключающий поток обработки элементов
public class ObserveOnObservable<T> extends Observable<T> {

    public ObserveOnObservable(Observable<T> source, Scheduler scheduler) {
        super(emitter ->
                source.subscribe(new Observer<>() {
                    @Override
                    public void onNext(T item) {
                        scheduler.execute(() -> emitter.onNext(item));
                    }

                    @Override
                    public void onError(Throwable t) {
                        scheduler.execute(() -> emitter.onError(t));
                    }

                    @Override
                    public void onComplete() {
                        scheduler.execute(emitter::onComplete);
                    }
                })
        );
    }
}