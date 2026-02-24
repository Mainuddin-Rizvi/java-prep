package com.java.patterns;

import java.util.*;

/**
 * ============================================
 * CREATIONAL PATTERNS - Behind The Scenes
 * ============================================
 * 
 * Patterns for object creation mechanisms.
 * 
 * Covered:
 * 1. Singleton - Single instance
 * 2. Factory Method - Delegate creation
 * 3. Abstract Factory - Family of objects
 * 4. Builder - Step-by-step construction
 * 5. Prototype - Clone existing objects
 */
public class O01_CreationalPatterns {

    public static void main(String[] args) {
        System.out.println("=== Creational Design Patterns ===\n");

        singletonDemo();
        factoryMethodDemo();
        abstractFactoryDemo();
        builderDemo();
        prototypeDemo();
    }

    static void singletonDemo() {
        System.out.println("--- Singleton Pattern ---");
        
        // Eager initialization
        EagerSingleton e1 = EagerSingleton.getInstance();
        EagerSingleton e2 = EagerSingleton.getInstance();
        System.out.println("Eager: Same instance? " + (e1 == e2));
        
        // Lazy with double-checked locking (thread-safe)
        LazySingleton l1 = LazySingleton.getInstance();
        LazySingleton l2 = LazySingleton.getInstance();
        System.out.println("Lazy: Same instance? " + (l1 == l2));
        
        // Enum singleton (best approach - immune to reflection & serialization)
        EnumSingleton en1 = EnumSingleton.INSTANCE;
        EnumSingleton en2 = EnumSingleton.INSTANCE;
        System.out.println("Enum: Same instance? " + (en1 == en2));
        en1.doSomething();
        
        System.out.println();
    }

    static void factoryMethodDemo() {
        System.out.println("--- Factory Method Pattern ---");
        
        // Factory decides which subclass to create
        NotificationFactory emailFactory = new EmailNotificationFactory();
        NotificationFactory smsFactory = new SMSNotificationFactory();
        
        Notification email = emailFactory.createNotification();
        Notification sms = smsFactory.createNotification();
        
        email.send("Hello!");
        sms.send("Hello!");
        
        // Simple Factory (not a pattern, but common)
        Notification push = NotificationSimpleFactory.create("push");
        push.send("Hello!");
        
        System.out.println();
    }

    static void abstractFactoryDemo() {
        System.out.println("--- Abstract Factory Pattern ---");
        
        // Family of related objects
        GUIFactory windowsFactory = new WindowsFactory();
        GUIFactory macFactory = new MacFactory();
        
        Application windowsApp = new Application(windowsFactory);
        Application macApp = new Application(macFactory);
        
        windowsApp.paint();
        macApp.paint();
        
        System.out.println();
    }

    static void builderDemo() {
        System.out.println("--- Builder Pattern ---");
        
        // Fluent builder
        Pizza pizza = new Pizza.Builder("Large")
            .addCheese(true)
            .addPepperoni(true)
            .addMushrooms(false)
            .build();
        
        System.out.println("Built: " + pizza);
        
        // With required and optional params
        User user = User.builder()
            .name("John")           // Required
            .email("j@example.com") // Required
            .age(30)                // Optional
            .phone("123-456")       // Optional
            .build();
        
        System.out.println("User: " + user);
        
        System.out.println();
    }

    static void prototypeDemo() {
        System.out.println("--- Prototype Pattern ---");
        
        // Clone existing object instead of new
        Shape circle = new Circle(10.0);
        Shape clonedCircle = circle.clone();
        
        System.out.println("Original: " + circle);
        System.out.println("Clone: " + clonedCircle);
        System.out.println("Same object? " + (circle == clonedCircle));
        
        // Prototype registry
        ShapeRegistry registry = new ShapeRegistry();
        registry.addShape("bigCircle", new Circle(100.0));
        registry.addShape("smallRect", new Rectangle(10.0, 20.0));
        
        Shape fromRegistry = registry.getShape("bigCircle");
        System.out.println("From registry: " + fromRegistry);
    }
}

// ========== Singleton Implementations ==========

class EagerSingleton {
    private static final EagerSingleton INSTANCE = new EagerSingleton();
    
    private EagerSingleton() {}
    
    public static EagerSingleton getInstance() {
        return INSTANCE;
    }
}

class LazySingleton {
    private static volatile LazySingleton instance;
    
    private LazySingleton() {}
    
    public static LazySingleton getInstance() {
        if (instance == null) {                    // First check (no locking)
            synchronized (LazySingleton.class) {
                if (instance == null) {            // Second check (with lock)
                    instance = new LazySingleton();
                }
            }
        }
        return instance;
    }
}

enum EnumSingleton {
    INSTANCE;
    
    public void doSomething() {
        System.out.println("Enum singleton doing something");
    }
}

// ========== Factory Method ==========

interface Notification {
    void send(String message);
}

class EmailNotification implements Notification {
    public void send(String message) {
        System.out.println("Email: " + message);
    }
}

class SMSNotification implements Notification {
    public void send(String message) {
        System.out.println("SMS: " + message);
    }
}

