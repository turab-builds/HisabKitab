import java.io.IOException;

public class Inventory {
    public static void menu() {
        while (true) {
            System.out.println("\n====== INVENTORY ======");
            System.out.println("1. Add product\n2. View products\n3. Search product\n4. Update product\n5. Delete product\n6. Low stock\n0. Back");
            int choice = ConsoleInput.number("Choose: ", 0);
            if (choice == 0) return;
            if (choice == 1) add();
            else if (choice == 2) view();
            else if (choice == 3) search();
            else if (choice == 4) update();
            else if (choice == 5) delete();
            else if (choice == 6) lowStock();
            else System.out.println("Choose a valid option.");
        }
    }

    public static int findProduct(String name) {
        for (int i = 0; i < CsvStorage.productCount; i++) {
            if (CsvStorage.products[i][1].equalsIgnoreCase(name)) return i;
        }
        return -1;
    }

    public static void add() {
        CsvStorage.loadProducts();
        if (CsvStorage.productCount == 500) { System.out.println("Product limit reached."); return; }
        String name = ConsoleInput.required("Product name: ");
        if (findProduct(name) != -1) { System.out.println("Product already exists."); return; }
        double price = ConsoleInput.money("Price: Rs. ");
        int stock = ConsoleInput.number("Opening stock: ", 0);
        String[] p = {String.valueOf(CsvStorage.productCount + 1), name, String.valueOf(price), String.valueOf(stock)};
        CsvStorage.products[CsvStorage.productCount] = p;
        CsvStorage.productCount++;
        CsvStorage.saveProducts();
        History.log("PRODUCT_ADDED", name, "Product added", 0);
        System.out.println("Product added.");
    }

    public static void view() {
        CsvStorage.loadProducts();
        if (CsvStorage.productCount == 0) { System.out.println("No products found."); return; }
        System.out.println("\nPRODUCT | PRICE | STOCK");
        for (int i = 0; i < CsvStorage.productCount; i++) {
            System.out.println(CsvStorage.products[i][1] + " | Rs. " + CsvStorage.products[i][2] + " | " + CsvStorage.products[i][3]);
        }
    }

    public static void search() {
        CsvStorage.loadProducts();
        String name = ConsoleInput.required("Product name: ");
        int i = findProduct(name);
        if (i == -1) System.out.println("Product not found.");
        else System.out.println("Name: " + CsvStorage.products[i][1] + " | Price: " + CsvStorage.products[i][2] + " | Stock: " + CsvStorage.products[i][3]);
    }

    public static void update() {
        CsvStorage.loadProducts();
        String name = ConsoleInput.required("Product name: ");
        int i = findProduct(name);
        if (i == -1) { System.out.println("Product not found."); return; }
        while (true) {
            System.out.println("\nUPDATE " + CsvStorage.products[i][1]);
            System.out.println("1. Update price\n2. Update stock\n3. Rename product\n0. Back");
            int c = ConsoleInput.number("Choose: ", 0);
            if (c == 0) return;
            if (c == 1) {
                CsvStorage.products[i][2] = String.valueOf(ConsoleInput.money("New price: Rs. "));
                CsvStorage.saveProducts(); History.log("PRICE_UPDATED", name, "Price changed", 0);
                System.out.println("Price updated.");
            } else if (c == 2) {
                CsvStorage.products[i][3] = String.valueOf(ConsoleInput.number("New stock: ", 0));
                CsvStorage.saveProducts(); History.log("STOCK_UPDATED", name, "Stock changed", 0);
                System.out.println("Stock updated.");
            } else if (c == 3) {
                String newName = ConsoleInput.required("New name: ");
                if (findProduct(newName) != -1) System.out.println("This name is already used.");
                else {
                    CsvStorage.products[i][1] = newName;
                    CsvStorage.saveProducts(); History.log("RENAMED", name, "New name " + newName, 0);
                    System.out.println("Name updated.");
                    name = newName;
                }
            } else System.out.println("Choose a valid option.");
        }
    }

    public static void delete() {
        CsvStorage.loadProducts();
        String name = ConsoleInput.required("Product name: ");
        int i = findProduct(name);
        if (i == -1) { System.out.println("Product not found."); return; }
        if (!ConsoleInput.yesNo("Delete " + name + "?")) return;
        for (int j = i; j < CsvStorage.productCount - 1; j++) CsvStorage.products[j] = CsvStorage.products[j + 1];
        CsvStorage.productCount--;
        CsvStorage.saveProducts(); History.log("PRODUCT_DELETED", name, "Deleted", 0);
        System.out.println("Product deleted.");
    }

    public static void lowStock() {
        CsvStorage.loadProducts();
        boolean found = false;
        for (int i = 0; i < CsvStorage.productCount; i++) {
            if (Integer.parseInt(CsvStorage.products[i][3]) <= 5) {
                System.out.println(CsvStorage.products[i][1] + " - only " + CsvStorage.products[i][3] + " left.");
                found = true;
            }
        }
        if (!found) System.out.println("No low-stock products.");
    }
}
