package evbgsl.customrx.operators;

import evbgsl.customrx.core.Observable;
import evbgsl.customrx.core.Observer;

import java.util.function.Function;

// Оператор flatMap, преобразующий элементы потока во внутренние Observable и объединяющий их события
public class FlatMapObservable<T, R> extends Observable<R> {

    public FlatMapObservable(Observable<T> source, Function<T, Observable<R>> mapper) {
        super(emitter ->
                source.subscribe(new Observer<>() {
                    @Override
                    public void onNext(T item) {
                        Observable<R> innerObservable;

                        try {
                            innerObservable = mapper.apply(item);
                        } catch (Throwable t) {
                            emitter.onError(t);
                            return;
                        }

                        if (innerObservable == null) {
                            emitter.onError(new NullPointerException("flatMap mapper returned null"));
                            return;
                        }

                        innerObservable.subscribe(new Observer<>() {
                            @Override
                            public void onNext(R innerItem) {
                                emitter.onNext(innerItem);
                            }

                            @Override
                            public void onError(Throwable t) {
                                emitter.onError(t);
                            }

                            @Override
                            public void onComplete() {
                                // В этой упрощённой реализации завершение внутреннего потока
                                // отдельно не пробрасывается наружу.
                            }
                        });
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
        );
    }
}