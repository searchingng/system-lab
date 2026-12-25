package uz.goldeer.concurrency.collections.queue;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

public class ArrayBQueue<T> implements BQueue<T> {

    private final BlockingQueue<T> base;

    public ArrayBQueue(int n) {
        this.base = new ArrayBlockingQueue<>(n);
    }

    @Override
    public void put(T e) throws InterruptedException {
        base.put(e);
    }

    @Override
    public T take() throws InterruptedException {
        return base.take();
    }

    @Override
    public int size() {
        return base.size();
    }
}
