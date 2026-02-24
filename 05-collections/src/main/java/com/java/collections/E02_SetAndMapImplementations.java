package com.java.collections;

import java.util.*;

/**
 * ============================================
 * SET & MAP IMPLEMENTATIONS - Behind The Scenes
 * ============================================
 * 
 * NOTES:
 * ------
 * 1. HashMap Internals (Java 8+):
 *    - Array of buckets (Node[] table)
 *    - Default capacity: 16, load factor: 0.75
 *    - Rehash when size > capacity * loadFactor
 *    - Bucket: linked list → tree (8+ elements) → linked list (<6)
 *    - put/get: O(1) average, O(log n) worst (tree)
 *    - Key must override equals() AND hashCode()
 * 
 * 2. HashSet:
 *    - Backed by HashMap (element is key, dummy value)
 *    - Same performance as HashMap
 * 
 * 3. LinkedHashMap/LinkedHashSet:
 *    - Maintains insertion order (doubly-linked list)
 *    - Slightly more memory, similar performance
 *    - Can be access-ordered (for LRU cache)
 * 
 * 4. TreeMap/TreeSet:
 *    - Red-Black tree (self-balancing BST)
 *    - Sorted by natural order or Comparator
 *    - O(log n) for all operations
 *    - Keys must be Comparable or provide Comparator
 * 
 * 5. EnumSet/EnumMap:
 *    - Optimized for enum keys
 *    - Bit vector internally (EnumSet)
 *    - Array internally (EnumMap)
 *    - Very fast and compact
 */
public class E02_SetAndMapImplementations {

    public static void main(String[] args) {
        System.out.println("=== Set & Map Implementations ===\n");

        hashMapInternalsDemo();
        hashCodeContractDemo();
        linkedHashMapDemo();
        treeMapDemo();
        enumCollectionsDemo();
        specialMapsDemo();
    }

    static void hashMapInternalsDemo() {
        System.out.println("--- HashMap Internals ---");
        
        // Default: capacity=16, loadFactor=0.75
        Map<String, Integer> map = new HashMap<>();
        
        // Custom capacity and load factor
        Map<String, Integer> optimized = new HashMap<>(100, 0.5f);
        
        // Hash collision demonstration
        System.out.println("""
        How HashMap works:
        1. Calculate hash: hash(key.hashCode())
        2. Find bucket index: hash & (capacity - 1)
        3. If bucket empty: add new Node
        4. If bucket has nodes:
           - Check equals() for each node
           - If found: update value
           - If not found: add to bucket (linked list or tree)
        
        Java 8+ improvement:
        - Bucket with 8+ entries: convert to tree (O(log n))
        - Bucket with <6 entries: convert back to list
        
        Capacity is ALWAYS power of 2 (for efficient modding)
        """);
        
        // Demonstrate null handling
        map.put(null, 100);  // HashMap allows one null key
        map.put("key", null); // HashMap allows null values
        System.out.println("HashMap with null key: " + map.get(null));
        
        // Hashtable (legacy) - no nulls allowed, synchronized
        // TreeMap - no null keys (needs comparison)
        
        System.out.println();
    }

    static void hashCodeContractDemo() {
        System.out.println("--- hashCode() and equals() Contract ---");
        
        // BAD: equals without hashCode
        class BadKey {
            String value;
            BadKey(String value) { this.value = value; }
            @Override
            public boolean equals(Object obj) {
                return obj instanceof BadKey && ((BadKey)obj).value.equals(value);
            }
            // Missing hashCode()!
        }
        
        Map<BadKey, String> badMap = new HashMap<>();
        BadKey key1 = new BadKey("test");
        badMap.put(key1, "value");
        BadKey key2 = new BadKey("test");  // Equal to key1
        
        System.out.println("key1.equals(key2): " + key1.equals(key2));
        System.out.println("badMap.get(key2): " + badMap.get(key2)); // null! Different hashCode
        
        // GOOD: proper equals and hashCode
        class GoodKey {
            String value;
            GoodKey(String value) { this.value = value; }
            @Override
            public boolean equals(Object obj) {
                return obj instanceof GoodKey && ((GoodKey)obj).value.equals(value);
            }
            @Override
            public int hashCode() {
                return Objects.hash(value);
            }
        }
        
        Map<GoodKey, String> goodMap = new HashMap<>();
        goodMap.put(new GoodKey("test"), "value");
        System.out.println("goodMap.get(new copy): " + goodMap.get(new GoodKey("test"))); // "value"
        
        System.out.println("""
        
        Contract:
        1. If a.equals(b) then a.hashCode() == b.hashCode()
        2. If hashCode different, objects must be unequal
        3. Same hashCode doesn't guarantee equality (collisions allowed)
        
        Recipe for hashCode:
        - Use Objects.hash(field1, field2, ...)
        - Include same fields used in equals()
        - Consistent: same object returns same hashCode
        """);
    }

