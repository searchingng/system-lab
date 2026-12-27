package uz.goldeer.concurrency.collections.queue;

import java.util.Objects;

public class SimpleBQueue<T> implements BQueue<T> {

    private final Object[] items;
    private int takeIndex;
    private int putIndex;
    private int count;

    public SimpleBQueue(int cap) {
        if (cap < 1)
            throw new IllegalArgumentException();
        this.items = new Object[cap];
    }

    private void enqueue(T e) {
        items[putIndex] = e;
        if (++putIndex == items.length) putIndex = 0;
        ++count;
        notifyAll();
    }

    @SuppressWarnings("unchecked")
    private T dequeue() {
        T e = (T) items[takeIndex];
        items[takeIndex] = null;
        if (++takeIndex == items.length) takeIndex = 0;
        --count;
        notifyAll();
        return e;
    }

    @Override
    public synchronized void put(T e) throws InterruptedException {
        Objects.requireNonNull(e);
        while (count == items.length) wait();
        enqueue(e);
    }

    @Override
    public synchronized T take() throws InterruptedException {
        while (count == 0) wait();
        return dequeue();
    }

    @Override
    public synchronized int size() {
        return count;
    }
}
