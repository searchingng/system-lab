package uz.goldeer.concurrency.collections;

import lombok.SneakyThrows;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import uz.goldeer.concurrency.collections.queue.ArrayBQueue;
import uz.goldeer.concurrency.collections.queue.BConsumer;
import uz.goldeer.concurrency.collections.queue.BProducer;
import uz.goldeer.concurrency.collections.queue.BQueue;
import uz.goldeer.utils.DataUtil;
import uz.goldeer.utils.ExceptionUtil;
import uz.goldeer.utils.ThreadUtil;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.function.Function;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

public class BlockingQueueTest {

    final int PRODUCERS = 8;
    final int CONSUMERS = 8;
    final int POISON = -1;
    final int N = 125_000;

    @SneakyThrows
    @Timeout(60)
    @ParameterizedTest
    @ValueSource(ints = {1, 16, 1024})
    void testParallelProducersAndConsumers(int cap) throws Exception {
        final BQueue<Integer> queue = new ArrayBQueue<>(cap);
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

    void sendPoisons(BQueue<Integer> queue) {
        for (int i = 0; i < CONSUMERS; i++) {
            try {
                queue.put(POISON);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }

}
