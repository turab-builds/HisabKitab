import java.io.FileWriter;
import java.io.File;
import java.io.IOException;
import java.util.Scanner;
import java.time.LocalDateTime;

public class History {
    public static void log(String action, String name, String details, double amount) {
        try {
            FileWriter out = new FileWriter("history.csv", true);
            out.write(LocalDateTime.now() + "," + action + "," + name + "," + details.replace(",", " ") + "," + amount + "\n");
            out.close();
        } catch (IOException e) {
            System.out.println("Could not save history.");
        }
    }

    public static void show() { showFor(""); }
    public static void showCustomer(String name) { showFor(name); }

    public static void showFor(String customerName) {
        try {
            Scanner in = new Scanner(new File("history.csv"));
            System.out.println("\nDATE/TIME | ACTION | NAME | DETAILS | AMOUNT");
            boolean found = false;
            while (in.hasNextLine()) {
                String line = in.nextLine();
                String[] d = line.split(",", -1);
                if (d.length == 5 && !d[0].equals("DateTime")) {
                    if (customerName.length() == 0 || d[2].equalsIgnoreCase(customerName)) {
                        System.out.println(line);
                        found = true;
                    }
                }
            }
            in.close();
            if (!found) System.out.println("No history found.");
        } catch (IOException e) {
            System.out.println("Could not read history.");
        }
    }
}
