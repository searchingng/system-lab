package uz.goldeer.concurrency.counter;

public class LockingInteger {

    private int value;

    public synchronized void increment() {
        value += 1;
    }

    public synchronized int get() {
        return value;
    }
}
