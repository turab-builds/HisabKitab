public class CustomerKhata {
    public static void menu() {
        while (true) {
            System.out.println("\n====== CUSTOMER KHATA ======");
            System.out.println("1. Add customer\n2. View customers\n3. Customer details\n4. Record purchase\n5. Receive payment\n0. Back");
            int c = ConsoleInput.number("Choose: ", 0);
            if (c == 0) return;
            if (c == 1) addCustomer();
            else if (c == 2) viewCustomers();
            else if (c == 3) details();
            else if (c == 4) CustomerTransactions.purchase();
            else if (c == 5) CustomerTransactions.payment();
            else System.out.println("Choose a valid option.");
        }
    }

    public static int findCustomer(String name) {
        for (int i = 0; i < CsvStorage.customerCount; i++) {
            if (CsvStorage.customers[i][1].equalsIgnoreCase(name)) return i;
        }
        return -1;
    }

    public static void addCustomer() {
        CsvStorage.loadCustomers();
        if (CsvStorage.customerCount == 500) { System.out.println("Customer limit reached."); return; }
        String name = ConsoleInput.required("Customer name: ");
        if (findCustomer(name) != -1) { System.out.println("Customer already exists."); return; }
        String[] c = {String.valueOf(CsvStorage.customerCount + 1), name, "", "0", "0", "0"};
        CsvStorage.customers[CsvStorage.customerCount] = c;
        CsvStorage.customerCount++;
        CsvStorage.saveCustomers();
        History.log("CUSTOMER_ADDED", name, "Account created", 0);
        System.out.println("Customer added.");
        if (ConsoleInput.yesNo("Record a purchase now?")) CustomerTransactions.recordPurchase(CsvStorage.customerCount - 1);
    }

    public static void viewCustomers() {
        CsvStorage.loadCustomers();
        if (CsvStorage.customerCount == 0) { System.out.println("No customers found."); return; }
        System.out.println("CUSTOMER | TOTAL | BALANCE");
        for (int i = 0; i < CsvStorage.customerCount; i++) {
            String[] c = CsvStorage.customers[i];
            System.out.println(c[1] + " | Rs. " + c[3] + " | Rs. " + c[5]);
        }
    }

    public static int chooseCustomer() {
        CsvStorage.loadCustomers();
        if (CsvStorage.customerCount == 0) { System.out.println("No customers found."); return -1; }
        viewCustomers();
        String name = ConsoleInput.required("Customer name: ");
        int i = findCustomer(name);
        if (i == -1) System.out.println("Customer not found.");
        return i;
    }

    public static void details() {
        int i = chooseCustomer();
        if (i == -1) return;
        BillPrinter.print(CsvStorage.customers[i]);
        History.showCustomer(CsvStorage.customers[i][1]);
    }


}
