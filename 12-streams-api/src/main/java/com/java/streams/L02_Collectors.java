package com.java.streams;

import java.util.*;
import java.util.stream.*;
import static java.util.stream.Collectors.*;

/**
 * ============================================
 * COLLECTORS - Behind The Scenes
 * ============================================
 * 
 * NOTES:
 * ------
 * 1. What is a Collector?
 *    - Defines how to accumulate stream elements
 *    - Used with collect() terminal operation
 *    - Collectors utility class has many predefined
 * 
 * 2. Types of Collectors:
 *    - To collections: toList, toSet, toMap, toCollection
 *    - To string: joining
 *    - Aggregating: counting, summingInt, averagingDouble, summarizing
 *    - Grouping: groupingBy, partitioningBy
 *    - Reducing: reducing
 */
public class L02_Collectors {

    public static void main(String[] args) {
        System.out.println("=== Collectors ===\n");

        basicCollectorsDemo();
        groupingByDemo();
        partitioningByDemo();
        mappingAndFlatMappingDemo();
        reduceDemo();
    }

    static void basicCollectorsDemo() {
        System.out.println("--- Basic Collectors ---");
        
        List<String> names = List.of("Alice", "Bob", "Charlie", "David");
        
        // toList (Java 16+ use stream.toList())
        List<String> list = names.stream().collect(toList());
        
        // toSet
        Set<String> set = names.stream().collect(toSet());
        System.out.println("toSet: " + set);
        
        // toCollection (specific collection type)
        TreeSet<String> treeSet = names.stream()
            .collect(toCollection(TreeSet::new));
        System.out.println("toCollection(TreeSet): " + treeSet);
        
        // toMap
        Map<String, Integer> nameToLength = names.stream()
            .collect(toMap(
                name -> name,           // key mapper
                name -> name.length()   // value mapper
            ));
        System.out.println("toMap: " + nameToLength);
        
        // toMap with duplicate key handling
        List<String> withDupes = List.of("Alice", "Bob", "Amy");
        Map<Character, String> firstCharMap = withDupes.stream()
            .collect(toMap(
                s -> s.charAt(0),       // key
                s -> s,                 // value
                (v1, v2) -> v1 + "," + v2  // merge function for duplicates
            ));
        System.out.println("toMap with merge: " + firstCharMap);
        
        // joining
        String joined = names.stream().collect(joining());
        String joinedComma = names.stream().collect(joining(", "));
        String joinedBrackets = names.stream().collect(joining(", ", "[", "]"));
        System.out.println("Joining: " + joinedBrackets);
        
        // counting, summing, averaging
        long count = names.stream().collect(counting());
        int totalLength = names.stream().collect(summingInt(String::length));
        double avgLength = names.stream().collect(averagingDouble(String::length));
        System.out.println("Count: " + count + ", Total length: " + totalLength);
        
        // summarizingInt - all stats at once
        IntSummaryStatistics stats = names.stream()
            .collect(summarizingInt(String::length));
        System.out.println("Stats: " + stats);
        
        // maxBy, minBy
        Optional<String> longest = names.stream()
            .collect(maxBy(Comparator.comparingInt(String::length)));
        System.out.println("Longest name: " + longest);
        
        System.out.println();
    }

    static void groupingByDemo() {
        System.out.println("--- groupingBy ---");
        
        record Person(String name, int age, String department) {}
        
        List<Person> people = List.of(
            new Person("Alice", 30, "Engineering"),
            new Person("Bob", 25, "Sales"),
            new Person("Charlie", 35, "Engineering"),
            new Person("David", 28, "Sales"),
            new Person("Eve", 32, "Engineering")
        );
        
        // Simple grouping
        Map<String, List<Person>> byDept = people.stream()
            .collect(groupingBy(Person::department));
        System.out.println("By department: " + byDept.keySet());
        
        // Grouping with downstream collector
        Map<String, Long> countByDept = people.stream()
            .collect(groupingBy(Person::department, counting()));
        System.out.println("Count by dept: " + countByDept);
        
        Map<String, Double> avgAgeByDept = people.stream()
            .collect(groupingBy(Person::department, averagingInt(Person::age)));
        System.out.println("Avg age by dept: " + avgAgeByDept);
        
        // Grouping with mapping
        Map<String, List<String>> namesByDept = people.stream()
            .collect(groupingBy(
                Person::department,
                mapping(Person::name, toList())
            ));
        System.out.println("Names by dept: " + namesByDept);
        
        // Multi-level grouping
        Map<String, Map<Boolean, List<Person>>> byDeptThenAge = people.stream()
            .collect(groupingBy(
                Person::department,
                groupingBy(p -> p.age() >= 30)  // Nested groupingBy
            ));
        System.out.println("Engineering >= 30: " + 
            byDeptThenAge.get("Engineering").get(true)
                .stream().map(Person::name).toList());
        
        // With specific map type
        TreeMap<String, List<Person>> sortedByDept = people.stream()
            .collect(groupingBy(
                Person::department,
                TreeMap::new,  // Map factory
                toList()       // Downstream collector
            ));
        
        System.out.println();
    }

