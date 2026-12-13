public class Main {
    public static void main(String[] args) {
        CsvStorage.initialize();
        System.out.println("==================================\n       HISAB KITAB CONSOLE        \n==================================");
        while (true) {
            if (!Shopkeeper.loginOrRegister()) break;
            boolean logout = false;
            while (!logout) {
                System.out.println("\n====== " + Shopkeeper.getShopName() + " ======");
                System.out.println("1. Inventory\n2. Customer Khata\n3. Activity History\n4. Logout\n0. Exit");
                int c = ConsoleInput.number("Choose: ", 0);
                if (c == 1) Inventory.menu();
                else if (c == 2) CustomerKhata.menu();
                else if (c == 3) History.show();
                else if (c == 4) { logout = true; System.out.println("Logged out."); }
                else if (c == 0) { System.out.println("Thank you for using Hisab Kitab."); return; }
                else System.out.println("Choose a valid option.");
            }
        }
        System.out.println("Thank you for using Hisab Kitab.");
    }
}
