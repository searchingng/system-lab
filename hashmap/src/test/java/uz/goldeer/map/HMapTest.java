package uz.goldeer.map;

import org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import uz.goldeer.keys.Color;
import uz.goldeer.keys.Hash42;
import uz.goldeer.keys.Point;

import java.util.function.Function;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

public class HMapTest {

    @Test
    void commonPutGetTests() {
        var m = new HMap<Point, Color>();
        Point k;
        Color v1 = new Color(1), v2 = new Color(2);

        assertNull(m.get(k = new Point(1, 2)));
        assertNull(m.get(null));

        assertNull(m.put(k, v1));
        assertSame(v1, m.put(k, v2)); // old value
        assertSame(v2, m.get(k)); // replace new value
        assertSame(v2, m.get(new Point(1, 2))); // key not same but equals
    }

    @Test
    void equalButDiffHashKeyTest() {
        var k1 = new Color(2);
        var k2 = new Color(2);

        var m = new HMap<Color, Integer>();
        m.put(k1, 2);
        assertNull(m.get(k2));
        assertEquals(2, m.get(k1));
    }

    @Test
    void putSameBucketDiffHashTest() {
        var m = new HMap<Integer, Integer>();
        m.put(1, 1);
        m.put(17, 17);
        m.put(33, 33);

        assertSame(1, m.get(1));
        assertSame(17, m.get(17));
        assertSame(33, m.get(33));
        assertNull(m.get(65));
    }

    @Test
    void putSameHashDiffObjectsTest() {
        var m = new HMap<Hash42, Integer>();
        Hash42 h1, h2, h17;

        m.put(h1 = new Hash42(1), 1);
        m.put(h2 = new Hash42(2), 2);
        m.put(h17 = new Hash42(17), 17);

        assertSame(1, m.get(h1));
        assertSame(2, m.get(h2));
        assertSame(17, m.get(h17));
        assertNull(m.get(new Hash42(3)));

        IO.println(m);
    }

    @Test
    void getNonPutKeyTest() {
        var m = new HMap<String, Integer>();
        String k = "1";
        Integer v = 1000;
        assertNull(m.get(k));
        assertNull((m.get(null)));

        m.put("1", v);
        assertSame(v, m.get(k));
        assertNull(m.get("2"));
    }

    @Test
    void testWith1000Items() {
        var m = new HMap<Integer, String>();
        var size = 1000;
        var values = new String[size];
        String v;
        Integer k;
        Function<Integer, Integer> func = x -> 16 * x + 1;

        for (int i = 0; i < size; i++) {
            k = func.apply(i);
            v = "v" + i;
            m.put(k, v);
            values[i] = v;
        }

        for (int i = 0; i < size; i++) {
            k = func.apply(i);
            assertSame(values[i], m.get(k));
        }

        assertEquals(size, m.size());
    }

    @Test
    void sameBucketSplitsAfterResizeTest() {
        var m = new HMap<Integer, Integer>();
        m.put(5, 5);
        m.put(21, 21);
        m.put(37, 37);
        m.resize();

        assertEquals(5, m.get(5));
        assertEquals(21, m.get(21));
        assertEquals(37, m.get(37));
    }

    @Test
    void shouldResizeSizeCatchThresholdTest() {
        var initialCap = 16;
        var lf = 0.75f;
        int threshold = (int) Math.ceil(lf * initialCap);

        var m = new HMap<Integer, Integer>(initialCap, lf);
        IntStream.range(0, threshold).forEach(i -> {
            m.put(i, i);
            assertEquals(initialCap, m.capacity());
        });

        m.put(13, 13);
        assertEquals(initialCap << 1, m.capacity());
    }

    @Test
    void shouldNotResizeForSameKey() {
        var m = new HMap<Integer, Integer>();
        int n = 13;
        IntStream.range(0, n).forEach(i -> m.put(i, i));
        assertEquals(5, m.get(5));
        m.put(5, 25);
        m.put(4, 16);
        assertEquals(25, m.get(5));
        assertEquals(n, m.size());
    }

    @Test
    void commonRemoveTest() {
        var m = new HMap<Integer, Integer>();
        assertNull(m.remove(2));
        m.put(1605, 5);
        assertNull(m.remove(37));
        m.put(1621, 21);
        m.put(1653, 53);
        assertEquals(3, m.size());
        assertEquals(21, m.remove(1621));
        assertNull(m.remove(1621));
        assertEquals(2, m.size());
        assertNull(m.put(1621, 21));
        assertEquals(53, m.remove(1653));
        assertEquals(5, m.remove(1605));
        assertEquals(1, m.size());
        assertEquals(21, m.get(1621));
    }

    @Test
    void nullKeyTest() {
        var m = new  HMap<Integer, Integer>(16);
        assertNull(m.put(null, 1));
        assertEquals(1, m.size());
        assertEquals(1, m.put(null, 22));
        assertEquals(22, m.remove(null));
    }

}
