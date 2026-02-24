package com.java.projects;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.*;

/**
 * ============================================
 * MINI PROJECT 3: Parallel File Processor
 * ============================================
 * 
 * Features:
 * - Parallel file scanning
 * - Pattern/text search across files
 * - File statistics (lines, words, chars)
 * - Result aggregation
 * - Progress reporting
 * 
 * Concepts Used:
 * - NIO.2 (Files, Path, walkFileTree)
 * - Streams API (parallel streams)
 * - CompletableFuture
 * - Collectors
 * - Records
 */
public class R03_FileProcessorProject {

    public static void main(String[] args) {
        System.out.println("=== Mini Project: Parallel File Processor ===\n");

        Path projectRoot = Path.of(System.getProperty("user.dir"));
        FileProcessor processor = new FileProcessor();
        
        // Analyze Java files in current project
        System.out.println("Analyzing Java files in: " + projectRoot);
        System.out.println();
        
        // Get file statistics
        System.out.println("--- File Statistics ---");
        List<FileStats> stats = processor.processFiles(projectRoot, "*.java", FileProcessor::getFileStats);
        
        // Print individual stats (top 5 by lines)
        stats.stream()
             .sorted(Comparator.comparingLong(FileStats::lines).reversed())
             .limit(5)
             .forEach(s -> System.out.printf("  %s: %d lines, %d words%n", 
                 s.fileName(), s.lines(), s.words()));
        
        // Aggregate
        long totalLines = stats.stream().mapToLong(FileStats::lines).sum();
        long totalWords = stats.stream().mapToLong(FileStats::words).sum();
        long totalFiles = stats.size();
        
        System.out.println("\nTotal: " + totalFiles + " files, " + 
                          totalLines + " lines, " + totalWords + " words");
        
        // Search for pattern
        System.out.println("\n--- Pattern Search ---");
        String searchTerm = "public static void main";
        List<SearchResult> results = processor.searchInFiles(projectRoot, "*.java", searchTerm);
        
        System.out.println("Found '" + searchTerm + "' in " + results.size() + " locations:");
        results.stream()
               .limit(10)
               .forEach(r -> System.out.printf("  %s:%d%n", r.fileName(), r.lineNumber()));
        
        // Word frequency
        System.out.println("\n--- Top Keywords ---");
        Map<String, Long> wordFreq = processor.getWordFrequency(projectRoot, "*.java");
        
        wordFreq.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(15)
                .forEach(e -> System.out.printf("  %s: %d%n", e.getKey(), e.getValue()));
    }
}

record FileStats(String fileName, long lines, long words, long chars) {}
record SearchResult(String fileName, int lineNumber, String lineContent) {}

class FileProcessor {
    
    /**
     * Process files matching a glob pattern
     */
    public <T> List<T> processFiles(Path root, String glob, 
            java.util.function.Function<Path, T> processor) {
        
        try (Stream<Path> paths = Files.walk(root)) {
            PathMatcher matcher = FileSystems.getDefault().getPathMatcher("glob:" + glob);
            
            return paths
                .filter(Files::isRegularFile)
                .filter(p -> matcher.matches(p.getFileName()))
                .parallel()  // Parallel processing
                .map(processor)
                .filter(Objects::nonNull)
                .toList();
        } catch (IOException e) {
            System.err.println("Error walking files: " + e.getMessage());
            return List.of();
        }
    }
    
    /**
     * Get statistics for a single file
     */
    public static FileStats getFileStats(Path path) {
        try {
            List<String> lines = Files.readAllLines(path);
            long lineCount = lines.size();
            long wordCount = lines.stream()
                .flatMap(line -> Arrays.stream(line.split("\\s+")))
                .filter(w -> !w.isBlank())
                .count();
            long charCount = lines.stream()
                .mapToLong(String::length)
                .sum();
            
            return new FileStats(path.getFileName().toString(), lineCount, wordCount, charCount);
        } catch (IOException e) {
            return null;
        }
    }
    
    /**
     * Search for text pattern in files
     */
    public List<SearchResult> searchInFiles(Path root, String glob, String pattern) {
        try (Stream<Path> paths = Files.walk(root)) {
            PathMatcher matcher = FileSystems.getDefault().getPathMatcher("glob:" + glob);
            
            return paths
                .filter(Files::isRegularFile)
                .filter(p -> matcher.matches(p.getFileName()))
                .parallel()
                .flatMap(path -> searchInFile(path, pattern).stream())
                .toList();
        } catch (IOException e) {
            return List.of();
        }
    }
    
    private List<SearchResult> searchInFile(Path path, String pattern) {
        List<SearchResult> results = new ArrayList<>();
        try {
            List<String> lines = Files.readAllLines(path);
            for (int i = 0; i < lines.size(); i++) {
                if (lines.get(i).contains(pattern)) {
                    results.add(new SearchResult(
                        path.getFileName().toString(), 
                        i + 1, 
                        lines.get(i).trim()
                    ));
                }
            }
        } catch (IOException e) {
            // Skip unreadable files
        }
        return results;
    }
    
    /**
     * Get word frequency across all files
     */
    public Map<String, Long> getWordFrequency(Path root, String glob) {
        // Common Java keywords to track
        Set<String> keywords = Set.of(
            "class", "interface", "record", "enum", "extends", "implements",
            "public", "private", "protected", "static", "final", "abstract",
            "void", "int", "String", "boolean", "long", "double", "float",
            "if", "else", "for", "while", "switch", "case", "return",
            "try", "catch", "finally", "throw", "throws", "new", "null",
            "import", "package", "this", "super", "synchronized", "volatile"
        );
        
        try (Stream<Path> paths = Files.walk(root)) {
            PathMatcher matcher = FileSystems.getDefault().getPathMatcher("glob:" + glob);
            
            return paths
                .filter(Files::isRegularFile)
                .filter(p -> matcher.matches(p.getFileName()))
                .parallel()
                .flatMap(path -> {
                    try {
                        return Files.lines(path);
                    } catch (IOException e) {
                        return Stream.empty();
                    }
                })
                .flatMap(line -> Arrays.stream(line.split("[^a-zA-Z]+")))
                .filter(w -> !w.isBlank())
                .filter(keywords::contains)
                .collect(Collectors.groupingByConcurrent(
                    w -> w,
                    Collectors.counting()
                ));
        } catch (IOException e) {
            return Map.of();
        }
    }
}
