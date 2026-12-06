import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.locks.ReentrantLock;

// Custom Unchecked Exception
class InvalidCacheCapacityException extends RuntimeException {
    public InvalidCacheCapacityException(String message) { super(message); }
}

// Custom Checked Exception
class CacheOperationException extends Exception {
    public CacheOperationException(String message) { super(message); }
}

// OOPs: Functional Interface for Callback
@FunctionalInterface
interface EvictionListener<K, V> {
    void onEvict(K key, V value);
}

// DSA: Doubly Linked List Node
class Node<K, V> {
    K key;
    V value;
    Node<K, V> prev, next;
    Node(K key, V value) { this.key = key; this.value = value; }
}

class LRUCache<K, V> {
    private final int capacity;
    private final Map<K, Node<K, V>> map = new HashMap<>();
    private final Node<K, V> head = new Node<>(null, null);
    private final Node<K, V> tail = new Node<>(null, null);
    private final ReentrantLock lock = new ReentrantLock();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private EvictionListener<K, V> listener;

    public LRUCache(int capacity) {
        if (capacity <= 0) throw new InvalidCacheCapacityException("Capacity must be > 0");
        this.capacity = capacity;
        head.next = tail;
        tail.prev = head;
    }

    public void setEvictionListener(EvictionListener<K, V> listener) {
        this.listener = listener;
    }

    public V get(K key) throws CacheOperationException {
        if (key == null) throw new CacheOperationException("Null keys not allowed");
        lock.lock();
        try {
            if (!map.containsKey(key)) return null;
            Node<K, V> node = map.get(key);
            remove(node);
            insertAtFront(node);
            return node.value;
        } finally {
            lock.unlock();
        }
    }

    public void put(K key, V value) throws CacheOperationException {
        if (key == null || value == null) throw new CacheOperationException("Null key/value not allowed");
        lock.lock();
        try {
            if (map.containsKey(key)) {
                Node<K, V> node = map.get(key);
                node.value = value;
                remove(node);
                insertAtFront(node);
            } else {
                if (map.size() == capacity) {
                    Node<K, V> lru = tail.prev;
                    remove(lru);
                    map.remove(lru.key);
                    notifyEviction(lru.key, lru.value);
                }
                Node<K, V> newNode = new Node<>(key, value);
                insertAtFront(newNode);
                map.put(key, newNode);
            }
        } finally {
            lock.unlock();
        }
    }

    private void notifyEviction(K key, V value) {
        if (listener != null) {
            executor.submit(() -> {
                try {
                    listener.onEvict(key, value);
                } catch (Throwable t) { // Catches both Exceptions and Errors
                    System.err.println("Listener failed safely: " + t.getMessage());
                }
            });
        }
    }

    private void remove(Node<K, V> node) {
        node.prev.next = node.next;
        node.next.prev = node.prev;
    }

    private void insertAtFront(Node<K, V> node) {
        node.next = head.next;
        node.prev = head;
        head.next.prev = node;
        head.next = node;
    }

    public void shutdown() { executor.shutdown(); }
}

public class ThreadSafeLRUCacheDemo {
    public static void main(String[] args) {
        try {
            LRUCache<Integer, String> cache = new LRUCache<>(2);
            cache.setEvictionListener((k, v) -> System.out.println("Evicted -> " + k + ":" + v));

            cache.put(1, "A");
            cache.put(2, "B");
            cache.get(1);      // 1 becomes most recently used
            cache.put(3, "C"); // Evicts 2

            Thread.sleep(100); // Wait for async listener
            cache.shutdown();
        } catch (Exception e) {
            System.err.println("Handled Exception: " + e.getMessage());
        }
    }
}
