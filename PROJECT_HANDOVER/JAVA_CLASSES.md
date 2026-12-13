# Java Classes and Responsibilities

## A. Latest nine-class console version

The following describes the source in `HisabKitab_9_Files.zip`.

| Class | Responsibility | Important methods |
|---|---|---|
| `Main` | Application entry point and top-level navigation. | `main(String[] args)` initializes CSV files, runs account flow, opens Inventory/Khata/History menus, handles logout and exit. |
| `Shopkeeper` | Registration, username uniqueness, login, and current shopkeeper display values. | `getShopName()`, `loginOrRegister()`, `register()`, `usernameExists(String user)`, `login()`. Static fields `owner` and `shop` hold the logged-in person's name and shop name. |
| `CsvStorage` | Creates, loads, and saves product and customer CSV data. | `initialize()`, `loadProducts()`, `saveProducts()`, `loadCustomers()`, `saveCustomers()`, `isNumber(String value)`. Holds `products[500][4]`, `customers[500][6]`, and their counts. |
| `Inventory` | Console inventory menu and product operations. | `menu()`, `findProduct(String name)`, `add()`, `view()`, `search()`, `update()`, `delete()`, `lowStock()`. |
| `CustomerKhata` | Customer menu, customer lookup, account creation, listing, and details. | `menu()`, `findCustomer(String name)`, `addCustomer()`, `viewCustomers()`, `chooseCustomer()`, `details()`. |
| `CustomerTransactions` | Records customer purchases and payments. | `purchase()`, `recordPurchase(int customerIndex)`, `payment()`. |
| `ConsoleInput` | Shared input helpers and basic validation loops. | `read(String message)`, `required(String message)`, `number(String message, int minimum)`, `money(String message)`, `yesNo(String message)`. |
| `History` | Appends and displays activity history. | `log(String action, String name, String details, double amount)`, `show()`, `showCustomer(String name)`, `showFor(String customerName)`. |
| `BillPrinter` | Prints a customer's current Khata summary to the console. | `print(String[] c)`. |

### Key class communication

- `Main` calls `CsvStorage.initialize()`, then `Shopkeeper.loginOrRegister()`.
- `Main` calls `Inventory.menu()`, `CustomerKhata.menu()`, and `History.show()`.
- `Inventory` reads/writes `CsvStorage.products` using `CsvStorage.loadProducts()` and `saveProducts()`. It logs actions with `History.log()`.
- `CustomerKhata` reads/writes `CsvStorage.customers`; it delegates purchase and payment actions to `CustomerTransactions`.
- `CustomerTransactions` reads product and customer arrays, updates stock and customer totals, saves both datasets, logs the action, and calls `BillPrinter.print()`.
- `ConsoleInput` is used by the console menus and validation prompts.

### Data fields shared through `CsvStorage`

- `products`: up to 500 rows, four columns: ID, name, price, stock.
- `customers`: up to 500 rows, six columns: ID, name, accumulated product description, total, paid, balance.
- `productCount` and `customerCount`: number of active rows currently loaded into the arrays.

## B. Earlier ten-class console variant

`HisabKitab_10_Files.zip` is a closely related console version. It contains the same main classes and CSV approach, but splits the combined transaction class into two files:

| Class | Responsibility and methods |
|---|---|
| `CustomerPurchase` | Contains `purchase()` and `recordPurchase(int customerIndex)`. It performs the same customer purchase flow described for `CustomerTransactions.recordPurchase()` in the latest version. |
| `CustomerPayment` | Contains `payment()`. It performs the same customer payment flow described for `CustomerTransactions.payment()` in the latest version. |

In this ten-class variant, `CustomerKhata.menu()` calls `CustomerPurchase.purchase()` and `CustomerPayment.payment()`. In the latest nine-class version, those responsibilities are combined in `CustomerTransactions`. The other console classes and core CSV formats are substantially the same.

## C. Earlier Java Swing source archive

The separate `01_Source_Code.zip` contains these 18 Java files. It is an earlier implementation, not the same nine-class console source tree.

