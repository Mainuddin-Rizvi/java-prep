# Module 01: Core Java Basics

## Topics Covered

### 1. Data Types (`A01_DataTypes.java`)

- Primitive types (byte, short, int, long, float, double, char, boolean)
- Reference types
- Type literals (binary, octal, hex, underscore)
- Wrapper classes and autoboxing
- Integer caching (-128 to 127)
- String pool and interning

### 2. Operators (`A02_Operators.java`)

- Arithmetic operators
- Bitwise operators (&, |, ^, ~, <<, >>, >>>)
- Short-circuit evaluation (&&, ||)
- Operator precedence
- Practical bitwise tricks

### 3. Control Flow (`A03_ControlFlow.java`)

- Traditional switch (fall-through)
- Enhanced switch (Java 14+)
- Switch expressions with yield
- Labeled statements (break/continue outer loops)
- Loop variations

### 4. Arrays (`A04_ArraysDeepDive.java`)

- Array memory layout
- Multi-dimensional and jagged arrays
- Array covariance dangers
- java.util.Arrays utilities
- Shallow vs deep copy

### 5. Memory Management (`A05_MemoryManagement.java`)

- Stack vs Heap
- JVM memory areas (Stack, Heap, Metaspace)
- Pass-by-value explanation
- Garbage collection basics
- Reference types (Strong, Weak, Soft, Phantom)
- Memory leak patterns

## Key Takeaways

1. **Integer caching**: `Integer a = 127; Integer b = 127;` → `a == b` is true!
2. **String pool**: `"Hello" == "Hello"` is true, but `new String("Hello") == "Hello"` is false
3. **Java is ALWAYS pass-by-value**: Object references are passed by value
4. **Array covariance**: `Object[] arr = new String[10]` compiles but can throw ArrayStoreException
5. **Short-circuit**: `false && expr` never evaluates `expr`

## Practice Exercises

1. Write a method to check if a number is a power of 2 using bitwise operators
2. Implement a custom string pool demonstration
3. Create a program that intentionally causes StackOverflowError
4. Write code demonstrating all reference types (Strong, Weak, Soft, Phantom)
