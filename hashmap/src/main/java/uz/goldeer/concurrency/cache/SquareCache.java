package uz.goldeer.concurrency.cache;

public interface SquareCache {

    void put(long n);

    boolean consistent();

    long get(long n);

}
