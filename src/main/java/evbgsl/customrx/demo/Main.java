package evbgsl.customrx.demo;

import evbgsl.customrx.core.Observable;
import evbgsl.customrx.core.Observer;

// Демонстрация работы реактивного потока и подписки Observer
public class Main {
    public static void main(String[] args) {
        Observable<Integer> observable = Observable.create(emitter -> {
            emitter.onNext(1);
            emitter.onNext(2);
            emitter.onNext(3);
            emitter.onNext(4);
            emitter.onComplete();
        });

        observable
                .map(x -> x * 10)
                .filter(x -> x > 20)
                .subscribe(new Observer<>() {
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