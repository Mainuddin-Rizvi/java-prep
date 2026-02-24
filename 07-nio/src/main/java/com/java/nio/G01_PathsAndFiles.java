package com.java.nio;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.nio.file.attribute.*;
import java.util.*;
import java.util.stream.*;

/**
 * ============================================
 * NIO.2 (Java 7+) - Behind The Scenes
 * ============================================
 * 
 * NOTES:
 * ------
 * 1. Key Classes:
 *    - Path: represents file/directory path (immutable)
 *    - Paths: factory for Path objects
 *    - Files: utility methods for file operations
 *    - FileSystem: interface to file system
 * 
 * 2. Path vs File:
 *    - Path is NIO.2's replacement for java.io.File
 *    - Path is immutable, File is not
 *    - Path works with Files utility class
 *    - Path can represent non-existent paths
 * 
 * 3. Advantages of NIO.2:
 *    - Better exception handling (specific exceptions)
 *    - Symbolic link support
 *    - File attributes access
 *    - Directory watching
 *    - Atomic operations
 *    - Walkable file tree
 */
public class G01_PathsAndFiles {

    public static void main(String[] args) throws IOException {
        System.out.println("=== NIO.2 Paths and Files ===\n");

        pathBasicsDemo();
        filesOperationsDemo();
        fileAttributesDemo();
        walkFileTreeDemo();
        filesUtilityMethodsDemo();
    }

    static void pathBasicsDemo() {
        System.out.println("--- Path Basics ---");
        
        // Creating paths
        Path path1 = Paths.get("folder/file.txt");
        Path path2 = Paths.get("folder", "subfolder", "file.txt");  // Varargs
        Path path3 = Path.of("/home/user/documents");  // Java 11+
        
        System.out.println("path1: " + path1);
        System.out.println("path2: " + path2);
        
        // Path components
        Path fullPath = Paths.get("/home/user/docs/file.txt");
        System.out.println("\nPath components of " + fullPath + ":");
        System.out.println("  getRoot(): " + fullPath.getRoot());           // /
        System.out.println("  getParent(): " + fullPath.getParent());       // /home/user/docs
        System.out.println("  getFileName(): " + fullPath.getFileName());   // file.txt
        System.out.println("  getNameCount(): " + fullPath.getNameCount()); // 4
        System.out.println("  getName(0): " + fullPath.getName(0));         // home
        
        // Path resolution
        Path base = Paths.get("/home/user");
        Path resolved = base.resolve("documents/file.txt");
        System.out.println("\nresolve: " + resolved);
        
        // Relativize
        Path p1 = Paths.get("/home/user/docs");
        Path p2 = Paths.get("/home/user/music");
        Path relative = p1.relativize(p2);
        System.out.println("relativize: " + relative);  // ../music
        
        // Normalize (removes . and ..)
        Path messy = Paths.get("/home/user/../user/./docs");
        System.out.println("normalize: " + messy.normalize()); // /home/user/docs
        
        // toAbsolutePath
        Path rel = Paths.get("myfile.txt");
        System.out.println("toAbsolutePath: " + rel.toAbsolutePath());
        
        System.out.println();
    }

    static void filesOperationsDemo() throws IOException {
        System.out.println("--- Files Operations ---");
        
        Path testDir = Paths.get("nio_test_dir");
        Path testFile = testDir.resolve("test.txt");
        
        // Create directory
        Files.createDirectories(testDir);  // Creates parents too
        System.out.println("Created directory: " + testDir);
        
        // Create file
        if (!Files.exists(testFile)) {
            Files.createFile(testFile);
            System.out.println("Created file: " + testFile);
        }
        
        // Write to file (simple one-liner!)
        Files.writeString(testFile, "Hello, NIO.2!\nLine 2");  // Java 11+
        System.out.println("Written to file");
        
        // Read from file
        String content = Files.readString(testFile);  // Java 11+
        System.out.println("Read: " + content);
        
        // Read all lines
        List<String> lines = Files.readAllLines(testFile, StandardCharsets.UTF_8);
        System.out.println("Lines: " + lines);
        
        // Copy file
        Path copy = testDir.resolve("test_copy.txt");
        Files.copy(testFile, copy, StandardCopyOption.REPLACE_EXISTING);
        System.out.println("Copied to: " + copy);
        
        // Move/rename file
        Path moved = testDir.resolve("test_moved.txt");
        Files.move(copy, moved, StandardCopyOption.ATOMIC_MOVE);
        System.out.println("Moved to: " + moved);
        
        // Delete
        Files.delete(moved);
        System.out.println("Deleted: " + moved);
        
        // deleteIfExists - doesn't throw if missing
        Files.deleteIfExists(Paths.get("nonexistent.txt"));
        
        // Check methods
        System.out.println("\nFile checks:");
        System.out.println("  exists: " + Files.exists(testFile));
        System.out.println("  isRegularFile: " + Files.isRegularFile(testFile));
        System.out.println("  isDirectory: " + Files.isDirectory(testDir));
        System.out.println("  isReadable: " + Files.isReadable(testFile));
        System.out.println("  isWritable: " + Files.isWritable(testFile));
        System.out.println("  size: " + Files.size(testFile) + " bytes");
        
        // Cleanup
        Files.delete(testFile);
        Files.delete(testDir);
        System.out.println();
    }

