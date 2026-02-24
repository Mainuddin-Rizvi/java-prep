package com.java.oop;

import java.util.Objects;

/**
 * ============================================
 * INNER CLASSES - Behind The Scenes
 * ============================================
 * 
 * NOTES:
 * ------
 * 1. Types of Nested Classes:
 *    a) Non-static (Inner Class):
 *       - Has implicit reference to outer instance
 *       - Can access all outer members (including private)
 *       - Each inner instance tied to an outer instance
 * 
 *    b) Static Nested Class:
 *       - No reference to outer instance
 *       - Can only access static members of outer
 *       - Essentially a regular class for namespace purposes
 * 
 *    c) Local Class:
 *       - Defined inside a method
 *       - Can access effectively final local variables
 * 
 *    d) Anonymous Class:
 *       - Unnamed class defined and instantiated in one expression
 *       - Used for quick interface/class implementations
 *       - Being replaced by lambdas for SAM interfaces
 * 
 * 2. Memory Implications:
 *    - Inner class holds reference to outer → potential memory leak!
 *    - Prefer static nested class when outer reference not needed
 */
public class B05_InnerClasses {

    public static void main(String[] args) {
        System.out.println("=== Inner Classes Deep Dive ===\n");

        nonStaticInnerClassDemo();
        staticNestedClassDemo();
        localClassDemo();
        anonymousClassDemo();
        memoryImplicationsDemo();
    }

    static void nonStaticInnerClassDemo() {
        System.out.println("--- Non-static Inner Class ---");
        
        Outer outer = new Outer("OuterInstance");
        
        // Must have outer instance to create inner
        Outer.Inner inner = outer.new Inner("InnerInstance");
        inner.display();
        
        // Inner class accessing outer's private members
        System.out.println();
    }

    static void staticNestedClassDemo() {
        System.out.println("--- Static Nested Class ---");
        
        // No outer instance needed
        Outer.StaticNested nested = new Outer.StaticNested();
        nested.display();
        
        // Common use case: Builder pattern
        User user = new User.Builder("john@example.com")
            .name("John Doe")
            .age(30)
            .build();
        System.out.println(user);
        System.out.println();
    }

    static void localClassDemo() {
        System.out.println("--- Local Class ---");
        
        final String localVar = "I'm effectively final";  // Must be effectively final
        String effectivelyFinal = "Also effectively final";  // No modification, so OK
        
        // Local class defined inside method
        class LocalGreeter {
            void greet() {
                // Can access local variables if effectively final
                System.out.println("Local class says: " + localVar);
                System.out.println("Also: " + effectivelyFinal);
            }
        }
        
        LocalGreeter greeter = new LocalGreeter();
        greeter.greet();
        
        // This would make effectivelyFinal not effectively final:
        // effectivelyFinal = "modified";  // Compile error if LocalGreeter references it
        System.out.println();
    }

    static void anonymousClassDemo() {
        System.out.println("--- Anonymous Class ---");
        
        // Anonymous class implementing interface
        Runnable runnable = new Runnable() {
            private int count = 0;  // Can have fields
            
            @Override
            public void run() {
                count++;
                System.out.println("Anonymous Runnable, count: " + count);
            }
        };
        
        runnable.run();
        runnable.run();
        
        // Anonymous class extending abstract class
        Animal animal = new Animal() {
            @Override
            void sound() {
                System.out.println("Anonymous animal says: ???");
            }
        };
        animal.sound();
        
        // Lambda vs anonymous (for SAM interfaces)
        Runnable lambda = () -> System.out.println("Lambda is cleaner!");
        lambda.run();
        
        // When to use anonymous over lambda:
        // 1. Need to override multiple methods
        // 2. Need fields or state
        // 3. Need 'this' to refer to the anonymous class (lambda's 'this' is enclosing class)
        System.out.println();
    }

    static void memoryImplicationsDemo() {
        System.out.println("--- Memory Implications ---");
        
        System.out.println("""
        INNER CLASS MEMORY LEAK PATTERN:
        
        class Outer {
            private byte[] hugeData = new byte[10_000_000];
            
            class Inner {
                // Implicitly holds reference to Outer
                // Even if Inner is passed elsewhere, Outer can't be GC'd!
            }
        }
        
        SOLUTION: Use static nested class when outer reference not needed
        
        class Outer {
            private byte[] hugeData = new byte[10_000_000];
            
            static class StaticNested {
                // No reference to Outer
                // Outer can be GC'd independently
            }
        }
        
        ANDROID EXAMPLE:
        // Bad - Handler holds reference to Activity
        Handler handler = new Handler() { ... };
        
        // Good - Static inner class with WeakReference
        static class SafeHandler extends Handler {
            WeakReference<Activity> activityRef;
        }
        """);
    }
}

// Outer class for inner class demos
class Outer {
    private String name;
    private static String staticName = "StaticOuter";
    
    public Outer(String name) {
        this.name = name;
    }
    
    // Non-static inner class
    public class Inner {
        private String innerName;
        
        public Inner(String innerName) {
            this.innerName = innerName;
        }
        
        public void display() {
            // Can access outer's private members
            System.out.println("Inner: " + innerName);
            System.out.println("Accessing outer's private name: " + name);
            System.out.println("Outer.this.name: " + Outer.this.name);  // Explicit outer reference
            System.out.println("Accessing static: " + staticName);
        }
    }
    
    // Static nested class
    public static class StaticNested {
        public void display() {
            // Can only access static members
            System.out.println("StaticNested accessing staticName: " + staticName);
            // System.out.println(name);  // Compile error! No outer instance
        }
    }
}

// Builder pattern using static nested class
class User {
    private final String email;
    private final String name;
    private final int age;
    
    private User(Builder builder) {
        this.email = builder.email;
        this.name = builder.name;
        this.age = builder.age;
    }
    
    @Override
    public String toString() {
        return "User{email='" + email + "', name='" + name + "', age=" + age + "}";
    }
    
    // Static nested Builder class
    public static class Builder {
        private final String email;  // Required
        private String name = "";    // Optional
        private int age = 0;         // Optional
        
        public Builder(String email) {
            this.email = Objects.requireNonNull(email);
        }
        
        public Builder name(String name) {
            this.name = name;
            return this;
        }
        
        public Builder age(int age) {
            this.age = age;
            return this;
        }
        
        public User build() {
            return new User(this);
        }
    }
}

// For anonymous class demo
abstract class Animal {
    abstract void sound();
}
