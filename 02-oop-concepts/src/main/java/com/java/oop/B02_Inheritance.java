package com.java.oop;

/**
 * ============================================
 * INHERITANCE - Behind The Scenes
 * ============================================
 * 
 * NOTES:
 * ------
 * 1. Types of Inheritance:
 *    - Single: A extends B
 *    - Multilevel: A extends B extends C
 *    - Hierarchical: B extends A, C extends A
 *    - NO Multiple class inheritance (Diamond Problem)
 *    - Multiple interface inheritance allowed
 * 
 * 2. Method Resolution (at compile time for overloading):
 *    - Reference type determines which methods are visible
 *    - Actual type determines which implementation runs
 * 
 * 3. super keyword:
 *    - super() - calls parent constructor
 *    - super.method() - calls parent method
 *    - super.field - accesses parent field (even if shadowed)
 * 
 * 4. Method Hiding vs Overriding:
 *    - Static methods are HIDDEN, not overridden
 *    - Instance methods are OVERRIDDEN
 *    - Fields are always HIDDEN (no overriding)
 */
public class B02_Inheritance {

    public static void main(String[] args) {
        System.out.println("=== Inheritance Deep Dive ===\n");

        methodResolutionDemo();
        methodHidingVsOverridingDemo();
        shadowingDemo();
        covariantReturnDemo();
    }

    static void methodResolutionDemo() {
        System.out.println("--- Method Resolution ---");
        
        Animal animal = new Animal();
        Animal dogAsAnimal = new Dog();  // Polymorphism
        Dog dog = new Dog();
        
        // Compile time: uses reference type for method visibility
        // Runtime: uses actual object type for implementation
        
        animal.makeSound();      // Animal's makeSound
        dogAsAnimal.makeSound(); // Dog's makeSound (polymorphism!)
        dog.makeSound();         // Dog's makeSound
        
        // Method overloading resolved at compile time
        animal.eat("food");        // Animal.eat(String)
        dog.eat("bone");           // Dog.eat(String) - Dog doesn't override eat(String)!
        dog.eat("bone", 2);        // Dog.eat(String, int) - overloaded in Dog
        
        // dogAsAnimal.eat("bone", 2);  // Compile error! Animal reference doesn't see Dog's overload
        System.out.println();
    }

    static void methodHidingVsOverridingDemo() {
        System.out.println("--- Method Hiding vs Overriding ---");
        
        Parent2 parent = new Parent2();
        Parent2 childAsParent = new Child2();
        Child2 child = new Child2();
        
        // Instance method - OVERRIDDEN (runtime polymorphism)
        System.out.println("Instance methods (OVERRIDING):");
        parent.instanceMethod();        // Parent's instance method
        childAsParent.instanceMethod(); // Child's instance method (polymorphism!)
        child.instanceMethod();         // Child's instance method
        
        // Static method - HIDDEN (compile-time binding)
        System.out.println("\nStatic methods (HIDING):");
        parent.staticMethod();          // Parent's static method
        childAsParent.staticMethod();   // Parent's static method (NO polymorphism!)
        child.staticMethod();           // Child's static method
        
        System.out.println("\nKey difference: Static uses reference type, instance uses object type");
        System.out.println();
    }

    static void shadowingDemo() {
        System.out.println("--- Field Shadowing ---");
        
        Parent2 parent = new Parent2();
        Parent2 childAsParent = new Child2();
        Child2 child = new Child2();
        
        // Fields are ALWAYS resolved by reference type (no polymorphism for fields!)
        System.out.println("parent.value = " + parent.value);            // 10
        System.out.println("childAsParent.value = " + childAsParent.value); // 10 (Parent's field!)
        System.out.println("child.value = " + child.value);              // 20
        
        // Access parent's shadowed field from child
        System.out.println("((Parent2)child).value = " + ((Parent2)child).value); // 10
        
        System.out.println();
    }

    static void covariantReturnDemo() {
        System.out.println("--- Covariant Return Types ---");
        
        AnimalFactory factory = new DogFactory();
        Animal animal = factory.create();  // Returns Dog, but seen as Animal
        animal.makeSound();
        
        DogFactory dogFactory = new DogFactory();
        Dog dog = dogFactory.create();  // Returns Dog directly
        dog.makeSound();
        
        System.out.println("Covariant return: Override can return subtype of original return type");
    }
}

// Base classes for method resolution demo
class Animal {
    public void makeSound() {
        System.out.println("  Animal makes generic sound");
    }
    
    public void eat(String food) {
        System.out.println("  Animal eats " + food);
    }
}

class Dog extends Animal {
    @Override
    public void makeSound() {
        System.out.println("  Dog barks!");
    }
    
    // Overloaded method (not overriding!)
    public void eat(String food, int times) {
        System.out.println("  Dog eats " + food + " " + times + " times");
    }
}

// Classes for hiding vs overriding demo
class Parent2 {
    public int value = 10;
    
    public void instanceMethod() {
        System.out.println("  Parent's instance method");
    }
    
    public static void staticMethod() {
        System.out.println("  Parent's static method");
    }
}

class Child2 extends Parent2 {
    public int value = 20;  // Shadows parent's field
    
    @Override
    public void instanceMethod() {
        System.out.println("  Child's instance method");
    }
    
    // This HIDES, not overrides (no @Override allowed)
    public static void staticMethod() {
        System.out.println("  Child's static method");
    }
}

// Covariant return type demo
class AnimalFactory {
    public Animal create() {
        return new Animal();
    }
}

class DogFactory extends AnimalFactory {
    @Override
    public Dog create() {  // Covariant return type (Dog instead of Animal)
        return new Dog();
    }
}
