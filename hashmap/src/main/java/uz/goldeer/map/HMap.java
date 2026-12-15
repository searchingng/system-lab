package uz.goldeer.map;

import java.util.Objects;

public class HMap<K, V> {

    static final int DEFAULT_INITIAL_CAPACITY = 1 << 4;

    Node<K, V>[] table;

    public HMap() {}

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

        public Node(int hash, K key, V value) {
            this(hash, key, value, null);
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

    public Node<K, V>[] resize() {
        Node<K, V>[] oldTab = table;
        int newCap = DEFAULT_INITIAL_CAPACITY;
        if (oldTab == null || oldTab.length == 0)
            newCap = DEFAULT_INITIAL_CAPACITY;

        @SuppressWarnings({"unchecked"})
        Node<K, V>[] newTab = (Node<K, V>[]) new Node[newCap];
        table = newTab;
        return newTab;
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
        return null;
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

    static final <K> int hash(K key) {
        int h;
        return key == null ? 0 : (h = key.hashCode()) ^ (h >>> 16);
    }

    final Node<K, V> newNode(int hash, K key, V value, Node<K, V> next) {
        return new Node<>(hash, key, value, next);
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
