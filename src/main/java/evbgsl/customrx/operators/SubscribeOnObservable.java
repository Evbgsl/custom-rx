package evbgsl.customrx.operators;

import evbgsl.customrx.core.*;
import evbgsl.customrx.schedulers.Scheduler;

// Оператор, задающий поток выполнения источника
public class SubscribeOnObservable<T> extends Observable<T> {

    public SubscribeOnObservable(Observable<T> source, Scheduler scheduler) {
        super(emitter ->
                scheduler.execute(() ->
                        source.subscribe(new Observer<>() {
                            @Override
                            public void onNext(T item) {
                                emitter.onNext(item);
                            }

                            @Override
                            public void onError(Throwable t) {
                                emitter.onError(t);
                            }

                            @Override
                            public void onComplete() {
                                emitter.onComplete();
                            }
                        })
                )
        );
    }
}