package evbgsl.customrx.operators;

import evbgsl.customrx.core.*;

import java.util.function.Function;

// Реализация оператора map, создающая новый поток с преобразованными элементами
public class MapObservable<T, R> extends Observable<R> {

    private final Observable<T> source;
    private final Function<T, R> mapper;

    public MapObservable(Observable<T> source, Function<T, R> mapper) {
        super(emitter -> {
            source.subscribe(new Observer<>() {
                @Override
                public void onNext(T item) {
                    R mapped;
                    try {
                        mapped = mapper.apply(item);
                    } catch (Throwable t) {
                        emitter.onError(t);
                        return;
                    }
                    emitter.onNext(mapped);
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
        this.mapper = mapper;
    }
}