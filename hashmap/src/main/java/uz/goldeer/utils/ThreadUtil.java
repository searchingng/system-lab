package uz.goldeer.utils;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.function.Function;

public class ThreadUtil {

    public static <T> List<Future<T>> submitParallel(int threads, Function<Integer, T> threadFunction) throws Exception {
        var start = new CountDownLatch(1);
        var futures = new ArrayList<Future<T>>();

        try (var pool = Executors.newFixedThreadPool(threads)) {
            for (int i = 0; i < threads; i++) {
                int finalI = i;
                var f = pool.submit(() -> {
                    start.await();
                    return threadFunction.apply(finalI);
                });
                futures.add(f);
            }
            start.countDown();
            for (var f : futures) f.get();
        }
        return futures;
    }

    public static <T> List<Future<T>> submitParallel(List<Function<Integer, T>> threadFunctions) throws Exception {
        var start = new CountDownLatch(1);
        var futures = new ArrayList<Future<T>>();
        int threads = threadFunctions.size();

        try (var pool = Executors.newFixedThreadPool(threads)) {
            for (int i = 0; i < threads; i++) {
                Function<Integer, T> threadFunction = threadFunctions.get(i);
                int finalI = i;
                var f = pool.submit(() -> {
                    start.await();
                    return threadFunction.apply(finalI);
                });
                futures.add(f);
            }
            start.countDown();
            for (var f : futures) f.get();
        }
        return futures;
    }

    public static <T> List<Future<T>> submitAll(ExecutorService pool, List<Function<Integer, T>> fns) throws Exception {
        var futures = new ArrayList<Future<T>>();
        for (int  i = 0; i < fns.size(); i++) {
            var fn = fns.get(i);
            int idx = i;
            futures.add(pool.submit(() -> fn.apply(idx)));
        }
        return futures;
    }

    public static <T> List<T> awaitAll(List<Future<T>> futures, int sec) throws Exception {
        var results = new ArrayList<T>();
        for (var f : futures)
            results.add(f.get(sec, TimeUnit.SECONDS));
        return results;
    }

    public static <T> List<T> awaitAll(List<Future<T>> futures) throws Exception {
        var results = new ArrayList<T>();
        for (var f : futures)
            results.add(f.get());
        return results;
    }

}
