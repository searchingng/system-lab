package uz.goldeer.concurrency.counter;

import org.junit.jupiter.api.Test;
import uz.goldeer.concurrency.util.ThreadUtil;

import java.util.ArrayList;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.LongAdder;

import static org.junit.jupiter.api.Assertions.*;

public class CounterTest {

    static final int THREADS = 8;
    static final int N = 100000;

    @Test
    void atomicCounter() throws Exception {
        var nonAtomicInteger = new NonAtomicInteger();
        var atomicInt = new AtomicInteger();
        var lockingInt = new LockingInteger();
        var adder = new LongAdder();

        ThreadUtil.submitParallel(THREADS, i -> {
            for (int j = 0; j < N; j++) {
                nonAtomicInteger.incrementAndGet();
                atomicInt.incrementAndGet();
                lockingInt.increment();
                adder.increment();
            }
            return null;
        });

        long finish = THREADS * N;
        assertAll("Counters",
                () -> assertTrue(finish >= nonAtomicInteger.get()),
                () -> assertEquals(finish, atomicInt.get()),
                () -> assertEquals(finish, lockingInt.get()),
                () -> assertEquals(finish, adder.longValue())
        );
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
