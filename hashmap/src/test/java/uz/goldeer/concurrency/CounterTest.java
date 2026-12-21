package uz.goldeer.concurrency;

import org.junit.jupiter.api.Test;
import uz.goldeer.concurrency.util.ThreadUtil;

import java.util.ArrayList;
import java.util.Collections;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

public class CounterTest {

    static final int THREADS = 8;
    static final int N = 100000;

    @Test
    void atomicCounter() throws Exception {
//        var counter = new NonAtomicInteger();
        var counter = new AtomicInteger();

        ThreadUtil.submitParallel(THREADS, i -> {
            for (int j = 0; j < N; j++) counter.incrementAndGet();
            return null;
        });

        assertEquals(THREADS * N, counter.get());
    }

    @Test
    void separateAtomicityFailTest() throws Exception {
        var list = Collections.synchronizedList(new ArrayList<>());
        int n = 200;

        ThreadUtil.submitParallel(THREADS, i -> {
            for (int j = 0; j < n; j++) {
                synchronized (list) { //make contains-add atomic compound
                    if (!list.contains(j)) list.add(j);
                }
            }
            return null;
        });

        assertEquals(200, list.size());
    }

}
