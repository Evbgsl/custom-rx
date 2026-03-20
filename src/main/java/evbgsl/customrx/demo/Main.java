package evbgsl.customrx.demo;

import evbgsl.customrx.core.Observable;
import evbgsl.customrx.core.Observer;

// Демонстрация работы реактивного потока и подписки Observer
public class Main {
    public static void main(String[] args) {
        Observable<Integer> observable = Observable.create(emitter -> {
            emitter.onNext(10);
            emitter.onNext(20);
            emitter.onNext(30);
            emitter.onComplete();
        });

        observable.subscribe(new Observer<>() {
            @Override
            public void onNext(Integer item) {
                System.out.println("Received: " + item);
            }

            @Override
            public void onError(Throwable t) {
                System.out.println("Error: " + t.getMessage());
            }

            @Override
            public void onComplete() {
                System.out.println("Completed");
            }
        });
    }
}