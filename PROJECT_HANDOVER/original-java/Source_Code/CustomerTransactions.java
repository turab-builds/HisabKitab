public class CustomerTransactions {
    public static void purchase() {
        int i = CustomerKhata.chooseCustomer();
        if (i != -1) recordPurchase(i);
    }

    public static void recordPurchase(int customerIndex) {
        CsvStorage.loadProducts();
        if (CsvStorage.productCount == 0) { System.out.println("Add products to inventory first."); return; }
        double purchaseTotal = 0;
        boolean more = true;
        while (more) {
            Inventory.view();
            String productName = ConsoleInput.required("Product name: ");
            int p = Inventory.findProduct(productName);
            if (p == -1) { System.out.println("Product not found."); continue; }
            int quantity = ConsoleInput.number("Quantity: ", 1);
            int stock = Integer.parseInt(CsvStorage.products[p][3]);
            if (quantity > stock) { System.out.println("Only " + stock + " available."); continue; }
            double amount = quantity * Double.parseDouble(CsvStorage.products[p][2]);
            CsvStorage.products[p][3] = String.valueOf(stock - quantity);
            CsvStorage.saveProducts();
            String[] c = CsvStorage.customers[customerIndex];
            String item = productName + " x " + quantity + " (Rs. " + amount + "); ";
            c[2] = c[2] + item;
            double total = Double.parseDouble(c[3]) + amount;
            c[3] = String.valueOf(total);
            c[5] = String.valueOf(total - Double.parseDouble(c[4]));
            CsvStorage.saveCustomers();
            History.log("PURCHASE", c[1], productName + " x " + quantity, amount);
            purchaseTotal = purchaseTotal + amount;
            more = ConsoleInput.yesNo("Add another product?");
        }
        System.out.println("Purchase total: Rs. " + purchaseTotal);
        BillPrinter.print(CsvStorage.customers[customerIndex]);
    }

    public static void payment() {
        int i = CustomerKhata.chooseCustomer();
        if (i == -1) return;
        String[] c = CsvStorage.customers[i];
        double balance = Double.parseDouble(c[5]);
        if (balance <= 0) { System.out.println("No balance due."); return; }
        double amount = ConsoleInput.money("Payment amount: Rs. ");
        if (amount > balance) { System.out.println("Payment cannot be more than the balance."); return; }
        c[4] = String.valueOf(Double.parseDouble(c[4]) + amount);
        c[5] = String.valueOf(balance - amount);
        CsvStorage.saveCustomers();
        History.log("PAYMENT", c[1], "Payment received", amount);
        System.out.println("Payment received.");
        BillPrinter.print(c);
    }
}
