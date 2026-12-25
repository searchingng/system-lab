package uz.goldeer.concurrency.collections.queue;

import lombok.SneakyThrows;

public class BProducer {

    private final BQueue<Integer> queue;
    private final int min;
    private final int max;

    public BProducer(BQueue<Integer> queue, int minInclusive, int maxExclusive) {
        this.queue = queue;
        this.min = minInclusive;
        this.max = maxExclusive;
    }

    @SneakyThrows
    public void produce() {
        for (int i = min; i < max; i++) {
            queue.put(i);
        }
    }
}
