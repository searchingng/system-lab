package uz.goldeer.concurrency.cache;

import lombok.SneakyThrows;

import java.util.concurrent.atomic.AtomicInteger;

public class SlowSquareCache implements SquareCache {

    private long lastN;
    private long lastSq;
    public final AtomicInteger called = new AtomicInteger(0);

    @Override
    public synchronized void put(long n) {
        throw new UnsupportedOperationException();
    }

    @Override
    public synchronized boolean consistent() {
        throw new UnsupportedOperationException();
    }

    @Override
    public long get(long n) {
        synchronized (this) {
            if (lastN == n) return lastSq;
        }
        long sq = slowSquare(n);
        synchronized (this) {
            lastN = n;
            lastSq = sq;
        }
        return sq;
    }

    public synchronized long getFullSynchronized(long n) {
        if (n != lastN) {
            lastN = n;
            lastSq = slowSquare(n);
        }
        return lastSq;
    }

    @SneakyThrows
    public long slowSquare(long n) {
        Thread.sleep(10);
        called.incrementAndGet();
        return n * n;
    }

    public synchronized int getCalled() {
        return called.get();
    }
}
