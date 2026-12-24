package uz.goldeer.concurrency.collections;

import org.junit.jupiter.api.Test;
import uz.goldeer.utils.ThreadUtil;

import java.util.concurrent.ConcurrentHashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class WordCounterTest {

    @Test
    void testWordCounter() throws Exception {
        final var counter = new ConcurrentHashMap<String, Integer>();
        final int threads = 8, n = 1_000_000;

        ThreadUtil.submitParallel(threads, i -> {
            for (int j = 0; j < n; ++j) {
                var count = counter.get("checkThenAct");
                counter.put("checkThenAct", count == null ? 1 : count + 1);
                counter.merge("merge", 1, Integer::sum);
            }
            return null;
        });

        assertTrue(threads * n > counter.get("checkThenAct"));
        assertEquals(threads * n, counter.get("merge"));
    }

}
