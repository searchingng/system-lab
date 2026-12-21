package uz.goldeer.concurrency.cache;

public class SafeSquareCache implements SquareCache {

    private long lastN, lastSq;

    public synchronized void put(long n) {
        lastN = n;
        lastSq = n * n;
    }

    public synchronized boolean consistent() {
        return lastSq == lastN * lastN;
    }

    public long get(long n) {
        synchronized (this) {
            if (lastN != n) put(n);
        }
        return lastSq;
    }
}
