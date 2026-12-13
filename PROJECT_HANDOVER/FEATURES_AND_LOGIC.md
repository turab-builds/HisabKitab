# Existing Features and Business Logic

This document describes the latest nine-class console version unless a section is explicitly marked as the earlier Swing version.

## 1. Registration and login

**Access:** The first menu shown by `Main` is the account menu, controlled by `Shopkeeper.loginOrRegister()`.

**Classes/methods:** `Shopkeeper.loginOrRegister()`, `register()`, `usernameExists()`, `login()`; `ConsoleInput.required()`.

**Flow:**
1. User chooses Register or Login.
2. Registration asks for full name, shop name, username, password, and confirmation.
3. The account is appended to `shopkeeper.csv` as five fields: owner, shop, username, empty salt, password.
4. Login reads the file and compares username and password.
5. Successful login sets static `Shopkeeper.owner` and `Shopkeeper.shop`; `getShopName()` supplies the menu heading.

**Validation:**
- Full name: letters plus spaces, period, apostrophe, and hyphen; at least one letter.
- Shop name: letters, digits, spaces, period, ampersand, hyphen, and apostrophe; at least one letter.
- Username: at least eight characters; English letters and digits only; cannot equal the full name or shop name; must be unique.
- Password: at least eight characters, with uppercase, lowercase, digit, and special character; cannot equal the username (case-insensitive check).
- Confirmation must exactly match.

**Storage:** `shopkeeper.csv` only. The source archive allows multiple accounts. All accounts use the same shop data files. Passwords are plain text in the supplied source.

## 2. Inventory management

**Access:** Main menu → Inventory → Add/View/Search/Update/Delete/Low stock.

**Classes/methods:** `Inventory.menu()`, `add()`, `view()`, `search()`, `update()`, `delete()`, `lowStock()`, `findProduct()`; `CsvStorage.loadProducts()` and `saveProducts()`; `History.log()`.

**Operations:**
- Add: asks for a unique product name, price, and opening stock; generates an ID using current product count + 1; saves the product and logs `PRODUCT_ADDED`.
- View: displays product name, unit price, and stock.
- Search: finds a product by case-insensitive name.
- Update: can change price, stock, or product name. Duplicate names are rejected. Each successful change is saved and logged.
- Delete: asks for confirmation, shifts later array rows left, reduces the count, saves, and logs `PRODUCT_DELETED`.
- Low stock: lists products whose stock is **5 or fewer**.

**Validation:** Product name is required and cannot contain commas because `ConsoleInput.required()` rejects commas. Duplicate names are rejected. Price must be greater than zero. Opening/new stock must be zero or greater. The `number()` helper requires a whole number at least the supplied minimum.

**Storage:** `products.csv`; actions are also appended to `history.csv`.

**Implementation notes:** Product IDs are assigned from `productCount + 1`; after deleting a row, a later addition can reuse an ID that is still present on another row. Current console lookup is by name, not ID. This is a data-quality issue if IDs are later used by a web UI.

## 3. Customer Khata management

**Access:** Main menu → Customer Khata → Add customer/View customers/Customer details.

**Classes/methods:** `CustomerKhata.menu()`, `findCustomer()`, `addCustomer()`, `viewCustomers()`, `chooseCustomer()`, `details()`; `CsvStorage.loadCustomers()` and `saveCustomers()`.

**Operations:**
- Add customer: reloads Khata data, checks the 500-customer limit, asks for a name, rejects duplicate names, creates a row with zero total/paid/balance, saves it, and logs `CUSTOMER_ADDED`. It then asks whether to record a purchase immediately.
- View customers: displays customer name, total purchases, and outstanding balance.
- Customer details: selects a customer, prints the current summary with `BillPrinter`, and shows history entries whose Name matches that customer.

**Validation:** Customer name is required and commas are blocked by `ConsoleInput.required()`. Duplicate names are compared without case sensitivity. The console version does not enforce a letters-only customer name rule.

**Storage:** `khata.csv`; customer creation is also logged in `history.csv`.

## 4. Customer purchases

**Access:** Customer Khata → Record purchase, or immediately after creating a customer.

**Classes/methods:** `CustomerTransactions.purchase()`, `recordPurchase(int customerIndex)`, `CustomerKhata.chooseCustomer()`, `Inventory.view()`, `Inventory.findProduct()`, `CsvStorage`, `History.log()`, `BillPrinter.print()`.

**Flow:**
1. Select a customer.
2. Load products and stop if inventory is empty.
3. Display inventory and ask for a product name.
4. Find the product by case-insensitive name.
5. Ask for quantity and check available stock.
6. Calculate `lineAmount = quantity × current unit price`.
7. Reduce product stock and save `products.csv`.
8. Append a readable item description to the customer's Products field.
9. Increase Total and recalculate Balance as `Total - Paid`.
10. Save `khata.csv`, log a `PURCHASE`, and ask whether to add another product.
11. Print the updated customer Khata summary and purchase total for this session.