class PushNotification implements Notification {
    public void send(String message) {
        System.out.println("Push: " + message);
    }
}

// Factory Method - Creator classes
abstract class NotificationFactory {
    public abstract Notification createNotification();
}

class EmailNotificationFactory extends NotificationFactory {
    public Notification createNotification() {
        return new EmailNotification();
    }
}

class SMSNotificationFactory extends NotificationFactory {
    public Notification createNotification() {
        return new SMSNotification();
    }
}

// Simple Factory (not a design pattern, but useful)
class NotificationSimpleFactory {
    public static Notification create(String type) {
        return switch (type.toLowerCase()) {
            case "email" -> new EmailNotification();
            case "sms" -> new SMSNotification();
            case "push" -> new PushNotification();
            default -> throw new IllegalArgumentException("Unknown type: " + type);
        };
    }
}

// ========== Abstract Factory ==========

// Product families
interface Button {
    void render();
}

interface Checkbox {
    void render();
}

class WindowsButton implements Button {
    public void render() { System.out.println("  Windows Button"); }
}

class MacButton implements Button {
    public void render() { System.out.println("  Mac Button"); }
}

class WindowsCheckbox implements Checkbox {
    public void render() { System.out.println("  Windows Checkbox"); }
}

class MacCheckbox implements Checkbox {
    public void render() { System.out.println("  Mac Checkbox"); }
}

// Abstract Factory
interface GUIFactory {
    Button createButton();
    Checkbox createCheckbox();
}

class WindowsFactory implements GUIFactory {
    public Button createButton() { return new WindowsButton(); }
    public Checkbox createCheckbox() { return new WindowsCheckbox(); }
}

class MacFactory implements GUIFactory {
    public Button createButton() { return new MacButton(); }
    public Checkbox createCheckbox() { return new MacCheckbox(); }
}

class Application {
    private Button button;
    private Checkbox checkbox;
    
    public Application(GUIFactory factory) {
        button = factory.createButton();
        checkbox = factory.createCheckbox();
    }
    
    public void paint() {
        button.render();
        checkbox.render();
    }
}

// ========== Builder ==========

class Pizza {
    private final String size;
    private final boolean cheese;
    private final boolean pepperoni;
    private final boolean mushrooms;
    
    private Pizza(Builder builder) {
        this.size = builder.size;
        this.cheese = builder.cheese;
        this.pepperoni = builder.pepperoni;
        this.mushrooms = builder.mushrooms;
    }
    
    @Override
    public String toString() {
        return "Pizza{size='" + size + "', cheese=" + cheese + 
            ", pepperoni=" + pepperoni + ", mushrooms=" + mushrooms + "}";
    }
    
    static class Builder {
        private final String size;  // Required
        private boolean cheese;
        private boolean pepperoni;
        private boolean mushrooms;
        
        public Builder(String size) {
            this.size = size;
        }
        
        public Builder addCheese(boolean val) { cheese = val; return this; }
        public Builder addPepperoni(boolean val) { pepperoni = val; return this; }
        public Builder addMushrooms(boolean val) { mushrooms = val; return this; }
        
        public Pizza build() {
            return new Pizza(this);
        }
    }
}

// Another builder example with required fields
class User {
    private final String name;
    private final String email;
    private final int age;
    private final String phone;
    
    private User(Builder builder) {
        this.name = builder.name;
        this.email = builder.email;
        this.age = builder.age;
        this.phone = builder.phone;
    }
    
    public static Builder builder() {
        return new Builder();
    }
    
    @Override
    public String toString() {
        return "User{name='" + name + "', email='" + email + 
            "', age=" + age + ", phone='" + phone + "'}";
    }
    
    static class Builder {
        private String name;
        private String email;
        private int age;
        private String phone;
        
        public Builder name(String name) { this.name = name; return this; }
        public Builder email(String email) { this.email = email; return this; }
        public Builder age(int age) { this.age = age; return this; }
        public Builder phone(String phone) { this.phone = phone; return this; }
        
        public User build() {
            if (name == null || email == null) {
                throw new IllegalStateException("name and email are required");
            }
            return new User(this);
        }
    }
}

// ========== Prototype ==========

interface Shape extends Cloneable {
    Shape clone();
}

class Circle implements Shape {
    private double radius;
    
    public Circle(double radius) {
        this.radius = radius;
    }
    
    @Override
    public Shape clone() {
        return new Circle(this.radius);
    }
    
    @Override
    public String toString() {
        return "Circle{radius=" + radius + "}";
    }
}

class Rectangle implements Shape {
    private double width, height;
    
    public Rectangle(double width, double height) {
        this.width = width;
        this.height = height;
    }
    
    @Override
    public Shape clone() {
        return new Rectangle(this.width, this.height);
    }
    
    @Override
    public String toString() {
        return "Rectangle{" + width + "x" + height + "}";
    }
}

class ShapeRegistry {
    private Map<String, Shape> shapes = new HashMap<>();
    
    public void addShape(String id, Shape shape) {
        shapes.put(id, shape);
    }
    
    public Shape getShape(String id) {
        return shapes.get(id).clone();
    }
}
