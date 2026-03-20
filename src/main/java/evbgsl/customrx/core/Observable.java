package evbgsl.customrx.core;

import evbgsl.customrx.internal.SafeEmitter;

import evbgsl.customrx.schedulers.Scheduler;

import evbgsl.customrx.operators.MapObservable;
import evbgsl.customrx.operators.FilterObservable;
import evbgsl.customrx.operators.SubscribeOnObservable;
import evbgsl.customrx.operators.ObserveOnObservable;
import evbgsl.customrx.operators.FlatMapObservable;

import java.util.function.Function;
import java.util.function.Predicate;

import java.util.Objects;

// Основной класс реактивного потока, управляющий подпиской и запуском источника данных
public class Observable<T> {

    private final ObservableOnSubscribe<T> source;

    protected Observable(ObservableOnSubscribe<T> source) {
        this.source = source;
    }

    // Фабричный метод создания Observable на основе пользовательской логики
    public static <T> Observable<T> create(ObservableOnSubscribe<T> source) {
        Objects.requireNonNull(source, "source must not be null");
        return new Observable<>(source);
    }

    public Disposable subscribe(Observer<T> observer) {
        Objects.requireNonNull(observer, "observer must not be null");

        SafeEmitter<T> emitter = new SafeEmitter<>(observer);

        try {
            source.subscribe(emitter);
        } catch (Throwable t) {
            emitter.onError(t);
        }

        return emitter;
    }

    // Операторы map и filter создают новые Observable, оборачивая исходный поток и преобразуя события
    public <R> Observable<R> map(Function<T, R> mapper) {
        return new MapObservable<>(this, mapper);
    }

    public Observable<T> filter(Predicate<T> predicate) {
        return new FilterObservable<>(this, predicate);
    }

    // Переносит выполнение источника и подписки в указанный Scheduler
    public Observable<T> subscribeOn(Scheduler scheduler) {
        return new SubscribeOnObservable<>(this, scheduler);
    }

    // Переносит обработку элементов, ошибок и завершения в указанный Scheduler
    public Observable<T> observeOn(Scheduler scheduler) {
        return new ObserveOnObservable<>(this, scheduler);
    }

    // Преобразует элементы потока во внутренние Observable и объединяет их события в один поток
    public <R> Observable<R> flatMap(Function<T, Observable<R>> mapper) {
        return new FlatMapObservable<>(this, mapper);
    }
}