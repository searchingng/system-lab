package uz.goldeer.concurrency.util;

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
            for (var f : futures) f.get(30, TimeUnit.SECONDS);
        }
        return futures;
    }

}
