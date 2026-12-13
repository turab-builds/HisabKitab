import java.io.*;
import java.util.Scanner;

public class CsvStorage {
    public static String[][] products = new String[500][4];
    public static int productCount = 0;
    public static String[][] customers = new String[500][6];
    public static int customerCount = 0;

    public static void initialize() {
        try {
            File f = new File("products.csv");
            if (!f.exists()) f.createNewFile();
            f = new File("khata.csv");
            if (!f.exists()) {
                FileWriter w = new FileWriter(f);
                w.write("CustomerID,CustomerName,Products,Total,Paid,Balance\n");
                w.close();
            }
            f = new File("shopkeeper.csv");
            if (!f.exists()) {
                FileWriter w = new FileWriter(f);
                w.write("OwnerName,ShopName,Username,Salt,PasswordHash\n");
                w.close();
            }
            f = new File("history.csv");
            if (!f.exists()) {
                FileWriter w = new FileWriter(f);
                w.write("DateTime,Action,Name,Details,Amount\n");
                w.close();
            }
        } catch (IOException e) {
            System.out.println("File error: " + e.getMessage());
        }
    }

    public static void loadProducts() {
        productCount = 0;
        try {
            Scanner in = new Scanner(new File("products.csv"));
            while (in.hasNextLine() && productCount < 500) {
                String line = in.nextLine();
                String[] data = line.split(",", -1);
                if (data.length == 4 && isNumber(data[0]) && isNumber(data[2]) && isNumber(data[3])) {
                    products[productCount] = data;
                    productCount++;
                }
            }
            in.close();
        } catch (IOException e) {
            System.out.println("Could not read products file.");
        }
    }

    public static void saveProducts() {
        try {
            FileWriter out = new FileWriter("products.csv");
            for (int i = 0; i < productCount; i++) {
                out.write(products[i][0] + "," + products[i][1] + "," + products[i][2] + "," + products[i][3] + "\n");
            }
            out.close();
        } catch (IOException e) {
            System.out.println("Could not save products: " + e.getMessage());
        }
    }

    public static void loadCustomers() {
        customerCount = 0;
        try {
            Scanner in = new Scanner(new File("khata.csv"));
            while (in.hasNextLine() && customerCount < 500) {
                String line = in.nextLine();
                if (line.startsWith("CustomerID,")) continue;
                String[] data = line.split(",", -1);
                if (data.length == 6) {
                    customers[customerCount] = data;
                    customerCount++;
                }
            }
            in.close();
        } catch (IOException e) {
            System.out.println("Could not read customer file.");
        }
    }

    public static void saveCustomers() {
        try {
            FileWriter out = new FileWriter("khata.csv");
            out.write("CustomerID,CustomerName,Products,Total,Paid,Balance\n");
            for (int i = 0; i < customerCount; i++) {
                String[] c = customers[i];
                out.write(c[0] + "," + c[1] + "," + c[2] + "," + c[3] + "," + c[4] + "," + c[5] + "\n");
            }
            out.close();
        } catch (IOException e) {
            System.out.println("Could not save customers: " + e.getMessage());
        }
    }

    public static boolean isNumber(String value) {
        try { Double.parseDouble(value); return true; }
        catch (NumberFormatException e) { return false; }
    }
}
