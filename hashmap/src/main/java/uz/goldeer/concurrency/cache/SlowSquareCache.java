package uz.goldeer.concurrency.cache;

import lombok.SneakyThrows;

public class SlowSquareCache implements SquareCache {

    private long lastN;
    private long lastSq;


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
    public static long slowSquare(long n) {
        Thread.sleep(10);
        return n * n;
    }
}
