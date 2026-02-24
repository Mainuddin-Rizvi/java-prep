package com.java.streams;

import java.util.*;
import java.util.stream.*;

/**
 * ============================================
 * STREAMS API - Behind The Scenes
 * ============================================
 * 
 * NOTES:
 * ------
 * 1. What is a Stream?
 *    - Sequence of elements supporting operations
 *    - NOT a data structure (doesn't store elements)
 *    - Functional in nature (immutable)
 *    - Lazy evaluation (operations deferred until terminal op)
 *    - Can be consumed only ONCE
 * 
 * 2. Stream Pipeline:
 *    Source → Intermediate ops → Terminal op
 *    
 * 3. Intermediate Operations (return Stream):
 *    - Lazy - not executed until terminal op
 *    - filter, map, flatMap, distinct, sorted, peek, limit, skip
 *    
 * 4. Terminal Operations (produce result):
 *    - Triggers pipeline execution
 *    - forEach, collect, reduce, count, min, max, findFirst, anyMatch
 */
public class L01_StreamBasics {

    public static void main(String[] args) {
        System.out.println("=== Streams API ===\n");

        creatingStreamsDemo();
        intermediateOperationsDemo();
        terminalOperationsDemo();
        lazyEvaluationDemo();
    }

    static void creatingStreamsDemo() {
        System.out.println("--- Creating Streams ---");
        
        // From Collection
        List<String> list = List.of("a", "b", "c");
        Stream<String> fromList = list.stream();
        
        // From array
        String[] array = {"x", "y", "z"};
        Stream<String> fromArray = Arrays.stream(array);
        
        // Stream.of
        Stream<String> ofValues = Stream.of("one", "two", "three");
        
        // Empty stream
        Stream<String> empty = Stream.empty();
        
        // Generate infinite stream
        Stream<Double> randoms = Stream.generate(Math::random).limit(5);
        System.out.println("Generated: " + randoms.toList());
        
        // Iterate (infinite, limited)
        Stream<Integer> iterated = Stream.iterate(0, n -> n + 2).limit(5);
        System.out.println("Iterated: " + iterated.toList());
        
        // Iterate with predicate (Java 9+)
        Stream<Integer> iteratedPred = Stream.iterate(0, n -> n < 10, n -> n + 2);
        System.out.println("Iterated with pred: " + iteratedPred.toList());
        
        // From String chars
        IntStream chars = "Hello".chars();
        System.out.println("Char codes: " + chars.boxed().toList());
        
        // Range
        IntStream range = IntStream.range(1, 5);     // 1, 2, 3, 4
        IntStream rangeClosed = IntStream.rangeClosed(1, 5); // 1, 2, 3, 4, 5
        System.out.println("Range: " + range.boxed().toList());
        
        // Builder
        Stream<String> built = Stream.<String>builder()
            .add("alpha")
            .add("beta")
            .build();
        
        System.out.println();
    }

    static void intermediateOperationsDemo() {
        System.out.println("--- Intermediate Operations ---");
        
        List<String> names = List.of("Alice", "Bob", "Charlie", "David", "Alice");
        
        // filter - keep elements matching predicate
        List<String> filtered = names.stream()
            .filter(n -> n.length() > 3)
            .toList();
        System.out.println("Filtered (length > 3): " + filtered);
        
        // map - transform each element
        List<Integer> lengths = names.stream()
            .map(String::length)
            .toList();
        System.out.println("Mapped to lengths: " + lengths);
        
        // flatMap - flatten nested structures
        List<List<Integer>> nested = List.of(List.of(1, 2), List.of(3, 4));
        List<Integer> flattened = nested.stream()
            .flatMap(Collection::stream)
            .toList();
        System.out.println("Flattened: " + flattened);
        
        // flatMap with strings
        List<String> words = List.of("Hello", "World");
        List<String> chars = words.stream()
            .flatMap(s -> Arrays.stream(s.split("")))
            .distinct()
            .toList();
        System.out.println("Distinct chars: " + chars);
        
        // distinct - remove duplicates (uses equals())
        List<String> distinct = names.stream()
            .distinct()
            .toList();
        System.out.println("Distinct: " + distinct);
        
        // sorted
        List<String> sorted = names.stream()
            .sorted()
            .toList();
        System.out.println("Sorted: " + sorted);
        
        List<String> sortedDesc = names.stream()
            .sorted(Comparator.reverseOrder())
            .toList();
        System.out.println("Sorted desc: " + sortedDesc);
        
        // limit & skip
        List<String> limited = names.stream().limit(3).toList();
        List<String> skipped = names.stream().skip(2).toList();
        System.out.println("Limit 3: " + limited);
        System.out.println("Skip 2: " + skipped);
        
        // peek - debugging (side effect)
        List<String> peeked = names.stream()
            .peek(s -> System.out.print("  Processing: " + s + " "))
            .filter(s -> s.startsWith("A"))
            .toList();
        System.out.println("\nPeek result: " + peeked);
        
        // takeWhile / dropWhile (Java 9+)
        List<Integer> numbers = List.of(1, 2, 3, 4, 5, 1, 2);
        List<Integer> taken = numbers.stream()
            .takeWhile(n -> n < 4)
            .toList();
        System.out.println("TakeWhile < 4: " + taken);
        
        List<Integer> dropped = numbers.stream()
            .dropWhile(n -> n < 4)
            .toList();
        System.out.println("DropWhile < 4: " + dropped);
        
        System.out.println();
    }

