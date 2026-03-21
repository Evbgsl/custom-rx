package evbgsl.customrx;

import evbgsl.customrx.core.Disposable;
import evbgsl.customrx.core.Observable;
import evbgsl.customrx.core.Observer;
import evbgsl.customrx.schedulers.IOThreadScheduler;
import evbgsl.customrx.schedulers.SingleThreadScheduler;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

// Набор unit-тестов для проверки базовых компонентов, операторов, ошибок и Scheduler
public class ObservableTest {

    @Test
    void shouldSubscribeAndReceiveAllItems() {
        List<Integer> received = new ArrayList<>();
        boolean[] completed = {false};

        Observable<Integer> observable = Observable.create(emitter -> {
            emitter.onNext(1);
            emitter.onNext(2);
            emitter.onNext(3);
            emitter.onComplete();
        });

        observable.subscribe(new Observer<>() {
            @Override
            public void onNext(Integer item) {
                received.add(item);
            }

            @Override
            public void onError(Throwable t) {
                fail("No error expected");
            }

            @Override
            public void onComplete() {
                completed[0] = true;
            }
        });

        assertEquals(List.of(1, 2, 3), received);
        assertTrue(completed[0]);
    }

    @Test
    void shouldApplyMapOperator() {
        List<Integer> received = new ArrayList<>();

        Observable<Integer> observable = Observable.create(emitter -> {
            emitter.onNext(1);
            emitter.onNext(2);
            emitter.onNext(3);
            emitter.onComplete();
        });

        observable
                .map(x -> x * 10)
                .subscribe(new Observer<>() {
                    @Override
                    public void onNext(Integer item) {
                        received.add(item);
                    }

                    @Override
                    public void onError(Throwable t) {
                        fail("No error expected");
                    }

                    @Override
                    public void onComplete() {
                    }
                });

        assertEquals(List.of(10, 20, 30), received);
    }

    @Test
    void shouldApplyFilterOperator() {
        List<Integer> received = new ArrayList<>();

        Observable<Integer> observable = Observable.create(emitter -> {
            emitter.onNext(1);
            emitter.onNext(2);
            emitter.onNext(3);
            emitter.onNext(4);
            emitter.onComplete();
        });

        observable
                .filter(x -> x % 2 == 0)
                .subscribe(new Observer<>() {
                    @Override
                    public void onNext(Integer item) {
                        received.add(item);
                    }

                    @Override
                    public void onError(Throwable t) {
                        fail("No error expected");
                    }

                    @Override
                    public void onComplete() {
                    }
                });

        assertEquals(List.of(2, 4), received);
    }

    @Test
    void shouldApplyFlatMapOperator() {
        List<Integer> received = new ArrayList<>();
        boolean[] completed = {false};

        Observable<Integer> observable = Observable.create(emitter -> {
            emitter.onNext(1);
            emitter.onNext(2);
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
                        received.add(item);
                    }

                    @Override
                    public void onError(Throwable t) {
                        fail("No error expected");
                    }

                    @Override
                    public void onComplete() {
                        completed[0] = true;
                    }
                });

        assertEquals(List.of(10, 100, 20, 200), received);
        assertTrue(completed[0]);
    }

    @Test
    void shouldCallOnErrorWhenSourceThrowsException() {
        List<Integer> received = new ArrayList<>();
        Throwable[] errorHolder = {null};

        Observable<Integer> observable = Observable.create(emitter -> {
            emitter.onNext(1);
            throw new RuntimeException("Test error");
        });

        observable.subscribe(new Observer<>() {
            @Override
            public void onNext(Integer item) {
                received.add(item);
            }

            @Override
            public void onError(Throwable t) {
                errorHolder[0] = t;
            }

            @Override
            public void onComplete() {
                fail("Completion not expected");
            }
        });

        assertEquals(List.of(1), received);
        assertNotNull(errorHolder[0]);
        assertEquals("Test error", errorHolder[0].getMessage());
    }

    @Test
    void shouldCallOnErrorWhenMapThrowsException() {
        Throwable[] errorHolder = {null};

        Observable<Integer> observable = Observable.create(emitter -> {
            emitter.onNext(1);
            emitter.onComplete();
        });

        observable
                .map(x -> {
                    throw new RuntimeException("Map failed");
                })
                .subscribe(new Observer<>() {
                    @Override
                    public void onNext(Object item) {
                        fail("No item expected");
                    }

                    @Override
                    public void onError(Throwable t) {
                        errorHolder[0] = t;
                    }

                    @Override
                    public void onComplete() {
                        fail("Completion not expected");
                    }
                });

        assertNotNull(errorHolder[0]);
        assertEquals("Map failed", errorHolder[0].getMessage());
    }

    @Test
    void shouldReturnDisposableFromSubscribe() {
        Observable<Integer> observable = Observable.create(emitter -> {
            emitter.onNext(1);
            emitter.onComplete();
        });

        Disposable disposable = observable.subscribe(new Observer<>() {
            @Override
            public void onNext(Integer item) {
            }

            @Override
            public void onError(Throwable t) {
            }

            @Override
            public void onComplete() {
            }
        });

        assertNotNull(disposable);
        assertFalse(disposable.isDisposed());

        disposable.dispose();

        assertTrue(disposable.isDisposed());
    }

    @Test
    void shouldUseDifferentThreadsForSubscribeOnAndObserveOn() throws InterruptedException {
        List<String> threadNames = new CopyOnWriteArrayList<>();
        CountDownLatch latch = new CountDownLatch(1);

        IOThreadScheduler subscribeScheduler = new IOThreadScheduler();
        SingleThreadScheduler observeScheduler = new SingleThreadScheduler();

        Observable<Integer> observable = Observable.create(emitter -> {
            threadNames.add("source:" + Thread.currentThread().getName());
            emitter.onNext(1);
            emitter.onComplete();
        });

        observable
                .subscribeOn(subscribeScheduler)
                .observeOn(observeScheduler)
                .subscribe(new Observer<>() {
                    @Override
                    public void onNext(Integer item) {
                        threadNames.add("observer:" + Thread.currentThread().getName());
                    }

                    @Override
                    public void onError(Throwable t) {
                        latch.countDown();
                    }

                    @Override
                    public void onComplete() {
                        threadNames.add("complete:" + Thread.currentThread().getName());
                        latch.countDown();
                    }
                });

        boolean finished = latch.await(3, TimeUnit.SECONDS);

        subscribeScheduler.shutdown();
        observeScheduler.shutdown();

        assertTrue(finished, "Asynchronous processing did not finish in time");
        assertEquals(3, threadNames.size());

        String sourceThread = threadNames.get(0).replace("source:", "");
        String observerThread = threadNames.get(1).replace("observer:", "");
        String completeThread = threadNames.get(2).replace("complete:", "");

        assertNotEquals(sourceThread, observerThread);
        assertEquals(observerThread, completeThread);
    }
}