package uz.goldeer.concurrency.collections;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import uz.goldeer.concurrency.collections.queue.*;
import uz.goldeer.utils.DataUtil;
import uz.goldeer.utils.ExceptionUtil;
import uz.goldeer.utils.ThreadUtil;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

public class BlockingQueueTest {

    private static final int PRODUCERS = 8;
    private static final int CONSUMERS = 8;
    private static final int POISON = -1;
    private static final int N = 125_000;

    static Stream<Arguments> correctQueues() {
        var impls = new LinkedHashMap<String, IntFunction<BQueue<Integer>>>();
        impls.put("ArrayBlockingQueue", ArrayBQueue::new);
        impls.put("SimpleBQueue", SimpleBQueue::new);
        impls.put("LockBQueue", CustomArrayBQueue::new);

        return impls.entrySet().stream().flatMap(e ->
                IntStream.of(1024, 16, 1).mapToObj(cap ->
                        Arguments.of(e.getKey(), e.getValue(), cap)
                )
        );
    }

    @Timeout(90)
    @ParameterizedTest(name = "{0}, cap={2}")
    @MethodSource("correctQueues")
    void correctQueuePasses(String name, IntFunction<BQueue<Integer>> factory, int cap) throws Exception {
        testBQueue(factory.apply(cap));
    }

    @Timeout(60)
    @Test
    void failingQueueIsCaught() {
        assertThrows(Throwable.class, () -> testBQueue(new FailingQueue<>(16)));
    }

    void testBQueue(final BQueue<Integer> queue) throws Exception {
        final CountDownLatch start = new CountDownLatch(1);
        final int totalSize = N * PRODUCERS;

        var producers = IntStream.range(0, PRODUCERS)
                .mapToObj(i -> (Function<Integer, int[]>) _ -> {
                    var min = i * N;
                    var max = min + N;
                    var p = new BProducer(queue, min, max);
                    ExceptionUtil.awaitSafely(start);
                    p.produce();
                    return null;
                }).toList();

        var consumers = IntStream.range(0, CONSUMERS)
                .mapToObj(_ -> (Function<Integer, int[]>) _ -> {
                    var c = new BConsumer(queue, totalSize, POISON);
                    ExceptionUtil.awaitSafely(start);
                    c.consume();
                    return c.getConsumed();
                }).toList();

        List<int[]> results;

        try (var pool = Executors.newFixedThreadPool(PRODUCERS + CONSUMERS)) {
            var pf = ThreadUtil.submitAll(pool, producers);
            var cf = ThreadUtil.submitAll(pool, consumers);
            start.countDown();
            try { ThreadUtil.awaitAll(pf); }
            finally { sendPoisons(queue); }
            results = ThreadUtil.awaitAll(cf);
        }
        int[] res = DataUtil.sumAll(totalSize, results);

        assertEquals(0, queue.size());
        for (int i = 0; i < res.length; ++i) {
            var r = res[i];
            if (r != 1) fail("%d: %d marta öqilgan".formatted(i, r));
        }
    }

    void sendPoisons(BQueue<Integer> queue) throws InterruptedException {
        for (int i = 0; i < CONSUMERS; i++) queue.put(POISON);
    }

}
