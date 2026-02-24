package com.java.oop;

/**
 * ============================================
 * ENCAPSULATION & ABSTRACTION
 * ============================================
 * 
 * NOTES:
 * ------
 * 1. Encapsulation (Data Hiding):
 *    - Private fields + public getters/setters
 *    - Protects internal state
 *    - Allows validation in setters
 *    - Can change implementation without affecting clients
 * 
 * 2. Access Modifiers:
 *    - private: same class only
 *    - default (package-private): same package
 *    - protected: same package + subclasses anywhere
 *    - public: everywhere
 * 
 * 3. Abstraction:
 *    - Abstract classes: partial implementation, single inheritance
 *    - Interfaces: contract only (until Java 8), multiple inheritance
 *    
 * 4. Abstract Class vs Interface (Java 8+):
 *    - Abstract: can have state (fields), constructors, any access modifier
 *    - Interface: constants only, public methods, multiple inheritance
 *    - Interface: default methods, static methods (Java 8+)
 *    - Interface: private methods (Java 9+)
 */
public class B04_EncapsulationAbstraction {

    public static void main(String[] args) {
        System.out.println("=== Encapsulation & Abstraction ===\n");

        encapsulationDemo();
        accessModifiersDemo();
        abstractClassDemo();
        interfaceEvolutionDemo();
    }

    static void encapsulationDemo() {
        System.out.println("--- Encapsulation (Proper Data Hiding) ---");
        
        BankAccount account = new BankAccount("John Doe", 1000);
        
        // Cannot directly access: account.balance = -500; // Compile error!
        
        // Must use controlled methods
        account.deposit(500);
        System.out.println("After deposit: " + account.getBalance());
        
        account.withdraw(200);
        System.out.println("After withdraw: " + account.getBalance());
        
        // Validation prevents invalid states
        account.withdraw(999999);  // Rejected
        System.out.println("After invalid withdraw: " + account.getBalance());
        
        // Defensive copying for mutable objects
        ImmutablePerson person = new ImmutablePerson("John", new String[]{"Reading", "Gaming"});
        String[] hobbies = person.getHobbies();
        hobbies[0] = "HACKED!";  // Try to modify
        System.out.println("\nAttempted modification: " + person.getHobbies()[0]);  // Still "Reading"
        System.out.println();
    }

    static void accessModifiersDemo() {
        System.out.println("--- Access Modifiers ---");
        
        System.out.println("""
        ┌─────────────────────────────────────────────────────────────┐
        │           Access Modifier Visibility                        │
        ├──────────────┬──────────┬─────────┬───────────┬────────────┤
        │   Modifier   │  Class   │ Package │ Subclass  │   World    │
        ├──────────────┼──────────┼─────────┼───────────┼────────────┤
        │   public     │    ✓     │    ✓    │     ✓     │     ✓      │
        │   protected  │    ✓     │    ✓    │     ✓     │     ✗      │
        │   default    │    ✓     │    ✓    │     ✗     │     ✗      │
        │   private    │    ✓     │    ✗    │     ✗     │     ✗      │
        └──────────────┴──────────┴─────────┴───────────┴────────────┘
        
        Note: Protected allows subclass access even in different package!
        """);
    }

    static void abstractClassDemo() {
        System.out.println("--- Abstract Classes ---");
        
        // Cannot instantiate: Vehicle v = new Vehicle(); // Compile error!
        
        Vehicle car = new Car();
        Vehicle bike = new Motorcycle();
        
        car.start();   // Abstract method - implemented by Car
        bike.start();  // Abstract method - implemented by Motorcycle
        
        car.stop();    // Concrete method - inherited from Vehicle
        
        // Template Method Pattern using abstract class
        System.out.println("\nTemplate Method Pattern:");
        DataProcessor csvProcessor = new CsvProcessor();
        csvProcessor.process();  // Template method calls abstract hooks
        System.out.println();
    }

    static void interfaceEvolutionDemo() {
        System.out.println("--- Interface Evolution (Java 8+) ---");
        
        System.out.println("""
        BEFORE Java 8:
        - Only abstract methods
        - Only public static final fields
        
        JAVA 8 added:
        - default methods (with implementation)
        - static methods
        
        JAVA 9 added:
        - private methods (helper for default methods)
        """);
        
        ModernInterface obj = new ModernImplementation();
        
        // Abstract method - must be implemented
        obj.abstractMethod();
        
        // Default method - can be used as-is or overridden
        obj.defaultMethod();
        
        // Static method - called on interface
        ModernInterface.staticMethod();
        
        // Multiple inheritance of behavior via interfaces
        MultiTalent talent = new MultiTalent();
        talent.sing();
        talent.dance();
        // Both interfaces have default greeting() - must resolve conflict!
        talent.greeting();
        System.out.println();
    }
}

