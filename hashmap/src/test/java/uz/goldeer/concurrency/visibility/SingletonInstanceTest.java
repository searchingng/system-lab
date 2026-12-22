package uz.goldeer.concurrency.visibility;

import org.junit.jupiter.api.Test;
import uz.goldeer.concurrency.util.ThreadUtil;

import static org.junit.jupiter.api.Assertions.assertSame;

public class SingletonInstanceTest {

    static class BadPracticeConfig {
        private static BadPracticeConfig instance;
        private BadPracticeConfig() {}

        public static BadPracticeConfig getInstance() {
            if (instance != null) return instance;
            instance = new BadPracticeConfig();
            return instance;
        }
    }

    static class DoubleCheckedConfig {
        private static volatile DoubleCheckedConfig instance;
        private DoubleCheckedConfig() {}

        public static DoubleCheckedConfig getInstance() {
            DoubleCheckedConfig c = instance;
            if (c == null) {
                synchronized (DoubleCheckedConfig.class) {
                    c = instance;
                    if (c == null) instance = c = new DoubleCheckedConfig();
                }
            }
            return c;
        }
    }

    static class HolderConfig {
        private static class Holder {
            static final HolderConfig instance = new HolderConfig();
        }

        public static HolderConfig getInstance() {
            return Holder.instance;
        }
    }

    @Test
    void concurrentSingletonTest() throws Exception {
        int n = 8;
        var futures = ThreadUtil.submitParallel(8, i -> DoubleCheckedConfig.getInstance());
        var first = futures.get(0).get();
        for (var f : futures)
            assertSame(first, f.get());
    }

}
