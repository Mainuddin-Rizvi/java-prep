package com.java.oop;

/**
 * ============================================
 * POLYMORPHISM - Behind The Scenes
 * ============================================
 * 
 * NOTES:
 * ------
 * 1. Compile-time Polymorphism (Static Binding):
 *    - Method Overloading
 *    - Resolved at compile time
 *    - Based on reference type and argument types
 * 
 * 2. Runtime Polymorphism (Dynamic Binding):
 *    - Method Overriding
 *    - Resolved at runtime via vtable (virtual method table)
 *    - Based on actual object type
 * 
 * 3. Virtual Method Table (vtable):
 *    - Each class has a vtable
 *    - Contains pointers to method implementations
 *    - Object has pointer to its class's vtable
 *    - JVM uses vtable for dynamic dispatch
 * 
 * 4. Rules for Overriding:
 *    - Same method signature (name + parameters)
 *    - Return type: same or covariant (subtype)
 *    - Access: same or more permissive
 *    - Exceptions: same, subtype, or fewer checked exceptions
 *    - Cannot override: final, static, private methods
 */
public class B03_Polymorphism {

    public static void main(String[] args) {
        System.out.println("=== Polymorphism Deep Dive ===\n");

        overloadingRulesDemo();
        overridingRulesDemo();
        polymorphismInActionDemo();
        instanceofPatternMatchingDemo();
    }

    static void overloadingRulesDemo() {
        System.out.println("--- Method Overloading Rules ---");
        
        Calculator calc = new Calculator();
        
        // Different number of parameters
        System.out.println("add(2, 3) = " + calc.add(2, 3));
        System.out.println("add(2, 3, 4) = " + calc.add(2, 3, 4));
        
        // Different parameter types
        System.out.println("add(2.5, 3.5) = " + calc.add(2.5, 3.5));
        
        // Parameter order matters
        System.out.println("add(\"Hello\", 3) = " + calc.add("Hello", 3));
        System.out.println("add(3, \"Hello\") = " + calc.add(3, "Hello"));
        
        // Automatic type promotion in overloading
        byte b = 10;
        System.out.println("add(byte, byte): " + calc.add(b, b)); // Promotes to int
        
        // Varargs - lowest priority in overload resolution
        System.out.println("add(1,2,3,4,5) varargs: " + calc.add(1, 2, 3, 4, 5));
        
        System.out.println("""
        
        Overloading resolution order:
        1. Exact match
        2. Widening primitive conversion (byte -> int -> long -> double)
        3. Boxing/Unboxing (int -> Integer)
        4. Varargs
        """);
    }

    static void overridingRulesDemo() {
        System.out.println("--- Method Overriding Rules ---");
        
        System.out.println("""
        Rules for valid @Override:
        
        1. SIGNATURE: Must match exactly (name + parameters)
        
        2. RETURN TYPE:
           - Same type OR
           - Covariant (subtype of original)
           Parent: Animal getAnimal()
           Child:  Dog getAnimal()  // OK, Dog extends Animal
        
        3. ACCESS MODIFIER:
           - Same OR more permissive
           Parent: protected void method()
           Child:  public void method()  // OK, public > protected
           Child:  private void method() // ERROR! private < protected
        
        4. EXCEPTIONS:
           - Same, fewer, or subtype of checked exceptions
           Parent: void method() throws IOException
           Child:  void method() throws FileNotFoundException // OK
           Child:  void method()  // OK, fewer exceptions
           Child:  void method() throws Exception  // ERROR! broader
        
        5. CANNOT OVERRIDE:
           - private methods (not inherited)
           - final methods (explicitly prevented)
           - static methods (hidden, not overridden)
        """);
        
        // Demonstrate access level rule
        BaseClass base = new DerivedClass();
        base.protectedMethod();  // Calls DerivedClass's public version
    }

    static void polymorphismInActionDemo() {
        System.out.println("--- Polymorphism in Action ---");
        
        // Single array holds different types
        Shape[] shapes = {
            new Circle(5),
            new Rectangle(4, 6),
            new Circle(3)
        };
        
        // Same method call, different behaviors
        for (Shape shape : shapes) {
            System.out.println(shape.getName() + ": area = " + shape.area());
            shape.draw();  // Each shape draws differently
        }
        
        // Calculate total area - polymorphism makes this clean
        double totalArea = 0;
        for (Shape shape : shapes) {
            totalArea += shape.area();
        }
        System.out.println("Total area: " + totalArea);
        System.out.println();
    }

    static void instanceofPatternMatchingDemo() {
        System.out.println("--- instanceof and Pattern Matching (Java 16+) ---");
        
        Object[] objects = {"Hello", 42, 3.14, new Circle(5)};
        
        for (Object obj : objects) {
            // Traditional instanceof (verbose)
            if (obj instanceof String) {
                String s = (String) obj;  // Explicit cast needed
                System.out.println("String: " + s.toUpperCase());
            }
            
            // Pattern matching instanceof (Java 16+)
            if (obj instanceof Integer i) {  // Cast and bind in one!
                System.out.println("Integer: " + (i * 2));
            }
            
            if (obj instanceof Double d) {
                System.out.println("Double: " + d);
            }
            
            if (obj instanceof Shape shape) {
                System.out.println("Shape area: " + shape.area());
            }
        }
    }
}

// Overloading demo
class Calculator {
    public int add(int a, int b) {
        return a + b;
    }
    
    public int add(int a, int b, int c) {
        return a + b + c;
    }
    
    public double add(double a, double b) {
        return a + b;
    }
    
    public String add(String s, int n) {
        return s.repeat(n);
    }
    
    public String add(int n, String s) {
        return n + s;
    }
    
    // Varargs - lowest priority
    public int add(int... numbers) {
        int sum = 0;
        for (int n : numbers) sum += n;
        return sum;
    }
}

// Access level demo
class BaseClass {
    protected void protectedMethod() {
        System.out.println("BaseClass: protected method");
    }
}

class DerivedClass extends BaseClass {
    @Override
    public void protectedMethod() {  // Widened to public - OK!
        System.out.println("DerivedClass: now public method");
    }
}

// Polymorphism demo
abstract class Shape {
    protected String name;
    
    public abstract double area();
    public abstract void draw();
    
    public String getName() {
        return name;
    }
}

class Circle extends Shape {
    private double radius;
    
    public Circle(double radius) {
        this.radius = radius;
        this.name = "Circle";
    }
    
    @Override
    public double area() {
        return Math.PI * radius * radius;
    }
    
    @Override
    public void draw() {
        System.out.println("  Drawing circle with radius " + radius);
    }
}

class Rectangle extends Shape {
    private double width, height;
    
    public Rectangle(double width, double height) {
        this.width = width;
        this.height = height;
        this.name = "Rectangle";
    }
    
    @Override
    public double area() {
        return width * height;
    }
    
    @Override
    public void draw() {
        System.out.println("  Drawing rectangle " + width + "x" + height);
    }
}
