package uz.goldeer.utils;

import java.util.concurrent.CountDownLatch;

public class ExceptionUtil {

    public static void awaitSafely(CountDownLatch latch) {
        try {
            latch.await();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

}
