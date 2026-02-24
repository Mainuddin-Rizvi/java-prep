package com.java.reflection;

import java.lang.reflect.*;
import java.util.*;

/**
 * ============================================
 * REFLECTION API - Behind The Scenes
 * ============================================
 * 
 * NOTES:
 * ------
 * 1. What is Reflection?
 *    - Examine/modify class behavior at runtime
 *    - Inspect classes, methods, fields, constructors
 *    - Create instances, invoke methods dynamically
 *    - Used by frameworks (Spring, Hibernate, JUnit)
 * 
 * 2. Entry Points:
 *    - Object.getClass()
 *    - ClassName.class
 *    - Class.forName("fully.qualified.Name")
 * 
 * 3. Performance:
 *    - Slower than direct access
 *    - Bypasses compile-time checks
 *    - Use sparingly in performance-critical code
 * 
 * 4. Security:
 *    - Can access private members with setAccessible(true)
 *    - Module system may restrict access (Java 9+)
 */
public class N01_ReflectionBasics {

    public static void main(String[] args) throws Exception {
        System.out.println("=== Reflection API ===\n");

        classObjectDemo();
        constructorsDemo();
        fieldsDemo();
        methodsDemo();
        dynamicProxyDemo();
    }

    static void classObjectDemo() throws Exception {
        System.out.println("--- Class Object ---");
        
        // Three ways to get Class object
        Class<?> c1 = String.class;
        Class<?> c2 = "hello".getClass();
        Class<?> c3 = Class.forName("java.lang.String");
        
        System.out.println("Same class: " + (c1 == c2 && c2 == c3));
        
        // Class information
        System.out.println("\nClass name: " + c1.getName());
        System.out.println("Simple name: " + c1.getSimpleName());
        System.out.println("Package: " + c1.getPackageName());
        System.out.println("Is interface: " + c1.isInterface());
        System.out.println("Is array: " + c1.isArray());
        System.out.println("Is enum: " + c1.isEnum());
        System.out.println("Is record: " + c1.isRecord());
        
        // Superclass and interfaces
        System.out.println("Superclass: " + c1.getSuperclass());
        System.out.println("Interfaces: " + Arrays.toString(c1.getInterfaces()));
        
        // Modifiers
        int mods = c1.getModifiers();
        System.out.println("Is public: " + Modifier.isPublic(mods));
        System.out.println("Is final: " + Modifier.isFinal(mods));
        
        System.out.println();
    }

    static void constructorsDemo() throws Exception {
        System.out.println("--- Constructors ---");
        
        Class<Person> clazz = Person.class;
        
        // Get all public constructors
        Constructor<?>[] publicCtors = clazz.getConstructors();
        System.out.println("Public constructors: " + publicCtors.length);
        
        // Get all declared constructors (including private)
        Constructor<?>[] allCtors = clazz.getDeclaredConstructors();
        System.out.println("All declared constructors: " + allCtors.length);
        
        // Get specific constructor
        Constructor<Person> ctor = clazz.getConstructor(String.class, int.class);
        System.out.println("Found constructor: " + ctor);
        
        // Create instance using constructor
        Person person = ctor.newInstance("Alice", 30);
        System.out.println("Created: " + person);
        
        // Access private constructor
        Constructor<Person> privateCtor = clazz.getDeclaredConstructor();
        privateCtor.setAccessible(true);  // Bypass private!
        Person defaultPerson = privateCtor.newInstance();
        System.out.println("From private ctor: " + defaultPerson);
        
        // newInstance via Class (deprecated in Java 9+, use constructor)
        // Person p = clazz.newInstance();  // Deprecated
        
        System.out.println();
    }