| Class | Responsibility and notable methods |
|---|---|
| `Main` | Console-style menu entry point in this archive; `main()` invokes `Shopkeeper.loginOrRegister()` and console `Inventory`/`CustomerKhata`. It is not the Swing window launcher. |
| `LoginPage` | Swing login/register window. `signIn()`, `register()`, `openApp()`, plus UI-building methods `brandPanel()`, `loginPanel()`, `registerPanel()`, `formPanel()`. Its `main()` opens the login window. |
| `HisabKitabApp` | Main Swing frame and sidebar/page navigation. `sidebar()`, `addNav()`, `mainArea()`, `showPage()`, `refreshAll()`, `logout()`, `main()`. The `main()` opens `LoginPage`. |
| `DataService` | UI-facing static service layer for product/customer operations, logs, metrics, dashboard snapshots, weekly values, and settings. It is the closest thing in the Swing version to a reusable business-logic layer. |
| `DashboardPage` | Shows product/stock, credit, alert-account, and active-customer metrics; contains a custom-painted seven-day sales/cash chart. `refresh()` and nested `WeeklyChart.refreshData()` refresh data. |
| `InventoryPage` | Swing product table, search, add/edit/delete actions. `refresh()`, `addProduct()`, `editProduct()`, `deleteProduct()`. |
| `KhataPage` | Swing customer list, search/filter, selected-customer details, multi-product purchase flow, payment, and bill display. Important methods include `refresh()`, `applyCustomerFilter()`, `showSelectedCustomer()`, `newCustomerTransaction()`, `addPurchase()`, `completeTransaction()`, `addPayment()`, `printBill()`, `ensureCustomer()`. |
| `LowStockPage` | Lists low-stock products and supports restocking. `refresh()`, `restock()`. Uses `DataService.LOW_STOCK_LIMIT`. |
| `HistoryPage` | Read-only activity table. `refresh()` loads `DataService.logEntries()`. |
| `SettingsPage` | Builds business-insight cards from product and Khata CSV contents. `refresh()` calculates most/least sold product, highest-credit customer, and a frequent-customer measure. |
| `Inventory` | Lower-level CSV product operations used by the Swing service layer, including `findProductByName()`, `deductStock()`, and console `main()`. It also contains file read/write and product validation logic. |
| `CustomerKhata` | Older console-oriented customer purchase flow; uses `Khata`, `Inventory`, `CsvStorage`, and `BillPrinter`. |
| `Khata` | In-memory customer account model. Methods include `addPurchase()`, `loadProduct()`, `addPayment()`, `loadPayment()`, `getBalance()`, `getCustomerName()`, customer ID getters/setters, totals getters, `hasData()`, `getProductsData()`, and `getItemsList()`. |
| `CsvStorage` | Older Swing-version Khata persistence. `clean()`, `loadKhata(String customerName)`, `saveKhata(Khata khata)`, and private `makeRow()`. |
| `Shopkeeper` | Account registration/login and current identity. `getShopName()`, `getOwnerName()`, `getUsername()`, `logout()`, `hasAccounts()`, `register(...)`, `login(...)`, and CSV helpers `loadAll()`/`saveAll()`. |
| `BillPrinter` | Formats/prints a `Khata` object with `printKhata(Khata k)`. |
| `Ui` | Shared Swing styling helpers for money labels, cards, headings, buttons, fields, tables, scroll panes, and messages. |
| `Theme` | Central color and font constants/helpers for the Swing interface. |

### Swing entry points

- `LoginPage.main()` directly opens the sign-in/registration window.
- `HisabKitabApp.main()` also opens `LoginPage` on the Swing event thread.
- `Main.main()` in the same archive is a separate console menu and should not be confused with the Swing launcher.

## D. Do not combine the versions blindly

The two source archives contain different class responsibilities and data conventions. The console version has nine classes and stores purchases as readable text such as `item x quantity (Rs. amount);`. The Swing `Khata`/`CsvStorage` version expects item records in a colon-separated form such as `item:quantity:amount;`. The Swing version also uses different history and settings filenames. Choose one baseline before frontend integration and migrate data deliberately if required.
