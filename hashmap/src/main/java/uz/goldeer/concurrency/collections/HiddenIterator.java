package uz.goldeer.concurrency.collections;

import java.util.Set;

public class HiddenIterator {
    private final Set<Integer> set;

    public HiddenIterator(Set<Integer> set) {
        this.set = set;
    }

    public synchronized void remove(int i) {
        set.remove(i);
    }

    public synchronized void add(Integer i) {
        set.add(i);
    }

    @Override
    public String toString() {
        return "HI(%s)".formatted(set);
    }

    public synchronized int size() {
        return set.size();
    }
}
