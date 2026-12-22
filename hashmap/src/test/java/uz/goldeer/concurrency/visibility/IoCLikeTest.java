package uz.goldeer.concurrency.visibility;

import lombok.SneakyThrows;
import org.junit.jupiter.api.RepeatedTest;
import uz.goldeer.concurrency.util.ThreadUtil;

import java.util.ArrayList;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class IoCLikeTest {

    static final BlockingQueue<Component> queue = new ArrayBlockingQueue<>(10);

    interface Component { int getId(); }

    static class BrokenComponent implements Component {
        final int id;

        @SneakyThrows
        public BrokenComponent(int id) {
            queue.add(this);
            Thread.sleep(5);
            this.id = id;
        }

        @Override
        public int getId() {
            return id;
        }
    }

    static class FixedComponent implements Component {
        final int id;

        @SneakyThrows
        public FixedComponent(int id) {
            Thread.sleep(5);
            this.id = id;
        }

        static FixedComponent send(int id) {
            var fc = new FixedComponent(id);
            queue.add(fc);
            return fc;
        }

        @Override
        public int getId() {
            return id;
        }
    }

    @RepeatedTest(5)
    void test() throws Exception {
        final int id = 1234;
        var tasks = new ArrayList<Function<Integer, Void>>();

        tasks.add(i -> {
            try {
                var c = queue.take();
                assertEquals(id, c.getId());
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            return null;
        });

        tasks.add(i -> {
//            var c = new BrokenComponent(id);
            FixedComponent.send(id);
            return null;
        });

        ThreadUtil.submitParallel(2, tasks);

    }

}
