package uz.goldeer.concurrency.visibility;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;

public class WorkerTest {

    static class Worker extends Thread {
        volatile boolean stop;
        long spins;

        @Override
        public void run() {
            while (!stop) spins++;
        }
    }

    @Test
    void workTest() throws Exception {
        var w = new  Worker();
        w.start();
        Thread.sleep(500);
        w.stop = true;
        w.join(2000);
        assertFalse(w.isAlive());
    }

}
