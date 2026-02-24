package com.java.modules;

/**
 * ============================================
 * JAVA 9+ MODULES (JPMS) - Behind The Scenes
 * ============================================
 * 
 * NOTES:
 * ------
 * 1. What is JPMS?
 *    - Java Platform Module System
 *    - Strong encapsulation at package level
 *    - Reliable configuration (explicit dependencies)
 *    - Introduced in Java 9
 * 
 * 2. Module Definition:
 *    - module-info.java in source root
 *    - Declares: exports, requires, provides, opens
 * 
 * 3. Key Directives:
 *    module mymodule {
 *        requires java.sql;           // Dependency
 *        requires transitive java.logging;  // Transitive dep
 *        exports com.mymodule.api;    // Public packages
 *        opens com.mymodule.models to jackson.databind;  // Reflection
 *        provides MyService with MyServiceImpl;  // SPI
 *        uses OtherService;           // SPI consumer
 *    }
 * 
 * 4. Benefits:
 *    - Strong encapsulation (internal packages hidden)
 *    - Smaller runtime (custom JRE with jlink)
 *    - Better startup time
 *    - Clear dependencies
 * 
 * NOTE: This module doesn't have a module-info.java because
 * it's part of a Maven multi-module project that doesn't use JPMS.
 * This file explains the concepts.
 */
public class P01_ModuleSystem {

    public static void main(String[] args) {
        System.out.println("=== Java Module System (JPMS) ===\n");

        moduleInfoExplanation();
        moduleTypesExplanation();
        jlinkExplanation();
        migratingToModulesExplanation();
    }

    static void moduleInfoExplanation() {
        System.out.println("--- module-info.java ---");
        
        System.out.println("""
        Example module-info.java:
        
        ```java
        module com.myapp.core {
            // Dependencies
            requires java.sql;
            requires java.logging;
            requires transitive com.myapp.common;  // Transitive
            
            // Exported packages (public API)
            exports com.myapp.core.api;
            exports com.myapp.core.models;
            
            // Qualified export (only to specific module)
            exports com.myapp.core.internal to com.myapp.web;
            
            // Open for reflection (frameworks like Jackson, Spring)
            opens com.myapp.core.models to com.fasterxml.jackson.databind;
            
            // Open entire module for reflection
            // open module com.myapp.core { ... }
            
            // Service Provider Interface (SPI)
            provides com.myapp.spi.PaymentProcessor 
                with com.myapp.core.impl.CreditCardProcessor;
            
            uses com.myapp.spi.NotificationService;
        }
        ```
        
        Directives:
        ┌──────────────────────┬────────────────────────────────────┐
        │ requires             │ Declare module dependency          │
        │ requires transitive  │ Expose dependency to consumers     │
        │ exports              │ Make package public                │
        │ exports ... to       │ Qualified export to specific module│
        │ opens                │ Allow reflection access            │
        │ opens ... to         │ Qualified open for reflection      │
        │ provides ... with    │ Provide service implementation     │
        │ uses                 │ Consume service                    │
        └──────────────────────┴────────────────────────────────────┘
        """);
    }

    static void moduleTypesExplanation() {
        System.out.println("--- Module Types ---");
        
        System.out.println("""
        1. Named Module
           - Has module-info.java
           - Explicit dependencies and exports
           
        2. Automatic Module
           - JAR on module path without module-info.java
           - Module name from JAR filename
           - Exports all packages
           - Reads all other modules
           
        3. Unnamed Module
           - Code on classpath (old style)
           - Can read all named modules
           - Cannot be required by named modules
        
        Migration Strategy:
        ┌─────────────────────────────────────────────────────────┐
        │ 1. Start with classpath (unnamed module)               │
        │ 2. Move JARs to module path (automatic modules)        │
        │ 3. Add module-info.java gradually (named modules)      │
        └─────────────────────────────────────────────────────────┘
        """);
    }

    static void jlinkExplanation() {
        System.out.println("--- jlink - Custom Runtime ---");
        
        System.out.println("""
        jlink creates custom minimal JRE with only needed modules.
        
        Command:
        ```bash
        jlink --module-path $JAVA_HOME/jmods:target/classes \\
              --add-modules com.myapp \\
              --output custom-jre \\
              --strip-debug \\
              --compress=2 \\
              --no-header-files \\
              --no-man-pages
        ```
        
        Benefits:
        - Smaller distribution (can be ~30MB instead of ~300MB)
        - Faster startup
        - Security (only needed modules)
        
        List available modules:
        ```bash
        java --list-modules
        ```
        
        Describe module:
        ```bash
        java --describe-module java.sql
        ```
        """);
    }

    static void migratingToModulesExplanation() {
        System.out.println("--- Migrating to Modules ---");
        
        System.out.println("""
        Step-by-Step Migration:
        
        1. Analyze dependencies:
           ```bash
           jdeps --jdk-internals myapp.jar
           jdeps --generate-module-info out myapp.jar
           ```
        
        2. Fix illegal access:
           - Replace sun.* and com.sun.* usage
           - Use official APIs instead
        
        3. Handle split packages:
           - Same package in multiple JARs = Problem!
           - Must merge or rename
        
        4. Add --add-opens/--add-reads for libs:
           ```bash
           java --add-opens java.base/java.lang=ALL-UNNAMED
           ```
        
        5. Create module-info.java:
           - Start with: jdeps --generate-module-info
           - Review and adjust
        
        Common Issues:
        ┌────────────────────────────┬─────────────────────────────┐
        │ Reflection access denied   │ Add 'opens' directive       │
        │ Package not exported       │ Check exports in dependency │
        │ Split package              │ Merge or relocate           │
        │ Automatic module name      │ Use Automatic-Module-Name   │
        └────────────────────────────┴─────────────────────────────┘
        
        Automatic-Module-Name in MANIFEST.MF:
        ```
        Automatic-Module-Name: com.mylib
        ```
        This provides stable module name before full modularization.
        """);
        
        System.out.println("\n--- Java 9+ APIs ---");
        
        // Using some Java 9+ APIs
        demonstrateJava9APIs();
    }

    static void demonstrateJava9APIs() {
        System.out.println("""
        New APIs in Java 9:
        
        1. Collection Factory Methods:
        """);
        
        var list = java.util.List.of(1, 2, 3);
        var set = java.util.Set.of("a", "b", "c");
        var map = java.util.Map.of("k1", "v1", "k2", "v2");
        
        System.out.println("List.of(): " + list);
        System.out.println("Set.of(): " + set);
        System.out.println("Map.of(): " + map);
        
        System.out.println("""
        
        2. Optional enhancements:
           - ifPresentOrElse()
           - or()
           - stream()
        
        3. Stream enhancements:
           - takeWhile(), dropWhile()
           - ofNullable()
           - iterate() with predicate
        
        4. Private interface methods
        
        5. Try-with-resources enhancement (effectively final)
        
        6. ProcessHandle API
        """);
        
        // ProcessHandle example
        ProcessHandle current = ProcessHandle.current();
        System.out.println("Current PID: " + current.pid());
        System.out.println("Process info: " + current.info().command().orElse("N/A"));
    }
}
