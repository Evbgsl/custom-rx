package evbgsl.customrx.demo;

import evbgsl.customrx.core.Observable;
import evbgsl.customrx.core.Observer;

public class Main {
    public static void main(String[] args) {
        Observable<Integer> observable = Observable.create(emitter -> {
            emitter.onNext(1);
            emitter.onNext(2);
            emitter.onNext(3);
            emitter.onComplete();
        });

        observable
                .flatMap(x -> Observable.<Integer>create(emitter -> {
                    emitter.onNext(x * 10);
                    emitter.onNext(x * 100);
                    emitter.onComplete();
                }))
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