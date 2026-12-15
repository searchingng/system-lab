package uz.goldeer.utils;

public class HashUtils {

    private static final int MAXIMUM_CAPACITY = 1 << 30;

    static int tableSizeFor(int cap) {
        int n = -1 >>> Integer.numberOfLeadingZeros(cap - 1);
        return (n < 0) ? 1
                : (n >= MAXIMUM_CAPACITY) ? MAXIMUM_CAPACITY
                : n + 1;
    }

    static void main() {
        IO.println(tableSizeFor(18));
    }

}
