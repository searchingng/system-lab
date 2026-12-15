package uz.goldeer.map;

import org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import uz.goldeer.keys.Color;
import uz.goldeer.keys.Hash42;
import uz.goldeer.keys.Point;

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
        var m = new  HMap<Integer, String>();
        var values = new String[1000];
        String v;

        for (int i = 0; i < 1000; i++) {
            v = "v" + i;
            m.put(i, v);
            values[i] = v;
        }

        for (int i = 0; i < 1000; i++) {
            assertSame(values[i], m.get(i));
        }
    }
}
