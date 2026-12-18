package uz.goldeer.map;

import net.jqwik.api.*;
import net.jqwik.api.arbitraries.ListArbitrary;
import net.jqwik.api.constraints.IntRange;
import net.jqwik.api.state.Action;
import net.jqwik.api.state.ActionChain;
import net.jqwik.api.state.Transformer;
import net.jqwik.api.statistics.Statistics;

import javax.swing.*;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

public class HMapAndHashMapTest {

    @Property
    void removeMissingKeyChangesNothing(
            @ForAll List<@IntRange(max = 30) Integer> keys,
            @ForAll @IntRange(max = 30) int k
    ) {
        Assume.that(!keys.contains(k));
        var m = new HMap<Integer, Integer>();
        keys.forEach(i -> m.put(i, i));
        int before = m.size();
        assertNull(m.remove(k));
        assertEquals(before, m.size());
    }

    @Property
    void capacityInvariant(
            @ForAll @IntRange(max = 100) int initialCapacity,
            @ForAll("loadFactors") float lf,
            @ForAll @IntRange(max = 300) int n
    ) {
        var m = new HMap<Integer, Integer>(initialCapacity, lf);
        IntStream.range(0, n).forEach(i -> m.put(i, i));
        int cap = m.capacity();
        assertEquals(n, m.size());
        if (n > 0) {
            assertEquals(1, Integer.bitCount(cap));
            assertTrue(n <= (int) (cap * lf));
        }
    }

    @Provide
    Arbitrary<Float> loadFactors() {
        return Arbitraries.of(0.5f, 0.75f, 1f, 2f);
    }

    sealed interface Op<K, V> permits Put, Remove, Get {}
    record Put<K, V>(K key, V value) implements Op<K, V> {}
    record Remove<K, V>(K key) implements Op<K, V> {}
    record Get<K, V>(K key) implements Op<K, V> {}

    static Arbitrary<Integer> keys() {
        return Arbitraries.integers().between(-50, 50).injectNull(0.05);
    }

    @Provide
    ListArbitrary<? extends Record> ops() {
        Arbitrary<Integer> keys = keys();
        var puts = Combinators.combine(keys, Arbitraries.integers()).as(Put::new);
        var removes = keys.map(Remove::new);
        var gets = keys.map(Get::new);

//        return Arbitraries.oneOf(puts, removes, gets).list().ofMaxSize(200);
        return Arbitraries
                .frequencyOf(Tuple.of(3, puts), Tuple.of(1, removes), Tuple.of(1, gets))
                .list().ofMaxSize(200)
                .withSizeDistribution(RandomDistribution.uniform());
    }

    @Property(shrinking = ShrinkingMode.FULL)
    void behavesLikeHashMap(@ForAll("ops") List<Op<Integer, Integer>> ops) {
        var hmap = new HMap<Integer, Integer>();
        var hashmap = new HashMap<Integer, Integer>();
        for (var op : ops) {
            Object a, b;
            switch (op) {
                case Put<Integer, Integer> p -> {
                    a = hmap.put(p.key(), p.value());
                    b = hashmap.put(p.key(), p.value());
                }
                case Remove<Integer, Integer> r -> {
                    a = hmap.remove(r.key());
                    b = hashmap.remove(r.key());
                }
                case Get<Integer, Integer> g -> {
                    a = hmap.get(g.key());
                    b = hashmap.get(g.key());
                }
            }
            assertEquals(b, a);
            assertEquals(hashmap.size(), hmap.size());
        }

        Statistics.label("capaciy")
                .collect(hmap.capacity());
    }

    record Both(HMap<Integer, Integer> hmap, HashMap<Integer, Integer> hashMap) {
       Both() {this(new HMap<>(), new HashMap<>());}
    }

    static class PutAction implements Action.Independent<Both> {
        @Override
        public Arbitrary<Transformer<Both>> transformer() {
            return Combinators.combine(keys(), Arbitraries.integers()).as(
                    (k, v) -> Transformer.mutate(
                            String.format("put(%s, %s)", k, v),
                            b -> assertEquals(b.hashMap.put(k, v), b.hmap.put(k, v))
                    )
            );
        }
    }

    static class RemoveAction implements Action.Dependent<Both> {
        @Override
        public Arbitrary<Transformer<Both>> transformer(Both state) {
            var keys = keys();
            HashMap<Integer, Integer> m;
            if (!(m = state.hashMap).isEmpty())
                keys = Arbitraries.frequencyOf(
                        Tuple.of(2, Arbitraries.of(m.keySet())),
                        Tuple.of(1, keys)
                );
            return keys.map(k -> Transformer.mutate(
                            String.format("remove(%s)", k),
                            b -> assertEquals(b.hashMap.remove(k), b.hmap.remove(k))
                    ));
        }
        @Override
        public boolean precondition(Both state) {
            return !state.hashMap.isEmpty();
        }
    }

    @Provide
    Arbitrary<ActionChain<Both>> chains() {
        return ActionChain.startWith(Both::new)
                .withAction(new PutAction())
                .withAction(new RemoveAction())
                .withMaxTransformations(100);
    }

    @Property(shrinking = ShrinkingMode.FULL)
    void hmapMatchesHashMap(@ForAll("chains") ActionChain<Both> chain) {
        chain.withInvariant("size",
                s -> assertEquals(s.hashMap.size(), s.hmap.size())
        ).run();
    }

}
