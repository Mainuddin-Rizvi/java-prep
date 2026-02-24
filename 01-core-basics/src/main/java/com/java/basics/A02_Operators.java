package com.java.basics;

/**
 * ============================================
 * JAVA OPERATORS - Behind The Scenes
 * ============================================
 * 
 * NOTES:
 * ------
 * 1. Arithmetic: +, -, *, /, % (modulus)
 * 
 * 2. Bitwise Operators (work on bits):
 *    - & (AND), | (OR), ^ (XOR), ~ (NOT)
 *    - << (left shift), >> (signed right shift)
 *    - >>> (unsigned right shift)
 * 
 * 3. Short-circuit Evaluation:
 *    - && : if first is false, second is NOT evaluated
 *    - || : if first is true, second is NOT evaluated
 * 
 * 4. Operator Precedence:
 *    - Unary > Multiplicative > Additive > Shift > Relational
 *    - > Equality > Bitwise > Logical > Ternary > Assignment
 */
public class  A02_Operators {

    public static void main(String[] args) {
        System.out.println("=== Operators Practice ===\n");

        bitwiseOperatorsDemo();
        shortCircuitDemo();
        operatorTricksDemo();
    }

    static void bitwiseOperatorsDemo() {
        System.out.println("--- Bitwise Operators ---");
        
        int a = 5;  // Binary: 0101
        int b = 3;  // Binary: 0011
        
        System.out.println("a = 5 (binary: 0101)");
        System.out.println("b = 3 (binary: 0011)");
        System.out.println();
        
        // Bitwise AND: both bits must be 1
        System.out.println("a & b = " + (a & b) + " (binary: " + 
            Integer.toBinaryString(a & b) + ")");  // 0001 = 1
        
        // Bitwise OR: at least one bit must be 1
        System.out.println("a | b = " + (a | b) + " (binary: " + 
            Integer.toBinaryString(a | b) + ")");  // 0111 = 7
        
        // Bitwise XOR: bits must be different
        System.out.println("a ^ b = " + (a ^ b) + " (binary: " + 
            Integer.toBinaryString(a ^ b) + ")");  // 0110 = 6
        
        // Left shift (multiply by 2^n)
        System.out.println("5 << 1 = " + (5 << 1));  // 10 (5 * 2)
        System.out.println("5 << 2 = " + (5 << 2));  // 20 (5 * 4)
        
        // Right shift (divide by 2^n)
        System.out.println("20 >> 2 = " + (20 >> 2)); // 5 (20 / 4)
        
        // Practical use: Check if number is even/odd using bitwise
        int num = 7;
        System.out.println(num + " is " + ((num & 1) == 0 ? "even" : "odd"));
        
        // Swap two numbers without temp variable using XOR
        int x = 10, y = 20;
        System.out.println("Before swap: x=" + x + ", y=" + y);
        x = x ^ y;
        y = x ^ y;
        x = x ^ y;
        System.out.println("After XOR swap: x=" + x + ", y=" + y);
        System.out.println();
    }

    static void shortCircuitDemo() {
        System.out.println("--- Short-Circuit Evaluation ---");
        
        // && short-circuits on false
        boolean result1 = false && evaluate("This won't print (&&)");
        System.out.println("false && ... : second part NOT evaluated");
        
        // || short-circuits on true
        boolean result2 = true || evaluate("This won't print (||)");
        System.out.println("true || ... : second part NOT evaluated");
        
        // Non-short-circuit operators: & and |
        // Both sides ALWAYS evaluated
        // boolean result3 = true | evaluate("This WILL print");
        
        // Practical use: null check before method call
        String str = null;
        if (str != null && str.length() > 0) {  // Safe! No NPE
            System.out.println("String is not empty");
        }
        System.out.println("Short-circuit prevents NullPointerException");
        System.out.println();
    }

    static boolean evaluate(String msg) {
        System.out.println(msg);
        return true;
    }

    static void operatorTricksDemo() {
        System.out.println("--- Operator Tricks & Tips ---");
        
        // Ternary operator chaining
        int score = 85;
        String grade = score >= 90 ? "A" :
                       score >= 80 ? "B" :
                       score >= 70 ? "C" :
                       score >= 60 ? "D" : "F";
        System.out.println("Score " + score + " = Grade " + grade);
        
        // Compound assignment operators
        int n = 10;
        n += 5;   // n = n + 5
        n -= 3;   // n = n - 3
        n *= 2;   // n = n * 2
        n /= 4;   // n = n / 4
        n %= 3;   // n = n % 3
        System.out.println("After compound operations: " + n);
        
        // Pre vs Post increment
        int i = 5;
        System.out.println("i = 5");
        System.out.println("++i = " + (++i)); // 6 (increment first, then use)
        System.out.println("i++ = " + (i++)); // 6 (use first, then increment)
        System.out.println("Final i = " + i); // 7
        
        // Division by zero behavior
        System.out.println("Integer 10/3 = " + (10/3) + " (truncates)");
        System.out.println("Double 10.0/3 = " + (10.0/3));
        System.out.println("Double 10.0/0 = " + (10.0/0)); // Infinity
        // System.out.println(10/0); // ArithmeticException!
    }
}
