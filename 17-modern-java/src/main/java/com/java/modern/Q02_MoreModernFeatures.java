package com.java.modern;

import java.net.URI;
import java.net.http.*;
import java.net.http.HttpResponse.BodyHandlers;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.*;

/**
 * ============================================
 * MORE JAVA 11-17 FEATURES - Behind The Scenes
 * ============================================
 * 
 * Additional features from Java 11-17:
 * - HTTP Client (Java 11)
 * - String methods
 * - Collection improvements
 * - Stream improvements
 * - CompletableFuture improvements
 */
public class Q02_MoreModernFeatures {

    public static void main(String[] args) throws Exception {
        System.out.println("=== More Modern Java Features ===\n");

        stringMethodsDemo();
        collectionImprovementsDemo();
        streamImprovementsDemo();
        httpClientDemo();
        miscImprovementsDemo();
    }

    static void stringMethodsDemo() {
        System.out.println("--- String Methods (Java 11-15) ---");
        
        // Java 11: isBlank()
        String blank = "   ";
        System.out.println("'   '.isBlank(): " + blank.isBlank());
        
        // Java 11: lines()
        String multiline = "Line1\nLine2\nLine3";
        System.out.println("lines(): " + multiline.lines().toList());
        
        // Java 11: strip() vs trim()
        String withSpaces = "  \t Hello \n  ";
        System.out.println("Original: '" + withSpaces + "'");
        System.out.println("strip(): '" + withSpaces.strip() + "'");  // Unicode-aware
        System.out.println("stripLeading(): '" + withSpaces.stripLeading() + "'");
        System.out.println("stripTrailing(): '" + withSpaces.stripTrailing() + "'");
        
        // Java 11: repeat()
        System.out.println("'ab'.repeat(3): " + "ab".repeat(3));
        
        // Java 12: indent()
        String text = "Hello\nWorld";
        System.out.println("indent(4):\n" + text.indent(4));
        
        // Java 12: transform()
        String result = "hello".transform(s -> s.toUpperCase())
                               .transform(s -> s + "!");
        System.out.println("transform(): " + result);
        
        // Java 15: formatted() (shorthand for String.format)
        String formatted = "Name: %s, Age: %d".formatted("John", 30);
        System.out.println("formatted(): " + formatted);
        
        // Java 15: stripIndent() for text blocks
        String textBlock = """
                    Hello
                    World
                """;
        System.out.println("Text block (auto stripped):\n" + textBlock);
        
        System.out.println();
    }

    static void collectionImprovementsDemo() {
        System.out.println("--- Collection Improvements ---");
        
        // Java 10: copyOf() - immutable copy
        List<String> original = new ArrayList<>(List.of("a", "b", "c"));
        List<String> copy = List.copyOf(original);
        original.add("d");
        System.out.println("Original: " + original);
        System.out.println("Copy (immutable): " + copy);
        
        // Java 10: toUnmodifiableList/Set/Map collectors
        List<String> unmodifiable = Stream.of("x", "y", "z")
            .collect(Collectors.toUnmodifiableList());
        System.out.println("Unmodifiable: " + unmodifiable);
        
        // Java 16: toList() shorthand
        List<Integer> numbers = Stream.of(1, 2, 3).toList();
        System.out.println("toList(): " + numbers);
        
        // Java 16: Stream.mapMulti()
        List<Integer> mapped = Stream.of(1, 2, 3)
            .<Integer>mapMulti((n, consumer) -> {
                consumer.accept(n);
                consumer.accept(n * 10);
            })
            .toList();
        System.out.println("mapMulti: " + mapped);
        
        System.out.println();
    }