// Encapsulation example
class BankAccount {
    private String holder;
    private double balance;  // Private - cannot be accessed directly
    
    public BankAccount(String holder, double initialBalance) {
        this.holder = holder;
        this.balance = initialBalance;
    }
    
    // Getter - read access
    public double getBalance() {
        return balance;
    }
    
    // No setter - balance modified only through controlled methods
    public void deposit(double amount) {
        if (amount > 0) {
            balance += amount;
            System.out.println("Deposited: " + amount);
        }
    }
    
    public boolean withdraw(double amount) {
        if (amount > 0 && amount <= balance) {
            balance -= amount;
            System.out.println("Withdrawn: " + amount);
            return true;
        }
        System.out.println("Invalid withdrawal amount: " + amount);
        return false;
    }
}

// Immutable class with defensive copying
final class ImmutablePerson {  // final - cannot be subclassed
    private final String name;
    private final String[] hobbies;
    
    public ImmutablePerson(String name, String[] hobbies) {
        this.name = name;
        // Defensive copy on construction
        this.hobbies = hobbies.clone();
    }
    
    public String getName() {
        return name;  // String is immutable, safe to return
    }
    
    public String[] getHobbies() {
        // Defensive copy on retrieval
        return hobbies.clone();
    }
}

// Abstract class example
abstract class Vehicle {
    protected String name;
    
    // Constructor in abstract class - called by subclass constructors
    public Vehicle(String name) {
        this.name = name;
    }
    
    // Abstract method - no implementation, must be overridden
    public abstract void start();
    
    // Concrete method - has implementation, can be inherited
    public void stop() {
        System.out.println(name + " stopped");
    }
}

class Car extends Vehicle {
    public Car() {
        super("Car");
    }
    
    @Override
    public void start() {
        System.out.println("Car: Turn key, start engine");
    }
}

class Motorcycle extends Vehicle {
    public Motorcycle() {
        super("Motorcycle");
    }
    
    @Override
    public void start() {
        System.out.println("Motorcycle: Kick start!");
    }
}

// Template Method Pattern
abstract class DataProcessor {
    // Template method - defines the algorithm skeleton
    public final void process() {
        readData();
        processData();
        writeData();
    }
    
    protected abstract void readData();
    protected abstract void processData();
    
    // Hook method - optional override
    protected void writeData() {
        System.out.println("  Writing data to default output");
    }
}

class CsvProcessor extends DataProcessor {
    @Override
    protected void readData() {
        System.out.println("  Reading CSV file");
    }
    
    @Override
    protected void processData() {
        System.out.println("  Processing CSV records");
    }
}

// Modern interface (Java 8+)
interface ModernInterface {
    // Abstract method (traditional)
    void abstractMethod();
    
    // Default method (Java 8+)
    default void defaultMethod() {
        privateHelper();
        System.out.println("Default method in interface");
    }
    
    // Static method (Java 8+)
    static void staticMethod() {
        System.out.println("Static method in interface");
    }
    
    // Private method (Java 9+) - helper for default methods
    private void privateHelper() {
        System.out.println("Private helper method");
    }
}

class ModernImplementation implements ModernInterface {
    @Override
    public void abstractMethod() {
        System.out.println("Implemented abstract method");
    }
    // defaultMethod() and staticMethod() are available without implementation
}

// Multiple inheritance of behavior
interface Singer {
    void sing();
    default void greeting() {
        System.out.println("Hello from Singer!");
    }
}

interface Dancer {
    void dance();
    default void greeting() {
        System.out.println("Hello from Dancer!");
    }
}

class MultiTalent implements Singer, Dancer {
    @Override
    public void sing() {
        System.out.println("Singing...");
    }
    
    @Override
    public void dance() {
        System.out.println("Dancing...");
    }
    
    // MUST override due to diamond problem - both have default greeting()
    @Override
    public void greeting() {
        Singer.super.greeting();  // Call Singer's default
        Dancer.super.greeting();  // Call Dancer's default
        System.out.println("Hello from MultiTalent!");
    }
}