    static void fileAttributesDemo() throws IOException {
        System.out.println("--- File Attributes ---");
        
        Path file = Files.createTempFile("test", ".txt");
        
        // Basic attributes
        BasicFileAttributes attrs = Files.readAttributes(file, BasicFileAttributes.class);
        System.out.println("File: " + file.getFileName());
        System.out.println("  Creation time: " + attrs.creationTime());
        System.out.println("  Last modified: " + attrs.lastModifiedTime());
        System.out.println("  Last access: " + attrs.lastAccessTime());
        System.out.println("  Size: " + attrs.size());
        System.out.println("  Is directory: " + attrs.isDirectory());
        System.out.println("  Is symlink: " + attrs.isSymbolicLink());
        
        // Modify attributes
        FileTime newTime = FileTime.fromMillis(System.currentTimeMillis() - 86400000);
        Files.setLastModifiedTime(file, newTime);
        System.out.println("  Modified last modified time");
        
        // Get specific attribute
        Object owner = Files.getAttribute(file, "owner:owner");
        System.out.println("  Owner: " + owner);
        
        // POSIX attributes (Unix-like systems)
        try {
            PosixFileAttributes posix = Files.readAttributes(file, PosixFileAttributes.class);
            System.out.println("  POSIX owner: " + posix.owner());
            System.out.println("  POSIX group: " + posix.group());
            System.out.println("  POSIX permissions: " + PosixFilePermissions.toString(posix.permissions()));
        } catch (UnsupportedOperationException e) {
            System.out.println("  POSIX attributes not supported on this system");
        }
        
        // Cleanup
        Files.delete(file);
        System.out.println();
    }

    static void walkFileTreeDemo() throws IOException {
        System.out.println("--- Walking File Tree ---");
        
        // Create test structure
        Path root = Files.createTempDirectory("walktest");
        Files.createDirectory(root.resolve("subdir1"));
        Files.createDirectory(root.resolve("subdir2"));
        Files.createFile(root.resolve("file1.txt"));
        Files.createFile(root.resolve("subdir1/file2.txt"));
        Files.createFile(root.resolve("subdir2/file3.java"));
        
        // Files.walk - returns Stream<Path>
        System.out.println("Files.walk():");
        try (Stream<Path> paths = Files.walk(root)) {
            paths.forEach(p -> System.out.println("  " + root.relativize(p)));
        }
        
        // With depth limit
        System.out.println("\nWith maxDepth=1:");
        try (Stream<Path> paths = Files.walk(root, 1)) {
            paths.forEach(p -> System.out.println("  " + root.relativize(p)));
        }
        
        // Files.find - with filter
        System.out.println("\nFind .java files:");
        try (Stream<Path> paths = Files.find(root, Integer.MAX_VALUE, 
                (path, attrs) -> path.toString().endsWith(".java"))) {
            paths.forEach(p -> System.out.println("  " + p.getFileName()));
        }
        
        // Files.list - direct children only
        System.out.println("\nDirect children:");
        try (Stream<Path> paths = Files.list(root)) {
            paths.forEach(p -> System.out.println("  " + p.getFileName()));
        }
        
        // Cleanup using walkFileTree with visitor
        Files.walkFileTree(root, new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                Files.delete(file);
                return FileVisitResult.CONTINUE;
            }
            
            @Override
            public FileVisitResult postVisitDirectory(Path dir, IOException exc) throws IOException {
                Files.delete(dir);
                return FileVisitResult.CONTINUE;
            }
        });
        System.out.println("\nCleaned up test directory");
    }

    static void filesUtilityMethodsDemo() throws IOException {
        System.out.println("\n--- Files Utility Methods ---");
        
        Path tempFile = Files.createTempFile("test", ".txt");
        Files.writeString(tempFile, "Line1\nLine2\nLine3");
        
        // lines() - lazy stream (better for large files)
        System.out.println("Files.lines() stream:");
        try (Stream<String> lines = Files.lines(tempFile)) {
            lines.filter(l -> l.contains("2"))
                 .forEach(l -> System.out.println("  " + l));
        }
        
        // Write lines
        Files.write(tempFile, List.of("New Line 1", "New Line 2"));
        
        // Append
        Files.write(tempFile, List.of("Appended"), StandardOpenOption.APPEND);
        
        // Read all bytes
        byte[] bytes = Files.readAllBytes(tempFile);
        System.out.println("Read " + bytes.length + " bytes");
        
        // newBufferedReader/Writer
        try (BufferedReader br = Files.newBufferedReader(tempFile)) {
            System.out.println("First line: " + br.readLine());
        }
        
        // Temp files and directories
        Path tempDir = Files.createTempDirectory("myapp_");
        System.out.println("Temp directory: " + tempDir);
        
        // Cleanup
        Files.delete(tempFile);
        Files.delete(tempDir);
    }
}
