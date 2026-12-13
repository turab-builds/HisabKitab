# Hisab Kitab – Project Overview

## 1. Purpose

Hisab Kitab is a small-shop management project developed for a first-semester Software Engineering course. Its main purpose is to help a shopkeeper maintain a product list, record customer credit purchases, receive payments, check low stock, and review recorded activity.

## 2. Which project version is the baseline?

Two different project versions were available for inspection:

1. **Latest baseline – Java console version:** `HisabKitab_9_Files.zip`, containing nine Java classes, four CSV files, a Windows batch launcher, and a README. This is the primary implementation described in this handover because it is the newest source archive and matches the nine-class project discussed recently.
2. **Earlier UI version – Java Swing:** `01_Source_Code.zip`, containing 18 Java source files, including Swing pages and a `DataService` class. It is documented separately where relevant. It must not be mixed with the console version without reconciling their different CSV formats and behavior.

The latest nine-class archive is a **console application**, not a Swing application. The older archive is the Swing desktop UI variant.

## 3. Technology stack in the latest version

- Java (the source uses basic Java language features).
- Console input/output through `Scanner` and `System.out`.
- CSV files for persistent data.
- Fixed-size two-dimensional arrays for products and customers (maximum 500 each).
- `File`, `FileWriter`, `Scanner`, exception handling, and `LocalDateTime`.
- Windows batch file for compiling and launching the program.

The source README says the beginner version avoids `ArrayList`, streams, lambdas, `Path`, and advanced file APIs.

## 4. Main features in the latest console version

- Shopkeeper registration and login.
- Product add, view, search, update, rename, and delete.
- Low-stock listing when stock is 5 or fewer.
- Customer Khata creation and viewing.
- Multiple-product customer purchases.
- Automatic stock deduction for recorded purchases.
- Customer total, paid amount, and outstanding balance.
- Payment collection, limited to the customer's outstanding balance.
- Activity history.
- Printed text summary of a customer's Khata.

The latest console version does **not** contain a dashboard, graphical Settings page, configurable credit-alert threshold, or separate cash-sale workflow. Those are found only in the older Swing source archive (and even there, some calculations depend on a different Khata item format).

## 5. Runtime flow

1. `Main.main()` calls `CsvStorage.initialize()` to ensure the CSV files exist.
2. The program displays the account menu through `Shopkeeper.loginOrRegister()`.
3. After a successful login, `Main` displays the shop menu.
4. Inventory operations are delegated to `Inventory`.
5. Customer operations are delegated to `CustomerKhata` and `CustomerTransactions`.
6. Data is loaded from and saved to CSV files through `CsvStorage`.
7. Important operations append rows to `history.csv` through `History.log()`.
8. `BillPrinter` prints the current customer account summary.

## 6. Data ownership and account behavior

The latest console source uses the same four data filenames for every account: `products.csv`, `khata.csv`, `history.csv`, and `shopkeeper.csv`. There is no per-shop filename or owner ID in product, customer, or history rows. Therefore, all registered accounts in this source share the same product inventory, customers, and activity history.

The archive's `Shopkeeper.java` allows registration of more than one account, provided the username is unique. A one-account-only registration restriction was discussed later in chat, but that modified source file was not present in the inspected ZIP. Do not assume that restriction is part of the archived source.

## 7. Important security and data limitations

- The console registration code stores the password as plain text in the fifth CSV field. The column header calls it `PasswordHash`, but the value is not hashed. The fourth `Salt` field is written as empty text.
- CSV values are comma-separated without a general CSV-escaping implementation. `ConsoleInput.required()` blocks commas in required input, but semicolons and colons can still appear in some names even though they are also used as separators in stored purchase descriptions.
- Purchase processing saves the reduced product stock before saving the customer's updated Khata. If the second save fails, inventory and customer records can become inconsistent.
- The current console code is designed for one local program process and does not provide concurrent-write protection.

These are observations about the supplied source, not changes made by this handover.

## 8. Documentation reviewed

The inspected documentation includes the ZIP README and three project reports: `Hisab_Kitab_Revised_Project_Report.docx`, `Hisab_Kitab_Final_Submission_Report.docx`, and the older `Hisab_Kitab_Project_Report(1).docx`. The two newer reports describe a Java console project and match the latest nine-class source. The older report describes an 18-file Swing/AWT application and lists names such as `HisabKitab.java` and `SettingPage.java`; the actual older Swing source archive instead contains `HisabKitabApp.java` and `SettingsPage.java`. Treat the older report as historical/planning documentation, not as an exact inventory of the current source.

The final submission report states that five test cases passed. The test case descriptions are documented in that report, but no automated test files or test execution logs were included, and the tests were not independently rerun for this handover.

## 9. What is included in the inspected archive?

The nine-class ZIP includes all nine Java source files, `products.csv`, `khata.csv`, `shopkeeper.csv`, `history.csv`, `Run_HisabKitab.bat`, and `README.md`. The included CSV files contain headers or are empty; they do not contain a populated shop dataset.