    static void streamImprovementsDemo() {
        System.out.println("--- Stream Improvements ---");
        
        // Java 9: takeWhile, dropWhile (already shown)
        
        // Java 9: ofNullable
        String value = null;
        long count = Stream.ofNullable(value).count();
        System.out.println("ofNullable(null).count(): " + count);
        
        // Java 9: iterate with predicate
        List<Integer> powers = Stream.iterate(1, n -> n < 100, n -> n * 2).toList();
        System.out.println("iterate with predicate: " + powers);
        
        // Java 16: mapMulti (more efficient than flatMap for simple cases)
        record Order(List<String> items) {}
        List<Order> orders = List.of(
            new Order(List.of("A", "B")),
            new Order(List.of("C"))
        );
        
        List<String> allItems = orders.stream()
            .<String>mapMulti((order, consumer) -> 
                order.items().forEach(consumer))
            .toList();
        System.out.println("All items via mapMulti: " + allItems);
        
        // Teeing collector (Java 12)
        record MinMax(int min, int max) {}
        MinMax minMax = Stream.of(3, 1, 4, 1, 5, 9, 2, 6)
            .collect(Collectors.teeing(
                Collectors.minBy(Integer::compare),
                Collectors.maxBy(Integer::compare),
                (min, max) -> new MinMax(min.orElse(0), max.orElse(0))
            ));
        System.out.println("MinMax: " + minMax);
        
        System.out.println();
    }

    static void httpClientDemo() throws Exception {
        System.out.println("--- HTTP Client (Java 11) ---");
        
        System.out.println("""
        HTTP Client API (java.net.http):
        - Modern, non-blocking HTTP client
        - Supports HTTP/1.1 and HTTP/2
        - Synchronous and asynchronous requests
        - WebSocket support
        
        Example (conceptual):
        ```java
        HttpClient client = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_2)
            .connectTimeout(Duration.ofSeconds(10))
            .build();
        
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create("https://api.example.com/data"))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString("{\\"key\\":\\"value\\"}"))
            .build();
        
        // Synchronous
        HttpResponse<String> response = client.send(
            request, HttpResponse.BodyHandlers.ofString());
        
        // Asynchronous
        CompletableFuture<HttpResponse<String>> future = client.sendAsync(
            request, HttpResponse.BodyHandlers.ofString());
        ```
        """);
        
        // Simple example with httpbin (if network available)
        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://httpbin.org/get"))
                .GET()
                .timeout(java.time.Duration.ofSeconds(5))
                .build();
            
            System.out.println("Sending request to httpbin.org...");
            HttpResponse<String> response = client.send(request, BodyHandlers.ofString());
            System.out.println("Status: " + response.statusCode());
            System.out.println("Body preview: " + 
                response.body().substring(0, Math.min(100, response.body().length())) + "...");
        } catch (Exception e) {
            System.out.println("(Network request skipped: " + e.getMessage() + ")");
        }
        
        System.out.println();
    }

    static void miscImprovementsDemo() {
        System.out.println("--- Misc Improvements ---");
        
        // Java 14: Helpful NullPointerExceptions
        System.out.println("""
        Helpful NPE (Java 14):
        Before: NullPointerException
        After:  Cannot invoke "String.length()" because "str" is null
        
        Enable with: -XX:+ShowCodeDetailsInExceptionMessages
        (Default in Java 15+)
        """);
        
        // Java 14: Records (covered earlier)
        
        // Java 15: Hidden classes (for frameworks)
        System.out.println("""
        Hidden Classes (Java 15):
        - Classes that cannot be discovered by other classes
        - Used by frameworks for generated classes
        - Defined via Lookup.defineHiddenClass()
        """);
        
        // Java 16: instanceof pattern matching (covered)
        
        // Java 17: Restore Always-Strict Floating-Point Semantics
        System.out.println("""
        Java 17 Changes:
        - Sealed classes (standard)
        - Pattern matching for switch (preview)
        - Foreign Function & Memory API (incubator)
        - Always-strict floating-point
        - Deprecate Security Manager
        - Remove RMI Activation
        - Unified Logging improvements
        """);
        
        // Compact Number Formatting (Java 12)
        var compactFormat = java.text.NumberFormat.getCompactNumberInstance(
            Locale.US, java.text.NumberFormat.Style.SHORT);
        System.out.println("Compact 1000: " + compactFormat.format(1000));
        System.out.println("Compact 1000000: " + compactFormat.format(1_000_000));
    }
}
