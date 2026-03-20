package evbgsl.customrx.demo;

import evbgsl.customrx.core.Observable;
import evbgsl.customrx.core.Observer;

import evbgsl.customrx.schedulers.*;

// Демонстрация работы реактивного потока и подписки Observer
public class Main {
    public static void main(String[] args) {
        IOThreadScheduler subscribeScheduler = new IOThreadScheduler();
        SingleThreadScheduler observeScheduler = new SingleThreadScheduler();

        Observable<Integer> observable = Observable.create(emitter -> {
            System.out.println("Source thread: " + Thread.currentThread().getName());

            emitter.onNext(1);
            emitter.onNext(2);
            emitter.onComplete();
        });

        observable
                .subscribeOn(subscribeScheduler)
                .observeOn(observeScheduler)
                .subscribe(new Observer<>() {
                    @Override
                    public void onNext(Integer item) {
                        System.out.println("Received " + item + " on " + Thread.currentThread().getName());
                    }

                    @Override
                    public void onError(Throwable t) {
                        System.out.println("Error: " + t.getMessage());
                        subscribeScheduler.shutdown();
                        observeScheduler.shutdown();
                    }

                    @Override
                    public void onComplete() {
                        System.out.println("Completed on " + Thread.currentThread().getName());
                        subscribeScheduler.shutdown();
                        observeScheduler.shutdown();
                    }
                });
    }
}