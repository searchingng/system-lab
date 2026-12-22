package uz.goldeer.concurrency.cache;

public class NonLockedSquareCache implements SquareCache {

    private record Cache(long n, long sq) {
        boolean consistent() {
            return sq == n * n;
        }
    }

    private volatile Cache cache;

    @Override
    public void put(long n) {
        this.cache = new Cache(n, n * n);
    }

    @Override
    public boolean consistent() {
        Cache c;
        return (c = cache) == null || c.consistent();
    }

    @Override
    public long get(long n) {
        Cache c;
        if ((c = cache) != null && c.n() == n)
            return c.sq();
        this.cache = c = new Cache(n, n * n);
        return c.sq();
    }
}
