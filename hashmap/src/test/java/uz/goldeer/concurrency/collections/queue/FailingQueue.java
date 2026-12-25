package uz.goldeer.concurrency.collections.queue;

import java.util.ArrayDeque;
import java.util.Queue;

public class FailingQueue<T> implements BQueue<T> {

    private final Queue<T> base;

    public FailingQueue(int cap) {
        this.base = new ArrayDeque<>();
    }

    @Override
    public void put(T e) throws InterruptedException {
        base.offer(e);
    }

    @Override
    public T take() throws InterruptedException {
        return base.poll();
    }

    @Override
    public int size() {
        return base.size();
    }
}
