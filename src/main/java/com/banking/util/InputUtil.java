package com.banking.util;

import java.math.BigDecimal;
import java.util.Scanner;

/**
 * Input Utility Class
 * Handles console input operations
 */
public class InputUtil {
    private static final Scanner scanner = new Scanner(System.in);

    /**
     * Read a string from console
     * @param prompt Prompt message
     * @return User input string
     */
    public static String readString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    /**
     * Read an integer from console
     * @param prompt Prompt message
     * @return User input integer
     */
    public static int readInt(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                int value = Integer.parseInt(scanner.nextLine().trim());
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a valid number.");
            }
        }
    }

    /**
     * Read a BigDecimal from console
     * @param prompt Prompt message
     * @return User input BigDecimal
     */
    public static BigDecimal readBigDecimal(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String input = scanner.nextLine().trim();
                BigDecimal value = new BigDecimal(input);
                if (value.compareTo(BigDecimal.ZERO) <= 0) {
                    System.out.println("Amount must be greater than zero!");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a valid decimal number.");
            } catch (Exception e) {
                System.out.println("Invalid input! Please enter a valid amount.");
            }
        }
    }

    /**
     * Read a PIN (masked input simulation)
     * @param prompt Prompt message
     * @return User input PIN
     */
    public static String readPin(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    /**
     * Close the scanner
     */
    public static void close() {
        scanner.close();
    }
}
