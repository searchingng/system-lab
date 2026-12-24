package uz.goldeer;

import uz.goldeer.utils.annotations.RandomIntHolder;

public class Main {
    static void main() {
        var riHolder = RandomIntHolder.newInstance();
        IO.println(riHolder.getValue());
    }
}
