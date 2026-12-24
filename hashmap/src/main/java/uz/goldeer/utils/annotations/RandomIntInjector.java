package uz.goldeer.utils.annotations;

import java.lang.reflect.Field;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class RandomIntInjector {

    private static final int MAX = Integer.MAX_VALUE;
    private static final int MIN = Integer.MIN_VALUE;
    private static final List<Class<?>> TYPES = List.of(
            int.class, long.class, double.class, float.class,
            Integer.class, Long.class, Double.class, Float.class
    );

    public static <T> T inject(T o) throws IllegalAccessException {
        for (Field f : o.getClass().getDeclaredFields()) {
            RandomInt ri = f.getAnnotation(RandomInt.class);
            if (ri == null) continue;

            if (!TYPES.contains(f.getType())) {
                throw new IllegalArgumentException(f.getClass().getName() + " is not a Number");
            }

            f.setAccessible(true);
            f.set(o, generateNext(ri.min(), ri.max()));
        }
        return o;
    }

    static int generateNext(int mini, int maxi) {
        int maxe = maxi < MAX ? maxi + 1 : MAX;
        return ThreadLocalRandom.current().nextInt(mini, maxe);
    }

}
