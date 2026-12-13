import java.util.Scanner;

public class ConsoleInput {
    public static Scanner input = new Scanner(System.in);

    public static String read(String message) {
        System.out.print(message);
        return input.nextLine().trim();
    }

    public static String required(String message) {
        String value;
        do {
            value = read(message);
            if (value.length() == 0 || value.contains(",")) System.out.println("Please enter a value. Do not use commas.");
        } while (value.length() == 0 || value.contains(","));
        return value;
    }

    public static int number(String message, int minimum) {
        while (true) {
            try {
                int n = Integer.parseInt(read(message));
                if (n >= minimum) return n;
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
            System.out.println("Number must be at least " + minimum + ".");
        }
    }

    public static double money(String message) {
        while (true) {
            try {
                double n = Double.parseDouble(read(message));
                if (n > 0) return n;
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid amount.");
            }
            System.out.println("Amount must be greater than zero.");
        }
    }

    public static boolean yesNo(String message) {
        while (true) {
            String answer = read(message + " (y/n): ");
            if (answer.equalsIgnoreCase("y")) return true;
            if (answer.equalsIgnoreCase("n")) return false;
            System.out.println("Enter y or n.");
        }
    }
}
