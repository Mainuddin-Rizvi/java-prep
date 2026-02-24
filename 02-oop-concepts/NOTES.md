# Module 02: OOP Concepts

## Topics Covered

### 1. Classes and Objects (`B01_ClassesAndObjects.java`)

- Class loading and initialization order
- Object creation steps
- Constructor chaining (this(), super())
- Object identity vs equality
- equals() and hashCode() contract

### 2. Inheritance (`B02_Inheritance.java`)

- Types of inheritance
- Method resolution (compile-time vs runtime)
- Method hiding vs overriding
- Field shadowing
- Covariant return types

### 3. Polymorphism (`B03_Polymorphism.java`)

- Compile-time polymorphism (overloading)
- Runtime polymorphism (overriding)
- Virtual method table concept
- Overloading resolution order
- Overriding rules
- instanceof pattern matching (Java 16+)

### 4. Encapsulation & Abstraction (`B04_EncapsulationAbstraction.java`)

- Data hiding with access modifiers
- Defensive copying
- Immutable classes
- Abstract classes vs interfaces
- Default and static methods in interfaces (Java 8+)
- Private methods in interfaces (Java 9+)
- Diamond problem resolution

### 5. Inner Classes (`B05_InnerClasses.java`)

- Non-static inner classes (implicit outer reference)
- Static nested classes (no outer reference)
- Local classes (effectively final variables)
- Anonymous classes
- Memory leak patterns with inner classes
- Builder pattern example

## Key Takeaways

1. **Initialization Order**: Static parent → Static child → Instance parent → Constructor parent → Instance child → Constructor child

2. **Method Hiding vs Overriding**: Static methods are hidden (compile-time), instance methods are overridden (runtime)

3. **Overloading Resolution**: Exact match → Widening → Boxing → Varargs

4. **Access Widening**: Override can have same or MORE permissive access modifier

5. **Inner Class Memory**: Non-static inner class holds reference to outer - potential memory leak!

6. **Multiple Interface Inheritance**: Must resolve conflicting default methods explicitly

## Practice Exercises

1. Create an immutable class with proper defensive copying
2. Implement a class hierarchy demonstrating covariant return types
3. Create a scenario showing the difference between method hiding and overriding
4. Implement the Observer pattern using interfaces with default methods
5. Refactor an inner class to static nested class to prevent memory leaks
