package evbgsl.customrx.operators;

import evbgsl.customrx.core.*;

import java.util.function.Predicate;

public class FilterObservable<T> extends Observable<T> {

    private final Observable<T> source;
    private final Predicate<T> predicate;

    // Реализация оператора filter, формирующая поток из элементов, прошедших проверку
    public FilterObservable(Observable<T> source, Predicate<T> predicate) {
        super(emitter -> {
            source.subscribe(new Observer<>() {
                @Override
                public void onNext(T item) {
                    boolean passed;
                    try {
                        passed = predicate.test(item);
                    } catch (Throwable t) {
                        emitter.onError(t);
                        return;
                    }

                    if (passed) {
                        emitter.onNext(item);
                    }
                }

                @Override
                public void onError(Throwable t) {
                    emitter.onError(t);
                }

                @Override
                public void onComplete() {
                    emitter.onComplete();
                }
            });
        });
        this.source = source;
        this.predicate = predicate;
    }
}