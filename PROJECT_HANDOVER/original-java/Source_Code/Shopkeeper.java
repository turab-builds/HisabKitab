import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;

public class Shopkeeper {
    public static String owner = "";
    public static String shop = "";

    public static String getShopName() {
        if (shop.length() == 0) return "HISAB KITAB";
        return shop;
    }

    public static boolean loginOrRegister() {
        while (true) {
            System.out.println("\n====== ACCOUNT MENU ======");
            System.out.println("1. Register\n2. Login\n3. Exit");
            int c = ConsoleInput.number("Choose: ", 1);
            if (c == 1) register();
            else if (c == 2) { if (login()) return true; }
            else if (c == 3) return false;
            else System.out.println("Choose 1, 2 or 3.");
        }
    }

    public static void register() {
        String name;
        String shopName;
        String user;
        String pass;

        // Keep asking until the full name is valid.
        while (true) {
            name = ConsoleInput.required("Full name: ");
            boolean valid = true;
            boolean hasLetter = false;
            for (int i = 0; i < name.length(); i++) {
                char ch = name.charAt(i);
                if (Character.isLetter(ch)) hasLetter = true;
                else if (ch != ' ' && ch != '.' && ch != '\'' && ch != '-') valid = false;
            }
            if (valid && hasLetter) break;
            System.out.println("Use letters only in the full name.");
        }

        // Keep asking until the shop name is valid.
        while (true) {
            shopName = ConsoleInput.required("Shop name: ");
            boolean valid = true;
            boolean hasLetter = false;
            for (int i = 0; i < shopName.length(); i++) {
                char ch = shopName.charAt(i);
                if (Character.isLetter(ch)) hasLetter = true;
                else if (!Character.isDigit(ch) && ch != ' ' && ch != '.' && ch != '&' && ch != '-' && ch != 39) valid = false;
            }
            if (valid && hasLetter) break;
            System.out.println("Shop name must contain letters and only valid characters.");
        }

        // Username must have at least 8 English letters and/or digits.
        while (true) {
            user = ConsoleInput.required("Username (8 or more letters/digits): ");
            boolean valid = user.length() >= 8;
            for (int i = 0; i < user.length(); i++) {
                char ch = user.charAt(i);
                if (!((ch >= 'A' && ch <= 'Z') || (ch >= 'a' && ch <= 'z') || (ch >= '0' && ch <= '9'))) valid = false;
            }
            if (!valid) {
                System.out.println("Username must be at least 8 characters and contain English letters and digits only. No spaces or symbols.");
            } else if (user.equalsIgnoreCase(name) || user.equalsIgnoreCase(shopName)) {
                System.out.println("Username must be different from your name and shop name.");
            } else if (usernameExists(user)) {
                System.out.println("Username already exists. Choose another one.");
            } else {
                break;
            }
        }

        // Password must contain uppercase, lowercase, digit and special character.
        while (true) {
            pass = ConsoleInput.required("Password (at least 8 characters): ");
            boolean upper = false;
            boolean lower = false;
            boolean digit = false;
            boolean special = false;
            for (int i = 0; i < pass.length(); i++) {
                char ch = pass.charAt(i);
                if (Character.isUpperCase(ch)) upper = true;
                else if (Character.isLowerCase(ch)) lower = true;
                else if (Character.isDigit(ch)) digit = true;
                else special = true;
            }
            if (pass.length() >= 8 && upper && lower && digit && special && !pass.equalsIgnoreCase(user)) break;
            System.out.println("Password needs 8+ characters, uppercase, lowercase, a digit and a special character. It cannot be the username.");
        }

        while (true) {
            String confirm = ConsoleInput.required("Confirm password: ");
            if (pass.equals(confirm)) break;
            System.out.println("Passwords do not match. Please confirm again.");
        }

        try {
            FileWriter out = new FileWriter("shopkeeper.csv", true);
            out.write(name + "," + shopName + "," + user + ",," + pass + "\n");
            out.close();
            System.out.println("Registration successful. Now login.");
        } catch (IOException e) {
            System.out.println("Could not save account.");
        }
    }

    public static boolean usernameExists(String user) {
        try {
            Scanner in = new Scanner(new File("shopkeeper.csv"));
            while (in.hasNextLine()) {
                String[] d = in.nextLine().split(",", -1);
                if (d.length == 5 && d[2].equalsIgnoreCase(user)) { in.close(); return true; }
            }
            in.close();
        } catch (IOException e) { System.out.println("Could not read accounts."); }
        return false;
    }

    public static boolean login() {
        String user = ConsoleInput.required("Username: ");
        String pass = ConsoleInput.required("Password: ");
        try {
            Scanner in = new Scanner(new File("shopkeeper.csv"));
            while (in.hasNextLine()) {
                String[] d = in.nextLine().split(",", -1);
                if (d.length == 5 && d[2].equalsIgnoreCase(user) && d[3].length() == 0 && d[4].equals(pass)) {
                    owner = d[0]; shop = d[1];
                    in.close();
                    System.out.println("Welcome, " + owner + "!");
                    return true;
                }
            }
            in.close();
        } catch (IOException e) { System.out.println("Could not read accounts."); }
        System.out.println("Incorrect username or password.");
        return false;
    }
}
