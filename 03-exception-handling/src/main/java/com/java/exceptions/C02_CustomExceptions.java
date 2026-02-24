package com.java.exceptions;

/**
 * ============================================
 * CUSTOM EXCEPTIONS & BEST PRACTICES
 * ============================================
 * 
 * NOTES:
 * ------
 * 1. When to Create Custom Exceptions:
 *    - Domain-specific error conditions
 *    - Additional data about the error
 *    - Abstracting lower-level exceptions
 * 
 * 2. Custom Exception Best Practices:
 *    - Extend Exception (checked) or RuntimeException (unchecked)
 *    - Provide all standard constructors
 *    - Include helpful error messages
 *    - Make exception serializable
 * 
 * 3. Exception Anti-patterns:
 *    - Don't use exceptions for flow control
 *    - Don't swallow exceptions (empty catch)
 *    - Don't catch Throwable or Error
 *    - Don't log and rethrow (log OR rethrow)
 */
public class C02_CustomExceptions {

    public static void main(String[] args) {
        System.out.println("=== Custom Exceptions & Best Practices ===\n");

        customExceptionDemo();
        exceptionWithDataDemo();
        checkedVsUncheckedCustomDemo();
        antiPatternsDemo();
    }

    static void customExceptionDemo() {
        System.out.println("--- Custom Exception ---");
        
        UserService userService = new UserService();
        
        try {
            userService.createUser("", "password");
        } catch (ValidationException e) {
            System.out.println("Validation failed: " + e.getMessage());
            System.out.println("Field: " + e.getFieldName());
        }
        
        try {
            userService.createUser("john", "123");
        } catch (ValidationException e) {
            System.out.println("Validation failed: " + e.getMessage());
            System.out.println("Field: " + e.getFieldName());
        }
        
        System.out.println();
    }

    static void exceptionWithDataDemo() {
        System.out.println("--- Exception with Additional Data ---");
        
        OrderService orderService = new OrderService();
        
        try {
            orderService.processOrder("ORD-123", -5);
        } catch (OrderProcessingException e) {
            System.out.println("Order processing failed!");
            System.out.println("  Order ID: " + e.getOrderId());
            System.out.println("  Error Code: " + e.getErrorCode());
            System.out.println("  Message: " + e.getMessage());
            System.out.println("  Retryable: " + e.isRetryable());
        }
        
        System.out.println();
    }

    static void checkedVsUncheckedCustomDemo() {
        System.out.println("--- When to use Checked vs Unchecked ---");
        
        System.out.println("""
        USE CHECKED EXCEPTION when:
        - Caller can reasonably recover from the error
        - Error is expected as part of normal operation
        - You want to force caller to handle it
        Examples: IOException, SQLException
        
        USE UNCHECKED (RuntimeException) when:
        - Error represents a bug (programming error)
        - Caller cannot reasonably recover
        - Error should propagate up the call stack
        Examples: NullPointerException, IllegalArgumentException
        
        Modern best practice: Prefer unchecked exceptions
        - Checked exceptions add clutter
        - Often just wrapped and rethrown anyway
        - Spring framework uses unchecked exceptions
        """);
    }

    static void antiPatternsDemo() {
        System.out.println("--- Exception Anti-patterns ---");
        
        System.out.println("""
        1. EMPTY CATCH BLOCK (Swallowing)
           ❌ try { ... } catch (Exception e) { }
           ✅ try { ... } catch (Exception e) { logger.error(...); throw e; }
        
        2. CATCHING TOO BROADLY
           ❌ catch (Exception e) or catch (Throwable t)
           ✅ catch specific exceptions: catch (IOException | SQLException e)
        
        3. LOG AND RETHROW
           ❌ catch (Exception e) { log.error(e); throw e; }
           (Causes duplicate logging up the stack)
           ✅ Log at ONE level OR rethrow with wrapping
        
        4. USING EXCEPTIONS FOR FLOW CONTROL
           ❌ try { Integer.parseInt(s); return true; } catch { return false; }
           ✅ Use validation methods or Optional
        
        5. NOT INCLUDING CAUSE
           ❌ throw new CustomException("Failed");
           ✅ throw new CustomException("Failed", originalException);
        
        6. THROWING FROM FINALLY
           ❌ finally { throw new Exception(); } // Loses original exception!
           ✅ finally { cleanup(); }
        
        7. RETURNING FROM FINALLY
           ❌ finally { return value; } // Overrides try's return!
           ✅ Return only from try/catch
        """);
    }
}

// Custom checked exception with additional data
class ValidationException extends Exception {
    private final String fieldName;
    
    public ValidationException(String fieldName, String message) {
        super(message);
        this.fieldName = fieldName;
    }
    
    public ValidationException(String fieldName, String message, Throwable cause) {
        super(message, cause);
        this.fieldName = fieldName;
    }
    
    public String getFieldName() {
        return fieldName;
    }
}

// Rich exception with multiple data fields
class OrderProcessingException extends RuntimeException {
    private final String orderId;
    private final String errorCode;
    private final boolean retryable;
    
    public OrderProcessingException(String orderId, String errorCode, 
                                    String message, boolean retryable) {
        super(message);
        this.orderId = orderId;
        this.errorCode = errorCode;
        this.retryable = retryable;
    }
    
    public String getOrderId() { return orderId; }
    public String getErrorCode() { return errorCode; }
    public boolean isRetryable() { return retryable; }
}

// Service classes using custom exceptions
class UserService {
    public void createUser(String username, String password) throws ValidationException {
        if (username == null || username.isEmpty()) {
            throw new ValidationException("username", "Username cannot be empty");
        }
        if (password == null || password.length() < 8) {
            throw new ValidationException("password", "Password must be at least 8 characters");
        }
        System.out.println("User created: " + username);
    }
}

class OrderService {
    public void processOrder(String orderId, int quantity) {
        if (quantity <= 0) {
            throw new OrderProcessingException(
                orderId, 
                "INVALID_QUANTITY",
                "Quantity must be positive, got: " + quantity,
                false
            );
        }
        System.out.println("Order processed: " + orderId);
    }
}
