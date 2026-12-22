package uz.goldeer.concurrency.counter;

public class NonAtomicInteger extends Number {

    private int value;

    int incrementAndGet() {
        return ++value;
    }

    int getAndIncrement() {
        return value++;
    }

    int get() {
        return value;
    }

    void setValue(int value) {
        this.value = value;
    }

    @Override
    public int intValue() {
        return value;
    }

    @Override
    public long longValue() {
        return value;
    }

    @Override
    public float floatValue() {
        return value;
    }

    @Override
    public double doubleValue() {
        return value;
    }
}