    static void partitioningByDemo() {
        System.out.println("--- partitioningBy ---");
        
        List<Integer> numbers = List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
        
        // Partition into two groups based on predicate
        Map<Boolean, List<Integer>> evenOdd = numbers.stream()
            .collect(partitioningBy(n -> n % 2 == 0));
        System.out.println("Even: " + evenOdd.get(true));
        System.out.println("Odd: " + evenOdd.get(false));
        
        // Partition with downstream collector
        Map<Boolean, Long> countEvenOdd = numbers.stream()
            .collect(partitioningBy(n -> n % 2 == 0, counting()));
        System.out.println("Count even: " + countEvenOdd.get(true));
        
        System.out.println();
    }

    static void mappingAndFlatMappingDemo() {
        System.out.println("--- mapping and flatMapping ---");
        
        record Order(String customer, List<String> items) {}
        
        List<Order> orders = List.of(
            new Order("Alice", List.of("Apple", "Banana")),
            new Order("Bob", List.of("Orange")),
            new Order("Alice", List.of("Cherry", "Date"))
        );
        
        // Get all items for each customer
        Map<String, List<String>> itemsByCustomer = orders.stream()
            .collect(groupingBy(
                Order::customer,
                flatMapping(o -> o.items().stream(), toList())
            ));
        System.out.println("Items by customer: " + itemsByCustomer);
        
        // filtering collector (Java 9+)
        Map<String, List<String>> longItemsByCustomer = orders.stream()
            .collect(groupingBy(
                Order::customer,
                flatMapping(
                    o -> o.items().stream(),
                    filtering(s -> s.length() > 5, toList())
                )
            ));
        System.out.println("Long items by customer: " + longItemsByCustomer);
        
        // teeing collector (Java 12+) - apply two collectors and merge
        record Stats(long count, double average) {}
        List<Integer> nums = List.of(1, 2, 3, 4, 5);
        
        Stats stats = nums.stream().collect(teeing(
            counting(),
            averagingDouble(n -> n),
            Stats::new
        ));
        System.out.println("Teeing result: " + stats);
        
        System.out.println();
    }

    static void reduceDemo() {
        System.out.println("--- Reduce ---");
        
        List<Integer> numbers = List.of(1, 2, 3, 4, 5);
        
        // reduce with identity
        int sum = numbers.stream().reduce(0, Integer::sum);
        System.out.println("Sum: " + sum);
        
        // reduce without identity (returns Optional)
        Optional<Integer> product = numbers.stream().reduce((a, b) -> a * b);
        System.out.println("Product: " + product.orElse(0));
        
        // reduce with combiner (for parallel)
        int parallelSum = numbers.parallelStream()
            .reduce(0, Integer::sum, Integer::sum);
        System.out.println("Parallel sum: " + parallelSum);
        
        // Custom reducing collector
        Optional<String> longest = List.of("a", "bb", "ccc").stream()
            .collect(reducing((s1, s2) -> s1.length() > s2.length() ? s1 : s2));
        System.out.println("Longest: " + longest);
        
        // String concatenation with reduce
        String concatenated = List.of("Hello", " ", "World").stream()
            .reduce("", String::concat);
        System.out.println("Concatenated: " + concatenated);
        
        System.out.println("""
        
        reduce() vs collect():
        - reduce(): immutable reduction (creates new objects)
        - collect(): mutable reduction (adds to container)
        
        For string concatenation:
        - reduce with String::concat → O(n²) - creates new string each time
        - collect with joining() → O(n) - uses StringBuilder
        """);
    }
}
