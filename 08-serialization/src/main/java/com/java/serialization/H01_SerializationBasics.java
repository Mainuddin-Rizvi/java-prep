package com.java.serialization;

import java.io.*;

/**
 * ============================================
 * SERIALIZATION - Behind The Scenes
 * ============================================
 * 
 * NOTES:
 * ------
 * 1. What is Serialization?
 *    - Converting object state to byte stream
 *    - Deserialization: byte stream back to object
 *    - Uses: persistence, network transfer, caching
 * 
 * 2. Serializable Interface:
 *    - Marker interface (no methods)
 *    - All fields serialized by default
 *    - transient fields are skipped
 *    - static fields are NOT serialized (belong to class)
 * 
 * 3. serialVersionUID:
 *    - Version control for serialization
 *    - If not declared, JVM calculates one
 *    - Mismatch = InvalidClassException
 *    - Always declare explicitly!
 * 
 * 4. Security Concerns:
 *    - Deserialization attacks (untrusted data)
 *    - Consider JSON/XML alternatives
 *    - Use serialization filters (Java 9+)
 */
public class H01_SerializationBasics {

    public static void main(String[] args) {
        System.out.println("=== Serialization Basics ===\n");

        basicSerializationDemo();
        transientFieldDemo();
        inheritanceSerializationDemo();
        customSerializationDemo();
    }

    static void basicSerializationDemo() {
        System.out.println("--- Basic Serialization ---");
        
        Person person = new Person("John", 30, "secret123");
        String filename = "person.ser";
        
        // Serialize
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(filename))) {
            oos.writeObject(person);
            System.out.println("Serialized: " + person);
        } catch (IOException e) {
            e.printStackTrace();
        }
        
        // Deserialize
        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(filename))) {
            Person restored = (Person) ois.readObject();
            System.out.println("Deserialized: " + restored);
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }
        
        // Cleanup
        new File(filename).delete();
        System.out.println();
    }

    static void transientFieldDemo() {
        System.out.println("--- Transient Fields ---");
        
        Person person = new Person("Jane", 25, "password789");
        String filename = "person_transient.ser";
        
        System.out.println("Before: password=" + person.getPassword());
        
        // Serialize and deserialize
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(filename))) {
            oos.writeObject(person);
        } catch (IOException e) {
            e.printStackTrace();
        }
        
        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(filename))) {
            Person restored = (Person) ois.readObject();
            System.out.println("After: password=" + restored.getPassword()); // null!
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }
        
        System.out.println("Transient fields are NOT serialized");
        
        // Cleanup
        new File(filename).delete();
        System.out.println();
    }

    static void inheritanceSerializationDemo() {
        System.out.println("--- Inheritance and Serialization ---");
        
        System.out.println("""
        Rules:
        1. If superclass implements Serializable - all subclasses are serializable
        2. If superclass doesn't implement Serializable:
           - Superclass must have no-arg constructor
           - Superclass fields are NOT serialized
           - Superclass no-arg constructor is called during deserialization
        
        3. If a field's class is not Serializable:
           - NotSerializableException thrown
           - Mark it transient to skip
        """);
        
        Manager manager = new Manager("Bob", 35, "Engineering");
        String filename = "manager.ser";
        
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(filename))) {
            oos.writeObject(manager);
        } catch (IOException e) {
            e.printStackTrace();
        }
        
        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(filename))) {
            Manager restored = (Manager) ois.readObject();
            System.out.println("Restored manager: " + restored);
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }
        
        // Cleanup
        new File(filename).delete();
        System.out.println();
    }

    static void customSerializationDemo() {
        System.out.println("--- Custom Serialization ---");
        
        Account account = new Account("user123", "myPassword");
        String filename = "account.ser";
        
        System.out.println("Original: " + account);
        
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(filename))) {
            oos.writeObject(account);
        } catch (IOException e) {
            e.printStackTrace();
        }
        
        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(filename))) {
            Account restored = (Account) ois.readObject();
            System.out.println("Restored: " + restored);
            System.out.println("Password correctly decrypted: " + 
                account.getPassword().equals(restored.getPassword()));
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }
        
        // Cleanup
        new File(filename).delete();
    }
}

// Basic serializable class
class Person implements Serializable {
    // Always declare explicitly!
    private static final long serialVersionUID = 1L;
    
    private String name;
    private int age;
    private transient String password;  // NOT serialized
    private static int counter = 0;     // NOT serialized (static)
    
    public Person(String name, int age, String password) {
        this.name = name;
        this.age = age;
        this.password = password;
        counter++;
    }
    
    public String getPassword() { return password; }
    
    @Override
    public String toString() {
        return "Person{name='" + name + "', age=" + age + "}";
    }
}

// Subclass inherits serializability
class Manager extends Person {
    private static final long serialVersionUID = 1L;
    
    private String department;
    
    public Manager(String name, int age, String department) {
        super(name, age, null);
        this.department = department;
    }
    
    @Override
    public String toString() {
        return super.toString() + " Manager{department='" + department + "'}";
    }
}

// Custom serialization with writeObject/readObject
class Account implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String username;
    private transient String password;  // Don't serialize plaintext!
    
    public Account(String username, String password) {
        this.username = username;
        this.password = password;
    }
    
    public String getPassword() { return password; }
    
    // Custom serialization
    private void writeObject(ObjectOutputStream oos) throws IOException {
        oos.defaultWriteObject();  // Serialize non-transient fields
        // Encrypt password before writing
        String encrypted = encrypt(password);
        oos.writeObject(encrypted);
    }
    
    // Custom deserialization
    private void readObject(ObjectInputStream ois) 
            throws IOException, ClassNotFoundException {
        ois.defaultReadObject();  // Deserialize non-transient fields
        // Decrypt password after reading
        String encrypted = (String) ois.readObject();
        this.password = decrypt(encrypted);
    }
    
    private String encrypt(String s) {
        // Simple encoding (use real encryption in production!)
        return "ENC:" + new StringBuilder(s).reverse().toString();
    }
    
    private String decrypt(String s) {
        // Simple decoding
        return new StringBuilder(s.substring(4)).reverse().toString();
    }
    
    @Override
    public String toString() {
        return "Account{username='" + username + "', password='***'}";
    }
}
