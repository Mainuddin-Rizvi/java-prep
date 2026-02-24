package com.java.collections;

import java.util.*;

/**
 * ============================================
 * COMPARABLE & COMPARATOR
 * ============================================
 * 
 * NOTES:
 * ------
 * 1. Comparable<T> (Natural Ordering):
 *    - Interface implemented by class itself
 *    - compareTo(T other) method
 *    - Single natural ordering per class
 *    - Used by: Arrays.sort(), Collections.sort(), TreeSet, TreeMap
 * 
 * 2. Comparator<T> (Custom Ordering):
 *    - External comparison strategy
 *    - compare(T o1, T o2) method
 *    - Multiple comparators per class
 *    - Functional interface (lambda support)
 * 
 * 3. Comparison Result:
 *    - Negative: first < second
 *    - Zero: first == second
 *    - Positive: first > second
 * 
 * 4. Java 8+ Comparator Methods:
 *    - comparing(), thenComparing()
 *    - naturalOrder(), reverseOrder()
 *    - nullsFirst(), nullsLast()
 */
public class E03_ComparableComparator {

    public static void main(String[] args) {
        System.out.println("=== Comparable & Comparator ===\n");

        comparableDemo();
        comparatorDemo();
        comparatorChainingDemo();
        nullHandlingDemo();
    }

    static void comparableDemo() {
        System.out.println("--- Comparable (Natural Ordering) ---");
        
        List<Student> students = new ArrayList<>(List.of(
            new Student("Alice", 22, 3.8),
            new Student("Bob", 20, 3.5),
            new Student("Charlie", 21, 3.9)
        ));
        
        System.out.println("Before sort: " + students);
        Collections.sort(students);  // Uses compareTo
        System.out.println("After sort (by name - natural order): " + students);
        
        // TreeSet uses comparable
        TreeSet<Student> sortedSet = new TreeSet<>(students);
        System.out.println("TreeSet: " + sortedSet);
        
        System.out.println();
    }

    static void comparatorDemo() {
        System.out.println("--- Comparator (Custom Ordering) ---");
        
        List<Student> students = new ArrayList<>(List.of(
            new Student("Alice", 22, 3.8),
            new Student("Bob", 20, 3.5),
            new Student("Charlie", 21, 3.9)
        ));
        
        // Anonymous class comparator
        Comparator<Student> byAge = new Comparator<Student>() {
            @Override
            public int compare(Student s1, Student s2) {
                return Integer.compare(s1.getAge(), s2.getAge());
            }
        };
        
        // Lambda comparator (Java 8+)
        Comparator<Student> byGpa = (s1, s2) -> Double.compare(s2.getGpa(), s1.getGpa());
        
        // Method reference comparator
        Comparator<Student> byName = Comparator.comparing(Student::getName);
        
        students.sort(byAge);
        System.out.println("Sorted by age: " + students);
        
        students.sort(byGpa);
        System.out.println("Sorted by GPA (desc): " + students);
        
        // Reverse order
        students.sort(byAge.reversed());
        System.out.println("Sorted by age (desc): " + students);
        
        System.out.println();
    }

    static void comparatorChainingDemo() {
        System.out.println("--- Comparator Chaining ---");
        
        List<Employee> employees = new ArrayList<>(List.of(
            new Employee("Alice", "Engineering", 75000),
            new Employee("Bob", "Engineering", 85000),
            new Employee("Charlie", "Sales", 80000),
            new Employee("Diana", "Engineering", 75000)
        ));
        
        // Chain comparators: department, then salary, then name
        Comparator<Employee> comparator = Comparator
            .comparing(Employee::getDepartment)
            .thenComparingDouble(Employee::getSalary)
            .thenComparing(Employee::getName);
        
        employees.sort(comparator);
        System.out.println("Sorted by department → salary → name:");
        employees.forEach(e -> System.out.println("  " + e));
        
        // Reverse specific parts
        Comparator<Employee> customOrder = Comparator
            .comparing(Employee::getDepartment)
            .thenComparing(Employee::getSalary, Comparator.reverseOrder());
        
        employees.sort(customOrder);
        System.out.println("\nBy department, salary DESC:");
        employees.forEach(e -> System.out.println("  " + e));
        
        System.out.println();
    }

    static void nullHandlingDemo() {
        System.out.println("--- Null Handling in Comparators ---");
        
        List<String> names = new ArrayList<>(Arrays.asList(
            "Charlie", null, "Alice", "Bob", null
        ));
        
        // nullsFirst - nulls come first
        Comparator<String> nullFirst = Comparator.nullsFirst(Comparator.naturalOrder());
        names.sort(nullFirst);
        System.out.println("Nulls first: " + names);
        
        // nullsLast - nulls come last
        Comparator<String> nullLast = Comparator.nullsLast(Comparator.naturalOrder());
        names.sort(nullLast);
        System.out.println("Nulls last: " + names);
        
        // With custom comparator
        List<Employee> emps = new ArrayList<>(Arrays.asList(
            new Employee("Alice", "Eng", 80000),
            new Employee("Bob", null, 75000),  // null department
            new Employee("Charlie", "Sales", 70000)
        ));
        
        Comparator<Employee> nullSafeDept = Comparator.comparing(
            Employee::getDepartment,
            Comparator.nullsLast(Comparator.naturalOrder())
        );
        
        emps.sort(nullSafeDept);
        System.out.println("\nEmployees (null dept last):");
        emps.forEach(e -> System.out.println("  " + e));
    }
}

// Class with natural ordering
class Student implements Comparable<Student> {
    private String name;
    private int age;
    private double gpa;
    
    public Student(String name, int age, double gpa) {
        this.name = name;
        this.age = age;
        this.gpa = gpa;
    }
    
    // Natural ordering: by name
    @Override
    public int compareTo(Student other) {
        return this.name.compareTo(other.name);
    }
    
    // Getters
    public String getName() { return name; }
    public int getAge() { return age; }
    public double getGpa() { return gpa; }
    
    @Override
    public String toString() {
        return name + "(" + age + ", " + gpa + ")";
    }
}

// Class without natural ordering
class Employee {
    private String name;
    private String department;
    private double salary;
    
    public Employee(String name, String department, double salary) {
        this.name = name;
        this.department = department;
        this.salary = salary;
    }
    
    public String getName() { return name; }
    public String getDepartment() { return department; }
    public double getSalary() { return salary; }
    
    @Override
    public String toString() {
        return name + " [" + department + ", $" + salary + "]";
    }
}