    static void fieldsDemo() throws Exception {
        System.out.println("--- Fields ---");
        
        Class<Person> clazz = Person.class;
        Person person = new Person("Bob", 25);
        
        // Get public fields (including inherited)
        Field[] publicFields = clazz.getFields();
        System.out.println("Public fields: " + publicFields.length);
        
        // Get all declared fields (only this class)
        Field[] allFields = clazz.getDeclaredFields();
        System.out.println("Declared fields: " + allFields.length);
        for (Field f : allFields) {
            System.out.println("  " + f.getName() + " : " + f.getType().getSimpleName());
        }
        
        // Access field value
        Field nameField = clazz.getDeclaredField("name");
        nameField.setAccessible(true);  // Access private field
        
        String name = (String) nameField.get(person);
        System.out.println("Name value: " + name);
        
        // Modify field value
        nameField.set(person, "Robert");
        System.out.println("Modified: " + person);
        
        // Static field
        Field staticField = clazz.getDeclaredField("count");
        staticField.setAccessible(true);
        System.out.println("Static count: " + staticField.get(null));  // null for static
        
        // Final field modification (HACK - avoid in production!)
        Field finalField = clazz.getDeclaredField("id");
        finalField.setAccessible(true);
        // This may not work properly with inlining optimizations!
        
        System.out.println();
    }

    static void methodsDemo() throws Exception {
        System.out.println("--- Methods ---");
        
        Class<Person> clazz = Person.class;
        Person person = new Person("Charlie", 35);
        
        // Get all public methods (including inherited)
        Method[] publicMethods = clazz.getMethods();
        System.out.println("Public methods: " + publicMethods.length);
        
        // Get declared methods (only this class)
        Method[] declaredMethods = clazz.getDeclaredMethods();
        System.out.println("Declared methods: " + declaredMethods.length);
        for (Method m : declaredMethods) {
            System.out.println("  " + m.getName() + "(" + 
                Arrays.stream(m.getParameterTypes())
                    .map(Class::getSimpleName)
                    .reduce((a,b) -> a + ", " + b).orElse("") + ")");
        }
        
        // Get specific method
        Method greetMethod = clazz.getMethod("greet", String.class);
        System.out.println("\nMethod: " + greetMethod);
        System.out.println("Return type: " + greetMethod.getReturnType());
        System.out.println("Parameters: " + greetMethod.getParameterCount());
        
        // Invoke method
        String result = (String) greetMethod.invoke(person, "World");
        System.out.println("Invoked result: " + result);
        
        // Invoke private method
        Method privateMethod = clazz.getDeclaredMethod("secretMethod");
        privateMethod.setAccessible(true);
        privateMethod.invoke(person);
        
        // Static method
        Method staticMethod = clazz.getMethod("getCount");
        int count = (int) staticMethod.invoke(null);  // null for static
        System.out.println("Static method result: " + count);
        
        System.out.println();
    }

    static void dynamicProxyDemo() {
        System.out.println("--- Dynamic Proxy ---");
        
        // Original implementation
        Greeting original = new GreetingImpl();
        
        // Create proxy
        Greeting proxy = (Greeting) Proxy.newProxyInstance(
            Greeting.class.getClassLoader(),
            new Class<?>[] { Greeting.class },
            new LoggingInvocationHandler(original)
        );
        
        // Use proxy - calls are intercepted
        System.out.println("Calling through proxy:");
        String result = proxy.sayHello("World");
        System.out.println("Result: " + result);
        
        System.out.println("""
        
        Dynamic Proxy:
        - Creates proxy at runtime
        - Must proxy an interface
        - All calls go through InvocationHandler
        - Used by frameworks for AOP, transactions, etc.
        """);
    }
}

// Sample class for reflection
class Person {
    private final int id = 1;
    private String name;
    private int age;
    private static int count = 0;
    
    private Person() {
        this.name = "Unknown";
        this.age = 0;
        count++;
    }
    
    public Person(String name, int age) {
        this.name = name;
        this.age = age;
        count++;
    }
    
    public String greet(String message) {
        return "Hello " + message + ", I'm " + name;
    }
    
    private void secretMethod() {
        System.out.println("Secret method called!");
    }
    
    public static int getCount() {
        return count;
    }
    
    @Override
    public String toString() {
        return "Person{name='" + name + "', age=" + age + "}";
    }
}

// For dynamic proxy demo
interface Greeting {
    String sayHello(String name);
}

class GreetingImpl implements Greeting {
    @Override
    public String sayHello(String name) {
        return "Hello, " + name + "!";
    }
}

class LoggingInvocationHandler implements InvocationHandler {
    private final Object target;
    
    public LoggingInvocationHandler(Object target) {
        this.target = target;
    }
    
    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        System.out.println("  Before: " + method.getName());
        Object result = method.invoke(target, args);
        System.out.println("  After: " + method.getName());
        return result;
    }
}
