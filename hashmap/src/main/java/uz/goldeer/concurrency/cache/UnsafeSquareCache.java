package uz.goldeer.concurrency.cache;

import java.util.concurrent.atomic.AtomicLong;

public class UnsafeSquareCache implements SquareCache {

    private final AtomicLong lastN = new AtomicLong();
    private final AtomicLong lastSq = new AtomicLong();

    public void put(long n) {
        lastN.set(n);
        lastSq.set(n * n);
    }

    public boolean consistent() {
        long n = lastN.get(), sq = lastSq.get();
        return sq == n * n;
    }

    public long get(long n) {
        if (lastN.get() != n) put(n);
        return lastSq.get();
    }

}
