package uz.goldeer;

import uz.goldeer.map.HMap;

import java.util.HashMap;
import java.util.stream.IntStream;


public class Main {
    static void main() {
        var map = new HMap<>(5);
        IntStream.range(0, 1).forEach(i -> map.put(i, i));
        IO.println(map.size());
    }
}
