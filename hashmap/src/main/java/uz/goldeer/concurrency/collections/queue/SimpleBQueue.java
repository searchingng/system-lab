package uz.goldeer.concurrency.collections.queue;

public class SimpleBQueue<T> implements BQueue<T> {

    final Object[] items;
    int takeIndex;
    int putIndex;
    int count;

    public SimpleBQueue(int cap) {
        if (cap < 1)
            throw new IllegalArgumentException();
        this.items = new Object[cap];
    }

    private void enqueue(T e) {
        items[putIndex] = e;
        if (++putIndex == items.length) putIndex = 0;
        ++count;
    }

    private T dequeue() {
        T e = (T) items[takeIndex];
        if (++takeIndex == items.length) takeIndex = 0;
        --count;
        return e;
    }

    @Override
    public synchronized void put(T e) throws InterruptedException {
        try {
            while (count == items.length) wait();
            enqueue(e);
        } finally {
            notifyAll();
        }
    }

    @Override
    public synchronized T take() throws InterruptedException {
        try {
            while (count == 0) wait();
            return dequeue();
        } finally {
            notifyAll();
        }
    }

    @Override
    public synchronized int size() {
        return count;
    }
}
