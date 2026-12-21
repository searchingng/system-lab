package uz.goldeer.concurrency;

import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import uz.goldeer.concurrency.cache.SafeSquareCache;
import uz.goldeer.concurrency.cache.SlowSquareCache;
import uz.goldeer.concurrency.cache.SquareCache;
import uz.goldeer.concurrency.cache.UnsafeSquareCache;
import uz.goldeer.concurrency.util.ThreadUtil;

import java.util.ArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;

public class SquareCacheTest {

    final int THREADS = 8;
    final int N = 100_000;

    @Test
    void squareCacheSafetyTest() throws Exception {
        SquareCache cache = new SafeSquareCache();
//        SquareCache cache = new UnsafeSquareCache();
        var counter = new AtomicInteger();

        ThreadUtil.submitParallel(THREADS, i -> {
            int base = i * N;
            for (int j = 0; j < N; j++) {
                cache.put(base + j);
                if (cache.consistent()) counter.incrementAndGet();
            }
            return null;
        });

        assertEquals(THREADS * N, counter.get());

    }

    @Test
    void slowCachePerformanceTest() throws Exception {
        var cache = new SlowSquareCache();
        var counter = new AtomicInteger();
        int n = 100;

        long start = System.currentTimeMillis();

        ThreadUtil.submitParallel(THREADS, i -> {
            for (int j = 0; j < n; j++) {
                assertEquals(j * j, cache.get(j));
                counter.incrementAndGet();
            }
            return null;
        });
        long end = System.currentTimeMillis();

        assertEquals(THREADS * n, counter.get());
        IO.println("done in %d ms. slowSquare called %d times.".formatted(end - start, cache.getCalled()));
//        done in 8531 ms. slowSquare called 791 times. for full synchronized
//        done in 1065 ms. slowSquare called 787 times. for optimally synchronized
    }

}
