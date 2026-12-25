package uz.goldeer.concurrency.collections.queue;

public interface BQueue<T> {

    void put(T e) throws InterruptedException;
    T take() throws InterruptedException;
    int size();

}