    static void terminalOperationsDemo() {
        System.out.println("--- Terminal Operations ---");
        
        List<Integer> numbers = List.of(1, 2, 3, 4, 5);
        
        // forEach
        System.out.print("forEach: ");
        numbers.stream().forEach(n -> System.out.print(n + " "));
        System.out.println();
        
        // count
        long count = numbers.stream().filter(n -> n > 2).count();
        System.out.println("Count > 2: " + count);
        
        // sum, average (primitive streams)
        int sum = numbers.stream().mapToInt(Integer::intValue).sum();
        double avg = numbers.stream().mapToInt(Integer::intValue).average().orElse(0);
        System.out.println("Sum: " + sum + ", Average: " + avg);
        
        // min, max
        Optional<Integer> min = numbers.stream().min(Integer::compare);
        Optional<Integer> max = numbers.stream().max(Integer::compare);
        System.out.println("Min: " + min.orElse(0) + ", Max: " + max.orElse(0));
        
        // findFirst, findAny
        Optional<Integer> first = numbers.stream().filter(n -> n > 2).findFirst();
        Optional<Integer> any = numbers.stream().filter(n -> n > 2).findAny();
        System.out.println("FindFirst > 2: " + first);
        
        // anyMatch, allMatch, noneMatch
        boolean anyEven = numbers.stream().anyMatch(n -> n % 2 == 0);
        boolean allPositive = numbers.stream().allMatch(n -> n > 0);
        boolean noneNegative = numbers.stream().noneMatch(n -> n < 0);
        System.out.println("AnyEven: " + anyEven + ", AllPositive: " + allPositive);
        
        // toArray
        Integer[] arr = numbers.stream().toArray(Integer[]::new);
        System.out.println("ToArray: " + Arrays.toString(arr));
        
        // collect to List (Java 16+ toList())
        List<Integer> collected = numbers.stream().filter(n -> n > 2).toList();
        System.out.println("Collected: " + collected);
        
        System.out.println();
    }

    static void lazyEvaluationDemo() {
        System.out.println("--- Lazy Evaluation ---");
        
        List<Integer> numbers = List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
        
        // Without terminal operation, nothing happens!
        System.out.println("Creating stream with peek (no terminal op)...");
        Stream<Integer> lazy = numbers.stream()
            .peek(n -> System.out.println("  Processing: " + n))
            .filter(n -> n > 5);
        System.out.println("Stream created, but nothing printed yet!");
        
        // Short-circuit with findFirst
        System.out.println("\nFindFirst with peek:");
        Optional<Integer> result = numbers.stream()
            .peek(n -> System.out.println("  Processing: " + n))
            .filter(n -> n > 5)
            .findFirst();
        System.out.println("Result: " + result);
        System.out.println("Only processed until finding first match!");
        
        // Stream can only be consumed once!
        Stream<Integer> stream = numbers.stream();
        stream.count();  // Consumed
        try {
            stream.count();  // IllegalStateException!
        } catch (IllegalStateException e) {
            System.out.println("\nStream already consumed: " + e.getClass().getSimpleName());
        }
    }
}
