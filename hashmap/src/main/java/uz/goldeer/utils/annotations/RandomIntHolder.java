package uz.goldeer.utils.annotations;

public class RandomIntHolder {

    @RandomInt
    private Integer value;

    public Integer getValue() {
        return value;
    }

    private RandomIntHolder() {}

    public static RandomIntHolder newInstance() {
        var instance = new RandomIntHolder();
        try {
            return RandomIntInjector.inject(instance);
        } catch (IllegalAccessException e) {
            return instance;
        }
    }

}
