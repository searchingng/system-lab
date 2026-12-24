package uz.goldeer.concurrency.collections;

import org.junit.jupiter.api.Test;
import uz.goldeer.utils.ThreadUtil;

import java.util.ArrayList;
import java.util.Collections;
import java.util.ConcurrentModificationException;
import java.util.HashSet;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertFalse;

public class IteratorTest {

    @Test
    public void testCME() throws Exception {
//        var hi = new HiddenIterator(new HashSet<>()); // Bunda CME tashlaydi
        var hi = new HiddenIterator(Collections.synchronizedSet(new HashSet<>())); // Cheksiz davom etadi
        var seen = new AtomicBoolean(false);
        final long deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(50);

        var tasks = new ArrayList<Function<Integer, Void>>();

        tasks.add(threadI -> {
            for (int i = 0; !seen.get() && System.nanoTime() < deadline; ++i) {
                hi.add(i);
                hi.remove(i - 1000);
            }
            return null;
        });

        tasks.add(_ -> {
            try {
                while (!seen.get() && System.nanoTime() < deadline) {
                    hi.toString();
                }
            } catch (ConcurrentModificationException e) {
                seen.set(true);
            }
            return null;
        });

        ThreadUtil.submitParallel(tasks);
        assertFalse(seen.get(), "CME'ga uchradi, size: " + hi.size());
    }

}
