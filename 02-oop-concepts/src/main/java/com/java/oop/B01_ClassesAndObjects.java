package com.java.oop;

/**
 * ============================================
 * CLASSES AND OBJECTS - Behind The Scenes
 * ============================================
 * 
 * NOTES:
 * ------
 * 1. Class Loading:
 *    - ClassLoader loads .class file into memory
 *    - Static blocks execute once during loading
 *    - Static variables initialized
 * 
 * 2. Object Creation Steps:
 *    a) Memory allocated in Heap
 *    b) Instance variables set to default values
 *    c) Instance initializer blocks run (in order)
 *    d) Constructor executes
 * 
 * 3. Constructor Chaining:
 *    - this() calls another constructor in same class
 *    - super() calls parent constructor
 *    - Must be FIRST statement in constructor
 * 
 * 4. Initialization Order:
 *    1. Static members of parent
 *    2. Static members of child
 *    3. Instance members of parent
 *    4. Parent constructor
 *    5. Instance members of child
 *    6. Child constructor
 */
public class B01_ClassesAndObjects {

    public static void main(String[] args) {
        System.out.println("=== Classes and Objects ===\n");

        initializationOrderDemo();
        constructorChainingDemo();
        objectIdentityDemo();
    }

    static void initializationOrderDemo() {
        System.out.println("--- Initialization Order ---");
        System.out.println("Creating Child object...\n");
        new Child();
        System.out.println();
    }

    static void constructorChainingDemo() {
        System.out.println("--- Constructor Chaining ---");
        
        Employee emp1 = new Employee();
        System.out.println("emp1: " + emp1);
        
        Employee emp2 = new Employee("John");
        System.out.println("emp2: " + emp2);
        
        Employee emp3 = new Employee("Jane", "Engineering");
        System.out.println("emp3: " + emp3);
        System.out.println();
    }

    static void objectIdentityDemo() {
        System.out.println("--- Object Identity vs Equality ---");
        
        Employee e1 = new Employee("John");
        Employee e2 = new Employee("John");
        Employee e3 = e1;
        
        // Identity (same object in memory)
        System.out.println("e1 == e2: " + (e1 == e2));  // false
        System.out.println("e1 == e3: " + (e1 == e3));  // true
        
        // Equality (same content - requires equals() override)
        System.out.println("e1.equals(e2): " + e1.equals(e2));  // true (if equals overridden)
        
        // hashCode contract
        System.out.println("e1.hashCode(): " + e1.hashCode());
        System.out.println("e2.hashCode(): " + e2.hashCode());
        System.out.println("Equal objects must have same hashCode: " + 
            (e1.hashCode() == e2.hashCode()));
    }
}

// Demonstrating initialization order
class Parent {
    // Static initializer - runs once when class is loaded
    static {
        System.out.println("1. Parent STATIC block");
    }
    
    static String parentStatic = printAndReturn("2. Parent STATIC variable");
    
    // Instance initializer - runs every time an object is created
    {
        System.out.println("5. Parent INSTANCE block");
    }
    
    String parentInstance = printAndReturn("6. Parent INSTANCE variable");
    
    Parent() {
        System.out.println("7. Parent CONSTRUCTOR");
    }
    
    static String printAndReturn(String msg) {
        System.out.println(msg);
        return msg;
    }
}

class Child extends Parent {
    static {
        System.out.println("3. Child STATIC block");
    }
    
    static String childStatic = printAndReturn("4. Child STATIC variable");
    
    {
        System.out.println("8. Child INSTANCE block");
    }
    
    String childInstance = printAndReturn("9. Child INSTANCE variable");
    
    Child() {
        // super() is implicitly called here first
        System.out.println("10. Child CONSTRUCTOR");
    }
}

// Demonstrating constructor chaining
class Employee {
    private String name;
    private String department;
    private int id;
    private static int counter = 0;
    
    // No-arg constructor
    public Employee() {
        this("Unknown");  // Chain to single-arg constructor
    }
    
    // Single-arg constructor
    public Employee(String name) {
        this(name, "General");  // Chain to two-arg constructor
    }
    
    // Primary constructor
    public Employee(String name, String department) {
        this.id = ++counter;
        this.name = name;
        this.department = department;
        System.out.println("  Constructor called with name=" + name + ", dept=" + department);
    }
    
    @Override
    public String toString() {
        return "Employee[id=" + id + ", name=" + name + ", dept=" + department + "]";
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Employee other = (Employee) obj;
        return name != null ? name.equals(other.name) : other.name == null;
    }
    
    @Override
    public int hashCode() {
        return name != null ? name.hashCode() : 0;
    }
}
