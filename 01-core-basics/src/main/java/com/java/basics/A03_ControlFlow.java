package com.java.basics;

/**
 * ============================================
 * CONTROL FLOW - Behind The Scenes
 * ============================================
 * 
 * NOTES:
 * ------
 * 1. Enhanced switch (Java 12+):
 *    - Arrow syntax (no fall-through)
 *    - Switch expressions (return values)
 *    - yield keyword for blocks
 * 
 * 2. Pattern Matching in switch (Java 17 preview):
 *    - Type patterns
 *    - Guarded patterns with 'when'
 * 
 * 3. Labeled statements:
 *    - break label; exits outer loop
 *    - continue label; continues outer loop
 */
public class A03_ControlFlow {

    public static void main(String[] args) {
        System.out.println("=== Control Flow Practice ===\n");

        traditionalSwitchDemo();
        enhancedSwitchDemo();
        switchExpressionDemo();
        labeledStatementsDemo();
        loopVariationsDemo();
    }

    static void traditionalSwitchDemo() {
        System.out.println("--- Traditional Switch (Fall-through behavior) ---");
        
        int day = 2;
        String dayType;
        
        // Traditional switch - watch for fall-through!
        switch (day) {
            case 1:
            case 2:
            case 3:
            case 4:
            case 5:
                dayType = "Weekday";
                break;  // Without break, falls through to next case!
            case 6:
            case 7:
                dayType = "Weekend";
                break;
            default:
                dayType = "Invalid";
        }
        System.out.println("Day " + day + " is: " + dayType);
        
        // Intentional fall-through demonstration
        System.out.print("Fall-through example for case 1: ");
        switch (1) {
            case 1:
                System.out.print("one ");
                // No break - falls through!
            case 2:
                System.out.print("two ");
                break;
            case 3:
                System.out.print("three");
        }
        System.out.println("\n");
    }

    static void enhancedSwitchDemo() {
        System.out.println("--- Enhanced Switch (Java 14+) - Arrow Syntax ---");
        
        int month = 4;
        
        // Arrow syntax - no fall-through, no break needed
        String quarter = switch (month) {
            case 1, 2, 3 -> "Q1";
            case 4, 5, 6 -> "Q2";
            case 7, 8, 9 -> "Q3";
            case 10, 11, 12 -> "Q4";
            default -> "Invalid month";
        };
        System.out.println("Month " + month + " is in " + quarter);
        
        // Multiple values in one case
        String season = switch (month) {
            case 12, 1, 2 -> "Winter";
            case 3, 4, 5 -> "Spring";
            case 6, 7, 8 -> "Summer";
            case 9, 10, 11 -> "Fall";
            default -> "Invalid";
        };
        System.out.println("Season: " + season);
        System.out.println();
    }

    static void switchExpressionDemo() {
        System.out.println("--- Switch Expression with yield ---");
        
        int dayNum = 3;
        
        // Using yield for block expressions
        String dayName = switch (dayNum) {
            case 1 -> {
                System.out.println("  Processing day 1...");
                yield "Monday";  // yield returns value from block
            }
            case 2 -> "Tuesday";
            case 3 -> {
                String result = "Wednes" + "day";
                yield result;    // Can do computation before yield
            }
            case 4 -> "Thursday";
            case 5 -> "Friday";
            default -> {
                yield "Weekend or Invalid";
            }
        };
        System.out.println("Day " + dayNum + " = " + dayName);
        
        // Switch with enum
        enum Status { PENDING, APPROVED, REJECTED }
        Status status = Status.APPROVED;
        
        int priority = switch (status) {
            case PENDING -> 2;
            case APPROVED -> 1;
            case REJECTED -> 3;
            // No default needed - all enum values covered (exhaustive)
        };
        System.out.println("Status priority: " + priority);
        System.out.println();
    }

    static void labeledStatementsDemo() {
        System.out.println("--- Labeled Statements (break/continue outer loops) ---");
        
        // Breaking out of nested loops
        outer:
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (i == 1 && j == 1) {
                    System.out.println("Breaking outer loop at i=" + i + ", j=" + j);
                    break outer;  // Exits BOTH loops
                }
                System.out.println("  i=" + i + ", j=" + j);
            }
        }
        
        System.out.println();
        
        // Continue outer loop
        System.out.println("Continue outer example:");
        search:
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (j == 1) {
                    System.out.println("  Skipping rest of inner loop at i=" + i);
                    continue search;  // Continues outer loop
                }
                System.out.print("(" + i + "," + j + ") ");
            }
        }
        System.out.println("\n");
    }

    static void loopVariationsDemo() {
        System.out.println("--- Loop Variations ---");
        
        // Enhanced for loop (for-each)
        int[] numbers = {1, 2, 3, 4, 5};
        System.out.print("Enhanced for: ");
        for (int num : numbers) {
            System.out.print(num + " ");
        }
        System.out.println();
        
        // Infinite loop patterns
        // while (true) { ... break; }
        // for (;;) { ... break; }
        // do { ... } while (true);
        
        // Do-while guarantees at least one execution
        int count = 0;
        do {
            System.out.println("Do-while runs at least once, count: " + count);
            count++;
        } while (count < 0);  // Condition is false, but still ran once
        
        // Loop with multiple variables
        System.out.print("Multiple variables: ");
        for (int i = 0, j = 10; i < j; i++, j--) {
            System.out.print("(" + i + "," + j + ") ");
        }
        System.out.println();
    }
}
