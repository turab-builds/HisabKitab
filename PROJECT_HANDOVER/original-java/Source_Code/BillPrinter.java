public class BillPrinter {
    public static void print(String[] c) {
        System.out.println("\n====== CUSTOMER KHATA ======");
        System.out.println("Customer: " + c[1]);
        System.out.println("Products: " + c[2]);
        System.out.println("Total: Rs. " + c[3]);
        System.out.println("Paid: Rs. " + c[4]);
        System.out.println("Balance: Rs. " + c[5]);
    }
}
