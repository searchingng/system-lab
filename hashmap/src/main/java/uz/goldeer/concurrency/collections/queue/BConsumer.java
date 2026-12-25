package uz.goldeer.concurrency.collections.queue;

import lombok.SneakyThrows;

public class BConsumer {

    private final BQueue<Integer> queue;
    private final int[] consumed;
    private final int poison;

    public BConsumer(BQueue<Integer> queue, int size, int poison) {
        this.queue = queue;
        this.consumed = new int[size];
        this.poison = poison;
    }

    @SneakyThrows
    public void consume() {
        int e;
        while ((e = queue.take()) != poison) {
            consumed[e] = 1;
        }
    }

    public int[] getConsumed() {
        return consumed;
    }
}