**Validation:** Product must exist; quantity must be a whole number at least 1; quantity cannot exceed available stock. User can add multiple products to one customer account.

**Storage:** `products.csv`, `khata.csv`, `history.csv`.

**Important:** This is a credit/Khata purchase flow. The latest console version does not provide a separate cash-sale transaction mode. It logs purchase value and later payment receipts as separate events.

## 5. Payment collection

**Access:** Customer Khata → Receive payment.

**Classes/methods:** `CustomerTransactions.payment()`, `CustomerKhata.chooseCustomer()`, `CsvStorage.saveCustomers()`, `History.log()`, `BillPrinter.print()`.

**Flow:** Select a customer, read their balance, reject if no amount is due, ask for a payment, add it to Paid, subtract it from Balance, save, log `PAYMENT`, and print the updated summary.

**Validation:** Amount must be greater than zero and cannot exceed the outstanding balance.

**Storage:** `khata.csv` and `history.csv`.

## 6. Activity history

**Access:** Main menu → Activity History; customer-specific history is shown from Customer Details.

**Classes/methods:** `History.log()`, `show()`, `showCustomer()`, `showFor()`.

**Behavior:** `log()` appends local date-time, action, name, details, and amount to `history.csv`. `show()` displays all recognized five-column rows. `showCustomer()` filters by exact customer name, case-insensitively.

**Actions recorded by the source:** Product added, price updated, stock updated, product renamed, product deleted, customer added, purchase, and payment.

**Limitations:** The history display prints raw CSV row text. It does not offer date filters, sorting, pagination, or editing. Entries are appended, so the latest events appear at the bottom in this console view.

## 7. Input validation helpers

`ConsoleInput` centralizes console prompts:

- `read()` prints a prompt and trims input.
- `required()` repeats until a non-empty value without commas is entered.
- `number()` repeats until a whole integer at least the requested minimum is entered.
- `money()` repeats until a numeric value greater than zero is entered.
- `yesNo()` accepts only `y` or `n`, case-insensitively.

These are simple classroom validations. `Double.parseDouble()` can accept special values such as positive infinity; the `money()` check only tests `n > 0`. A future API should validate finite monetary values explicitly.

## 8. Bill/Khata output

`BillPrinter.print(String[] c)` prints customer name, accumulated product description, Total, Paid, and Balance. It is a summary of the customer's account, not a separate invoice object with invoice number, date, tax, or payment method.

## 9. Earlier Swing version: additional UI pages and behavior

The older Swing source has a graphical login window and main window with Dashboard, Inventory, Customer Khata, Low Stock Alerts, Log History, and Settings pages.

- `LoginPage` provides sign-in and registration forms. It calls `Shopkeeper.login()` and `Shopkeeper.register()`.
- `HisabKitabApp` uses a sidebar and `CardLayout`; `refreshAll()` refreshes every page. Logout clears static shopkeeper identity and returns to login.
- `DashboardPage` displays units in stock, unresolved credit, alert accounts, active customers, and a seven-day chart of PURCHASE amounts versus PAYMENT amounts. Note: the card title says “Total Products” but the value is `unitsInStock`, not the number of product types.
- `LowStockPage` lists products at or below the threshold of 5 and supports restocking.
- `HistoryPage` displays activity log rows newest-first.
- `SettingsPage` calculates most sold, least sold, highest credit, and a frequent-customer measure by reading CSV data.
- `DataService` contains most of the UI-facing business operations and dashboard calculations.

The Swing `DataService` uses `activity_log.csv`, `dashboard_history.csv`, and `hisabkitab.properties`. It has a configurable alert threshold with a default of Rs. 5,000. Its `metrics()` counts product types, units in stock, unresolved credit, alert accounts, active customers, total customers, and low-stock products.

**Swing compatibility warning:** The Swing `CsvStorage.loadKhata()` and `DataService.items()` expect item strings formatted like `product:quantity:amount;`. The latest console version writes text like `product x quantity (Rs. amount);`. The Swing Settings parser also expects colon-separated item records. Therefore, the two versions' Khata item data is not directly interchangeable.

## 10. Known incomplete or risky behavior

- No separate cash-sale workflow in the latest console version.
- No edit/delete customer operation in the latest console menu.
- No product ID-based transaction reference in customer purchases.
- No separate per-shop inventory/customer/history files; all accounts share data.
- No password hashing in the latest console source.
- No general CSV escaping for all special characters.
- No atomic transaction across product stock and customer Khata saves.
- No REST API or web backend is included.
- No automated test suite was included in the inspected ZIP.

## 11. Reported testing

The final submission report lists five manual test cases and states that all passed: input/menu validation, product add/view and invalid product data, customer registration, purchase/bill/stock update, and payment/balance/persistence. This is a statement from the report, not an independently verified test result. No automated test suite or execution logs were included in the inspected archives.
