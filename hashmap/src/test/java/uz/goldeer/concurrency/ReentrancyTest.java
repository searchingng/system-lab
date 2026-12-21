package uz.goldeer.concurrency;

import org.junit.jupiter.api.Test;

public class ReentrancyTest {

    static class Widget {
        public synchronized void doSomething() {
            IO.println("widget");
        }
    }

    static class LoggingWidget extends Widget {
        public synchronized void doSomething() {
            IO.println("loggingWidget");
            super.doSomething();
        }
    }

    @Test
    void reentrancyTest() {
//        if doSomething's instrinsic lock is nonReentrant, code below would deadlock
        var lw = new LoggingWidget();
        lw.doSomething();
    }

}
