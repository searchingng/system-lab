package uz.goldeer.map;

import java.util.Objects;

public class HMap<K, V> {

    static final int DEFAULT_INITIAL_CAPACITY = 1 << 4;
    static final int MAX_CAPACITY = 1 << 30;
    static final float DEFAULT_LOAD_FACTOR = 0.75f;

    int threshold = 0;
    int size = 0;
    final float loadFactor;
    Node<K, V>[] table;

    public HMap() {
        this.loadFactor = DEFAULT_LOAD_FACTOR;
    }

    public HMap(int initialCapacity) {
        this(initialCapacity, DEFAULT_LOAD_FACTOR);
    }

    public HMap(int initialCapacity, float loadFactor) {
        if (initialCapacity > MAX_CAPACITY || initialCapacity < 0)
            throw new IllegalArgumentException("Illegal initial capacity: " + initialCapacity);
        this.loadFactor = loadFactor;
        this.threshold = tableSizeFor(initialCapacity);
    }

    private int tableSizeFor(int capacity) {
        int s = -1 >>> Integer.numberOfLeadingZeros(capacity - 1);
        return s <= 0 ? 1 : s >= MAX_CAPACITY ? MAX_CAPACITY : s + 1;
    }

    public static class Node<K, V> {
        final int hash;
        final K key;
        V value;
        Node<K, V> next;

        public Node(int hash, K key, V value, Node<K, V> next) {
            this.hash = hash;
            this.key = key;
            this.value = value;
            this.next = next;
        }

        public final K getKey() {
            return key;
        }

        public final V getValue() {
            return value;
        }

        @Override
        public String toString() {
            return key + "=" + value;
        }

        @Override
        public final int hashCode() {
            return Objects.hashCode(key) ^ Objects.hashCode(value);
        }

        @Override
        public final boolean equals(Object o) {
            return o == this || (
                    o instanceof Node n &&
                            Objects.equals(key, n.key) &&
                            Objects.equals(value, n.value)
            );
        }
    }

    public V put(K key, V value) {
        return putVal(hash(key), key, value);
    }

    private V putVal(int hash, K key, V value) {
        Node<K, V>[] tab;
        Node<K, V> p;
        int n, i;
        if ((tab = table) == null || (n = tab.length) == 0)
            n = (tab = resize()).length;

        if ((p = tab[i = (n-1) & hash]) == null)
            tab[i] = newNode(hash, key, value, null);
        else {
            Node<K, V> e;
            while (true) {
                if (hash == p.hash && Objects.equals(key, p.key)) {
                    e = p;
                    break;
                }
                if ((e = p.next) == null) {
                    p.next = newNode(hash, key, value, null);
                    break;
                }
                p = p.next;
            }
            if (e != null) {
                V oldValue = e.value;
                e.value = value;
                return oldValue;
            }
        }
        if (++size > threshold)
            resize();

        return null;
    }



    final Node<K, V>[] resize() {
        Node<K, V>[] oldTab = table;
        int oldCap = (oldTab == null) ? 0 : oldTab.length;
        int oldThr = threshold;
        int newCap, newThr = 0;

        if (oldCap > 0) {
            if (oldCap >= MAX_CAPACITY) {
                threshold = Integer.MAX_VALUE;
                return oldTab;
            } else if ((newCap = oldCap << 1) < MAX_CAPACITY && oldCap >= DEFAULT_INITIAL_CAPACITY) {
                newThr = oldThr << 1;
            }
        } else if (oldThr > 0) {
            newCap = oldThr;
        } else {
            newCap = DEFAULT_INITIAL_CAPACITY;
            newThr = (int) (DEFAULT_LOAD_FACTOR * DEFAULT_INITIAL_CAPACITY);
        }
        if (newThr == 0) {
            float lf = newCap * loadFactor;
            newThr = (newCap < MAX_CAPACITY && lf <= (float) MAX_CAPACITY) ? (int) lf : Integer.MAX_VALUE;
        }

        threshold = newThr;
        @SuppressWarnings({"unchecked"})
        Node<K, V>[] newTab = (Node<K, V>[]) new Node[newCap];
        table = newTab;

        for (int i = 0; i < oldCap; i++) {
            Node<K, V> e = oldTab[i];
            oldTab[i] = null;
            if (e != null) {
                Node<K, V> next, loHead, loTail, hiHead, hiTail;
                loHead = loTail = hiHead = hiTail = null;
                do {
                    next = e.next;
                    if ((e.hash & oldCap) == 0) {
                        if (loTail == null)
                            loHead = e;
                        else
                            loTail.next = e;
                        loTail = e;
                    } else {
                        if (hiTail == null)
                            hiHead = e;
                        else
                            hiTail.next = e;
                        hiTail = e;
                    }
                } while ((e = next) != null);
                if (loTail != null) {
                    newTab[i] = loHead;
                    loTail.next = null;
                }
                if (hiTail != null) {
                    newTab[i+oldCap] = hiHead;
                    hiTail.next = null;
                }
            }
        }

        return newTab;
    }

    public V get(K key) {
        Node<K, V> e;
        return (e = getNode(key)) == null ? null : e.value;
    }

    private Node<K, V> getNode(K key) {
        Node<K, V>[] tab;
        Node<K, V> p;
        int n, h;

        if ((tab = table) == null || ((n = tab.length) == 0)) return null;

        if ((p = tab[(n-1) & (h = hash(key))]) != null) {
            do {
                if (h == p.hash && Objects.equals(key, p.key)) return p;
            } while ((p = p.next) != null);
        }
        return null;
    }

    public V remove(K key) {
        Node<K, V> e;
        return (e = removeNode(hash(key), key)) == null ? null : e.value;
    }

    private Node<K, V> removeNode(int hash, K key) {
        Node<K, V>[] tab;
        Node<K, V> e, p, node = null;
        int n, i;
        if ((tab = table) != null && (n = tab.length) != 0 && (p = tab[i = (n-1) & hash]) != null) {
            if (hash == p.hash && Objects.equals(key, p.key)) {
                node = p;
            } else if ((e = p.next) != null) {
                do {
                    if (hash == e.hash && Objects.equals(key, e.key)) {
                        node = e;
                        break;
                    }
                    p = e;
                } while ((e = e.next) != null);
            }
            if (node != null) {
                if (node == p)
                    tab[i] = node.next;
                else
                    p.next = node.next;
                --size;
                return node;
            }
        }
        return null;
    }

    static final <K> int hash(K key) {
        int h;
        return key == null ? 0 : (h = key.hashCode()) ^ (h >>> 16);
    }

    final Node<K, V> newNode(int hash, K key, V value, Node<K, V> next) {
        return new Node<>(hash, key, value, next);
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    public int capacity() {
        return table == null || table.length == 0 ?
                (threshold == 0 ? 0 : threshold) : table.length;
    }

    @Override
    public String toString() {
        Node<K, V>[] tab = table;
        Node<K, V> p;
        int n;
        boolean written = false;

        if (tab == null ||  (n = tab.length) == 0)
            return "{}";

        StringBuilder sb = new StringBuilder("{");
        for (int i = 0; i < n; i++) {
            p = tab[i];
            while (p != null) {
                if (written) sb.append(", ");
                else written = true;
                sb.append(p);
                p = p.next;
            }
        }

        return sb.append("}").toString();
    }

}
