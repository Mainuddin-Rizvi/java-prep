package com.java.exceptions;

import java.io.*;

/**
 * ============================================
 * EXCEPTION HANDLING - Behind The Scenes
 * ============================================
 * 
 * NOTES:
 * ------
 * 1. Exception Hierarchy:
 *    Throwable
 *    ├── Error (don't catch - JVM problems)
 *    │   ├── OutOfMemoryError
 *    │   ├── StackOverflowError
 *    │   └── VirtualMachineError
 *    └── Exception
 *        ├── RuntimeException (UNCHECKED - don't need to declare)
 *        │   ├── NullPointerException
 *        │   ├── ArrayIndexOutOfBoundsException
 *        │   ├── IllegalArgumentException
 *        │   └── ClassCastException
 *        └── Checked Exceptions (MUST handle or declare)
 *            ├── IOException
 *            ├── SQLException
 *            └── ClassNotFoundException
 * 
 * 2. Checked vs Unchecked:
 *    - Checked: compiler forces handling (try-catch or throws)
 *    - Unchecked: RuntimeException & subclasses, Error & subclasses
 * 
 * 3. Best Practices:
 *    - Catch specific exceptions, not generic Exception
 *    - Don't swallow exceptions (empty catch block)
 *    - Use finally for cleanup or try-with-resources
 *    - Throw early, catch late
 */
public class C01_ExceptionBasics {

    public static void main(String[] args) {
        System.out.println("=== Exception Handling Basics ===\n");

        checkedVsUncheckedDemo();
        tryCatchFinallyDemo();
        multiCatchDemo();
        exceptionChainingDemo();
        tryWithResourcesDemo();
    }

    static void checkedVsUncheckedDemo() {
        System.out.println("--- Checked vs Unchecked Exceptions ---");
        
        // Unchecked - RuntimeException (no need to catch/declare)
        try {
            String str = null;
            str.length();  // NullPointerException - unchecked
        } catch (NullPointerException e) {
            System.out.println("Caught NullPointerException (unchecked)");
        }
        
        // Checked - must be caught or declared in method signature
        // File operations throw IOException (checked)
        try {
            readFile("nonexistent.txt");
        } catch (IOException e) {
            System.out.println("Caught IOException (checked): " + e.getMessage());
        }
        
        System.out.println();
    }
    
    // Method declares checked exception
    static void readFile(String path) throws IOException {
        throw new IOException("File not found: " + path);
    }

    static void tryCatchFinallyDemo() {
        System.out.println("--- try-catch-finally Execution Flow ---");
        
        // finally ALWAYS executes (except System.exit())
        try {
            System.out.println("1. try block - before exception");
            int result = 10 / 0;  // ArithmeticException
            System.out.println("This never prints");
        } catch (ArithmeticException e) {
            System.out.println("2. catch block - exception handled");
        } finally {
            System.out.println("3. finally block - ALWAYS executes");
        }
        
        System.out.println("4. After try-catch-finally");
        
        // Return value in finally
        System.out.println("\nReturn in finally example:");
        System.out.println("getValueWithFinally() = " + getValueWithFinally());
        // finally's return OVERRIDES try's return!
        
        System.out.println();
    }
    
    static int getValueWithFinally() {
        try {
            return 1;  // This value is replaced
        } finally {
            return 2;  // This value is returned!
            // Warning: finally should NOT have return statement
        }
    }

    static void multiCatchDemo() {
        System.out.println("--- Multi-catch (Java 7+) ---");
        
        try {
            int choice = 1;
            switch (choice) {
                case 1 -> throw new IOException("IO error");
                case 2 -> throw new NumberFormatException("Parse error");
                case 3 -> throw new IllegalArgumentException("Illegal arg");
            }
        } catch (IOException | NumberFormatException | IllegalArgumentException e) {
            // Multi-catch: handle multiple exceptions the same way
            // 'e' is effectively final here - cannot reassign
            System.out.println("Caught: " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }
        
        // Exception types in multi-catch cannot be related (parent-child)
        // catch (Exception | IOException e) {} // Compile error!
        
        // Order matters: catch more specific first
        try {
            throw new FileNotFoundException("File not found");
        } catch (FileNotFoundException e) {
            System.out.println("Caught FileNotFoundException specifically");
        } catch (IOException e) {
            System.out.println("Caught general IOException");
        }
        
        System.out.println();
    }

    static void exceptionChainingDemo() {
        System.out.println("--- Exception Chaining (Cause) ---");
        
        try {
            performDatabaseOperation();
        } catch (ApplicationException e) {
            System.out.println("Caught: " + e.getMessage());
            System.out.println("Caused by: " + e.getCause());
            
            // Print full stack trace
            System.out.println("\nFull chain:");
            Throwable t = e;
            while (t != null) {
                System.out.println("  " + t.getClass().getSimpleName() + ": " + t.getMessage());
                t = t.getCause();
            }
        }
        System.out.println();
    }
    
    static void performDatabaseOperation() throws ApplicationException {
        try {
            // Simulate low-level exception
            throw new SQLException("Connection timeout");
        } catch (SQLException e) {
            // Wrap in application-specific exception, preserving cause
            throw new ApplicationException("Database operation failed", e);
        }
    }

    static void tryWithResourcesDemo() {
        System.out.println("--- try-with-resources (Java 7+) ---");
        
        // Old way - verbose and error-prone
        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new StringReader("Hello"));
            System.out.println("Old way: " + reader.readLine());
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        
        // New way - try-with-resources (Java 7+)
        try (BufferedReader br = new BufferedReader(new StringReader("World"))) {
            System.out.println("New way: " + br.readLine());
            // br.close() automatically called, even if exception
        } catch (IOException e) {
            e.printStackTrace();
        }
        
        // Multiple resources (closed in reverse order)
        try (MyResource r1 = new MyResource("Resource1");
             MyResource r2 = new MyResource("Resource2")) {
            System.out.println("Using resources...");
            // r2.close() called first, then r1.close()
        }
        
        // Java 9+: can use effectively final variables
        MyResource r3 = new MyResource("Resource3");
        try (r3) {  // No need to declare in try
            System.out.println("Java 9+ syntax");
        }
        
        System.out.println();
    }
}

// Custom application exception
class ApplicationException extends Exception {
    public ApplicationException(String message, Throwable cause) {
        super(message, cause);
    }
}

// SQL exception simulation
class SQLException extends Exception {
    public SQLException(String message) {
        super(message);
    }
}

// AutoCloseable resource for try-with-resources
class MyResource implements AutoCloseable {
    private String name;
    
    public MyResource(String name) {
        this.name = name;
        System.out.println("  " + name + " opened");
    }
    
    @Override
    public void close() {
        System.out.println("  " + name + " closed");
    }
}
