# Java Advancing - Comprehensive Java Practice Repository

A structured multi-module Maven project covering **Java fundamentals to advanced features (up to Java 17)**. Each module contains extensively commented code explaining the "behind the scenes" of every concept.

## 🎯 Purpose

This repository is designed for Java developers who want to:

- Deepen their understanding of Java internals
- Practice and review core to advanced concepts
- Have a quick reference with detailed explanations
- Prepare for interviews and certifications

## 📁 Project Structure

```
java-advancing/
├── pom.xml (Parent POM with Java 17)
├── README.md
│
├── 01-core-basics/          # Primitives, memory, operators, control flow
├── 02-oop-concepts/         # Classes, inheritance, polymorphism, inner classes
├── 03-exception-handling/   # Exception hierarchy, custom exceptions
├── 04-generics/             # Generics basics, wildcards, PECS
├── 05-collections/          # List, Set, Map implementations, Comparable
├── 06-io-streams/           # Byte/Char streams, buffered, data streams
├── 07-nio/                  # Path, Files API, walking file trees
├── 08-serialization/        # Object serialization, custom serialization
├── 09-multithreading-basics/# Threads, synchronization, wait/notify
├── 10-concurrency-advanced/ # ExecutorService, Locks, Atomic, CompletableFuture
├── 11-functional-programming/# Lambda, functional interfaces, Optional
├── 12-streams-api/          # Stream operations, collectors
├── 13-datetime-api/         # LocalDate, ZonedDateTime, Period, Duration
├── 14-reflection-annotations/# Reflection API, custom annotations
├── 15-design-patterns/      # Creational, Structural, Behavioral patterns
├── 16-java9-modules/        # JPMS, module system concepts
├── 17-modern-java/          # var, records, sealed classes, pattern matching
└── 18-mini-projects/        # Practical projects combining concepts
```

## 🚀 Quick Start

### Prerequisites

- JDK 17 or higher
- Maven 3.6+

### Build

```bash
cd java-advancing
mvn clean compile
```

### Run Individual Classes

```bash
# Run a specific class
cd 01-core-basics
mvn exec:java -Dexec.mainClass="com.java.basics.A01_DataTypes"
```

Or using java directly:

```bash
mvn compile
java -cp target/classes com.java.basics.A01_DataTypes
```

## 📚 Module Guide

### Module 01: Core Java Basics

- **A01_DataTypes**: Primitives, wrapper classes, autoboxing, string pool, integer caching
- **A02_Operators**: All operators, precedence, bitwise operations
- **A03_ControlFlow**: if/switch, loops, labeled break/continue
- **A04_ArraysDeepDive**: Array memory layout, multi-dimensional arrays
- **A05_MemoryManagement**: Stack vs heap, GC basics, reference types

### Module 02: OOP Concepts

- **B01_ClassesAndObjects**: Initialization order, static vs instance
- **B02_Inheritance**: Method overriding, hiding, covariant returns
- **B03_Polymorphism**: Runtime vs compile-time, virtual method table
- **B04_EncapsulationAbstraction**: Access modifiers, interfaces
- **B05_InnerClasses**: Static nested, inner, local, anonymous classes

### Module 03: Exception Handling

- **C01_ExceptionBasics**: Checked vs unchecked, try-with-resources
- **C02_CustomExceptions**: Creating and using custom exceptions

### Module 04: Generics

- **D01_GenericsBasics**: Type parameters, generic classes/methods, erasure
- **D02_Wildcards**: Upper/lower bounds, PECS principle

### Module 05: Collections

- **E01_ListImplementations**: ArrayList vs LinkedList internals
- **E02_SetAndMapImplementations**: HashSet, TreeSet, HashMap, TreeMap
- **E03_ComparableComparator**: Sorting, natural order, custom comparators

### Module 06-08: I/O

- **F01_IOStreams**: Byte and character streams, buffering
- **G01_PathsAndFiles**: NIO.2 Path, Files API
- **H01_SerializationBasics**: Object serialization, transient, custom serialization

### Module 09-10: Concurrency

- **I01_ThreadBasics**: Thread lifecycle, creation methods
- **I02_Synchronization**: synchronized, race conditions, deadlock
- **I03_WaitNotify**: Inter-thread communication
- **J01_ExecutorService**: Thread pools, Callable/Future, CompletableFuture
- **J02_LocksAndAtomic**: ReentrantLock, Atomic classes, concurrent collections

### Module 11-13: Java 8+ Features

- **K01_LambdaExpressions**: Lambda syntax, functional interfaces, method references
- **K02_Optional**: Creating, using Optional, best practices
- **L01_StreamBasics**: Creating streams, intermediate/terminal operations
- **L02_Collectors**: groupingBy, partitioningBy, reducing
- **M01_DateTimeAPI**: LocalDate, ZonedDateTime, Period, Duration, formatting

### Module 14: Reflection & Annotations

- **N01_ReflectionBasics**: Class objects, accessing fields/methods
- **N02_Annotations**: Custom annotations, runtime processing

### Module 15: Design Patterns

- **O01_CreationalPatterns**: Singleton, Factory, Builder, Prototype
- **O02_StructuralPatterns**: Adapter, Decorator, Proxy, Facade, Composite
- **O03_BehavioralPatterns**: Observer, Strategy, Command, Template Method, State

### Module 16-17: Modern Java

- **P01_ModuleSystem**: JPMS concepts, module-info.java
- **Q01_ModernFeatures**: var, switch expressions, records, sealed classes
- **Q02_MoreModernFeatures**: HTTP Client, String methods, Stream improvements

### Module 18: Mini Projects

- **R01_CacheProject**: LRU cache with TTL
- **R02_EventBusProject**: Pub-sub event system
- **R03_FileProcessorProject**: Parallel file processor
- **R04_RateLimiterProject**: Token bucket & sliding window rate limiters

## 📝 Learning Approach

Each Java file follows this structure:

1. **Header Comment**: Concept overview and key points
2. **NOTES Section**: Detailed explanation of internals
3. **Demo Methods**: Runnable examples with output
4. **Comments**: Line-by-line explanations

```java
/**
 * ============================================
 * TOPIC NAME - Behind The Scenes
 * ============================================
 *
 * NOTES:
 * ------
 * 1. Key concept 1
 * 2. Key concept 2
 * ...
 */
```

## 🔧 Configuration

The project uses:

- **Java 17** with preview features enabled
- **JUnit 5** for testing
- **Maven** multi-module structure

To change Java version, update `java.version` in parent pom.xml:

```xml
<properties>
    <java.version>17</java.version>
</properties>
```

## 📖 Additional Resources

- [Oracle Java Documentation](https://docs.oracle.com/en/java/)
- [JEP Index](https://openjdk.org/jeps/) - For Java Enhancement Proposals
- [Effective Java by Joshua Bloch](https://www.oreilly.com/library/view/effective-java/9780134686097/)

## 🤝 Contributing

Feel free to:

- Add more examples to existing modules
- Create new modules for uncovered topics
- Fix any errors or improve explanations
- Add unit tests

## 📜 License

This project is for educational purposes. Feel free to use and modify for your learning journey.

---

**Happy Learning! 🚀**
