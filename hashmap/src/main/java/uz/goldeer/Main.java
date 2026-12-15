package uz.goldeer;

import uz.goldeer.map.HMap;


public class Main {
    static void main() {
        var map = new HMap<Integer, String>();
        map.put(1, "A");
        map.put(2, "B");
        map.put(3, "C");
        IO.println(map);
        map.put(17, "D");
        map.put(33, "D");
        map.put(65, "D");
        Integer a = 10000;
        Integer b = 10000;
        IO.println(b == a);
    }
}