    static void linkedHashMapDemo() {
        System.out.println("--- LinkedHashMap (Order Preserved) ---");
        
        // Insertion order (default)
        Map<String, Integer> insertionOrder = new LinkedHashMap<>();
        insertionOrder.put("banana", 2);
        insertionOrder.put("apple", 1);
        insertionOrder.put("cherry", 3);
        System.out.println("Insertion order: " + insertionOrder.keySet());
        
        // Access order (for LRU cache)
        Map<String, Integer> accessOrder = new LinkedHashMap<>(16, 0.75f, true);
        accessOrder.put("a", 1);
        accessOrder.put("b", 2);
        accessOrder.put("c", 3);
        accessOrder.get("a");  // Move "a" to end
        accessOrder.get("b");  // Move "b" to end
        System.out.println("Access order (a,b accessed): " + accessOrder.keySet());
        
        // LRU Cache implementation
        Map<String, String> lruCache = new LinkedHashMap<>(16, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
                return size() > 3;  // Max 3 entries
            }
        };
        
        lruCache.put("1", "one");
        lruCache.put("2", "two");
        lruCache.put("3", "three");
        System.out.println("LRU cache (max 3): " + lruCache);
        lruCache.put("4", "four");  // Removes "1"
        System.out.println("After adding 4th: " + lruCache);
        
        System.out.println();
    }

    static void treeMapDemo() {
        System.out.println("--- TreeMap (Sorted) ---");
        
        // Natural ordering
        TreeMap<String, Integer> natural = new TreeMap<>();
        natural.put("banana", 2);
        natural.put("apple", 1);
        natural.put("cherry", 3);
        System.out.println("Natural order: " + natural.keySet());
        
        // Custom comparator (reverse)
        TreeMap<String, Integer> reverse = new TreeMap<>(Comparator.reverseOrder());
        reverse.putAll(natural);
        System.out.println("Reverse order: " + reverse.keySet());
        
        // Navigation methods
        System.out.println("firstKey: " + natural.firstKey());
        System.out.println("lastKey: " + natural.lastKey());
        System.out.println("lowerKey(banana): " + natural.lowerKey("banana"));   // apple
        System.out.println("higherKey(banana): " + natural.higherKey("banana")); // cherry
        System.out.println("subMap(apple, cherry): " + natural.subMap("apple", "cherry"));
        
        // TreeSet is backed by TreeMap
        TreeSet<Integer> treeSet = new TreeSet<>();
        treeSet.addAll(List.of(5, 2, 8, 1, 9));
        System.out.println("TreeSet sorted: " + treeSet);
        System.out.println("floor(6): " + treeSet.floor(6));   // 5
        System.out.println("ceiling(6): " + treeSet.ceiling(6)); // 8
        
        System.out.println();
    }

    static void enumCollectionsDemo() {
        System.out.println("--- EnumSet & EnumMap (Optimized for Enums) ---");
        
        enum Day { MON, TUE, WED, THU, FRI, SAT, SUN }
        
        // EnumSet - bit vector internally, very fast
        EnumSet<Day> weekdays = EnumSet.range(Day.MON, Day.FRI);
        EnumSet<Day> weekend = EnumSet.of(Day.SAT, Day.SUN);
        EnumSet<Day> allDays = EnumSet.allOf(Day.class);
        EnumSet<Day> noDays = EnumSet.noneOf(Day.class);
        
        System.out.println("Weekdays: " + weekdays);
        System.out.println("Weekend: " + weekend);
        
        // EnumMap - array internally, O(1)
        EnumMap<Day, String> activities = new EnumMap<>(Day.class);
        activities.put(Day.MON, "Work");
        activities.put(Day.SAT, "Rest");
        System.out.println("Activities: " + activities);
        
        System.out.println("Why use EnumSet/EnumMap?");
        System.out.println("  - Memory efficient (bit vector / array)");
        System.out.println("  - Faster than HashSet/HashMap for enums");
        System.out.println("  - Maintains enum declaration order");
        
        System.out.println();
    }

    static void specialMapsDemo() {
        System.out.println("--- Special Map Types ---");
        
        // WeakHashMap - keys can be garbage collected
        System.out.println("WeakHashMap:");
        WeakHashMap<Object, String> weakMap = new WeakHashMap<>();
        Object key = new Object();
        weakMap.put(key, "value");
        System.out.println("  Before nulling key: " + weakMap.size());
        key = null;
        System.gc();  // Suggest GC
        System.out.println("  After GC (may be collected): " + weakMap.size());
        
        // IdentityHashMap - uses == instead of equals()
        System.out.println("\nIdentityHashMap:");
        IdentityHashMap<String, Integer> identity = new IdentityHashMap<>();
        String s1 = new String("hello");
        String s2 = new String("hello");
        identity.put(s1, 1);
        identity.put(s2, 2);  // Different key! (different object)
        System.out.println("  Two 'hello' strings: size = " + identity.size());
        
        // Regular HashMap would have size 1
        HashMap<String, Integer> regular = new HashMap<>();
        regular.put(s1, 1);
        regular.put(s2, 2);  // Same key (equals() true)
        System.out.println("  HashMap with same strings: size = " + regular.size());
    }
}
