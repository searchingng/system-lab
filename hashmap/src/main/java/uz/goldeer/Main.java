package uz.goldeer;

import uz.goldeer.map.HMap;

import java.util.stream.IntStream;


public class Main {
    static void main() {
        var map = new HMap<>(5);
        IntStream.range(0, 10).forEach(i -> map.put(i, i));
        IO.println(map);
        map.remove(4);
        IO.println(map);
    }
}
