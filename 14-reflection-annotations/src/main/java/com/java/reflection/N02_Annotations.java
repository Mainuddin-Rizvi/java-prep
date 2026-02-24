package com.java.reflection;

import java.lang.annotation.*;
import java.lang.reflect.*;

/**
 * ============================================
 * ANNOTATIONS - Behind The Scenes
 * ============================================
 * 
 * NOTES:
 * ------
 * 1. What are Annotations?
 *    - Metadata about code
 *    - Do not directly affect execution
 *    - Processed by compiler, tools, or at runtime
 * 
 * 2. Retention Policies:
 *    - SOURCE: Discarded by compiler (Lombok, IDE hints)
 *    - CLASS: In bytecode, not runtime (default)
 *    - RUNTIME: Available via reflection
 * 
 * 3. Target Types:
 *    - TYPE, METHOD, FIELD, PARAMETER, CONSTRUCTOR
 *    - LOCAL_VARIABLE, PACKAGE, ANNOTATION_TYPE
 *    - TYPE_PARAMETER, TYPE_USE (Java 8+)
 * 
 * 4. Built-in Annotations:
 *    - @Override, @Deprecated, @SuppressWarnings
 *    - @FunctionalInterface, @SafeVarargs
 */
public class N02_Annotations {

    public static void main(String[] args) throws Exception {
        System.out.println("=== Annotations ===\n");

        builtInAnnotationsDemo();
        createAndUseCustomAnnotationDemo();
        repeatingAnnotationsDemo();
        processAnnotationsDemo();
    }

    static void builtInAnnotationsDemo() {
        System.out.println("--- Built-in Annotations ---");
        
        System.out.println("""
        @Override
        - Ensures method overrides superclass method
        - Compile error if no such method exists
        
        @Deprecated(since="9", forRemoval=true)
        - Marks element as deprecated
        - since: version when deprecated
        - forRemoval: if true, will be removed
        
        @SuppressWarnings("unchecked")
        - Suppresses compiler warnings
        - Common: "unchecked", "deprecation", "rawtypes"
        
        @FunctionalInterface
        - Ensures interface has exactly one abstract method
        
        @SafeVarargs
        - Suppresses heap pollution warning for varargs
        - Only on final/static methods or constructors
        """);
    }

    static void createAndUseCustomAnnotationDemo() throws Exception {
        System.out.println("--- Custom Annotations ---");
        
        // Using our custom annotations
        TestService service = new TestService();
        
        // Check class-level annotation
        if (service.getClass().isAnnotationPresent(Service.class)) {
            Service ann = service.getClass().getAnnotation(Service.class);
            System.out.println("Service: " + ann.value());
            System.out.println("Version: " + ann.version());
        }
        
        // Check method annotation
        Method method = TestService.class.getMethod("findUser", int.class);
        if (method.isAnnotationPresent(Cacheable.class)) {
            Cacheable cache = method.getAnnotation(Cacheable.class);
            System.out.println("Cache TTL: " + cache.ttlSeconds());
        }
        
        // Check parameter annotation
        Parameter[] params = method.getParameters();
        Annotation[][] paramAnnotations = method.getParameterAnnotations();
        for (int i = 0; i < params.length; i++) {
            for (Annotation ann : paramAnnotations[i]) {
                if (ann instanceof NotNull) {
                    System.out.println("Parameter " + params[i].getName() + " is @NotNull");
                }
            }
        }
        
        System.out.println();
    }

    static void repeatingAnnotationsDemo() throws Exception {
        System.out.println("--- Repeating Annotations (Java 8+) ---");
        
        // Get repeated annotations
        Method method = ConfigService.class.getMethod("loadConfig");
        
        // Way 1: Get container
        Schedules container = method.getAnnotation(Schedules.class);
        if (container != null) {
            for (Schedule s : container.value()) {
                System.out.println("Schedule: " + s.cron());
            }
        }
        
        // Way 2: Get by type (recommended)
        Schedule[] schedules = method.getAnnotationsByType(Schedule.class);
        System.out.println("Total schedules: " + schedules.length);
        
        System.out.println();
    }

    static void processAnnotationsDemo() throws Exception {
        System.out.println("--- Processing Annotations at Runtime ---");
        
        // Simple DI-like framework using reflection
        System.out.println("Simulating Dependency Injection:");
        
        Object controller = createAndInject(UserController.class);
        System.out.println("Created: " + controller.getClass().getSimpleName());
        
        // Simple validation framework
        System.out.println("\nSimulating Validation:");
        
        UserDTO user = new UserDTO("", -5);  // Invalid data
        validateObject(user);
    }

    // Simple DI simulation
    @SuppressWarnings("unchecked")
    static <T> T createAndInject(Class<T> clazz) throws Exception {
        T instance = clazz.getDeclaredConstructor().newInstance();
        
        for (Field field : clazz.getDeclaredFields()) {
            if (field.isAnnotationPresent(Inject.class)) {
                field.setAccessible(true);
                // In real DI, would look up in container
                Object dependency = field.getType().getDeclaredConstructor().newInstance();
                field.set(instance, dependency);
                System.out.println("  Injected " + field.getType().getSimpleName() + 
                    " into " + field.getName());
            }
        }
        
        return instance;
    }

    // Simple validation simulation
    static void validateObject(Object obj) throws Exception {
        Class<?> clazz = obj.getClass();
        
        for (Field field : clazz.getDeclaredFields()) {
            field.setAccessible(true);
            Object value = field.get(obj);
            
            // Check @NotEmpty
            if (field.isAnnotationPresent(NotEmpty.class)) {
                NotEmpty ann = field.getAnnotation(NotEmpty.class);
                if (value == null || (value instanceof String s && s.isEmpty())) {
                    System.out.println("  Validation failed: " + ann.message());
                }
            }
            
            // Check @Min
            if (field.isAnnotationPresent(Min.class)) {
                Min ann = field.getAnnotation(Min.class);
                if (value instanceof Number n && n.intValue() < ann.value()) {
                    System.out.println("  Validation failed: " + 
                        field.getName() + " must be >= " + ann.value());
                }
            }
        }
    }
}

// ========== Custom Annotation Definitions ==========

/**
 * Service annotation with retention RUNTIME
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@interface Service {
    String value() default "";
    String version() default "1.0";
}

/**
 * Method-level caching annotation
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
@interface Cacheable {
    int ttlSeconds() default 300;
}

/**
 * Parameter validation
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.PARAMETER)
@interface NotNull {}

/**
 * Repeating annotation - must have container
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
@Repeatable(Schedules.class)  // Container annotation
@interface Schedule {
    String cron();
}

/**
 * Container for repeating Schedule
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
@interface Schedules {
    Schedule[] value();
}

/**
 * Dependency Injection marker
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
@interface Inject {}

/**
 * Validation annotations
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
@interface NotEmpty {
    String message() default "Field must not be empty";
}

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
@interface Min {
    int value();
}

// ========== Classes using the annotations ==========

@Service(value = "UserService", version = "2.0")
class TestService {
    
    @Cacheable(ttlSeconds = 600)
    public String findUser(@NotNull int id) {
        return "User " + id;
    }
}

class ConfigService {
    
    @Schedule(cron = "0 0 * * *")
    @Schedule(cron = "0 12 * * *")
    public void loadConfig() {}
}

// For DI demo
class UserRepository {}

class UserController {
    @Inject
    private UserRepository repository;
}

// For validation demo
class UserDTO {
    @NotEmpty(message = "Name cannot be empty")
    private String name;
    
    @Min(0)
    private int age;
    
    public UserDTO(String name, int age) {
        this.name = name;
        this.age = age;
    }
}
