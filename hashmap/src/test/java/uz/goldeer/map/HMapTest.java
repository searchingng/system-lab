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
        Color v1, v2;

        assertNull(m.get(k = new Point(1, 2)));
        assertNull(m.get(null));

        assertNull(m.put(k, v1 = new Color(1)));
        assertSame(v1, m.put(k, v2 = new Color(2))); // old value
        assertSame(v2, m.get(k)); // new value
        assertSame(v2, m.get(new Point(1, 2))); // key not same but equals
    }

    @Test
    void putSameBucketDiffHashTest() {
        var m = new HMap<Integer, Integer>();
        m.put(1, 1);
        m.put(17, 17);
        m.put(33, 33);

        assertEquals(1, m.get(1));
        assertEquals(17, m.get(17));
        assertEquals(33, m.get(33));
    }

    @Test
    void putSameHashDiffObjectsTest() {
        var m = new HMap<Hash42, Integer>();
        Hash42 h1, h2, h17;

        m.put(h1 = new Hash42(1), 1);
        m.put(h2 = new Hash42(2), 2);
        m.put(h17 = new Hash42(17), 17);

        assertEquals(1, m.get(h1));
        assertEquals(2, m.get(h2));
        assertEquals(17, m.get(h17));

        IO.println(m);
    }

    @Test
    void getNonPutKeyTest() {
        var m = new HMap<String, Integer>();
        assertNull(m.get("1"));
        assertNull((m.get(null)));
    }

    @Test
    void putReplaceTest() {
        var m = new HMap<String, Integer>();
        var k = "k";
        m.put(k, 1);
        m.put(k, 2);

        assertSame(2, m.get(k));
    }

    @Test
    void hashTest() {
        var i1 = "123";
        var i2 = "12";
        var i3 = "234";

        var hash1 = HMap.hash(i1);
        var hash2 = HMap.hash(i2);
        var hash3 = HMap.hash(i3);

        assertNotEquals(hash1, hash2);
        assertNotEquals(hash2, hash3);
        assertNotEquals(hash1, hash3);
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
