# Hisab Kitab – AI Developer Handover Summary

## Read this first

There are two different Java project archives in the available files:

- **Primary baseline:** `HisabKitab_9_Files.zip` (newer; nine Java classes; console-based; four CSV files).
- **Earlier split console variant:** `HisabKitab_10_Files.zip` (ten Java classes; purchase and payment are separate classes).
- **Older UI alternative:** `01_Source_Code.zip` (18 Java classes; Swing UI; includes `DataService` and several page classes).

Do not combine their source files or CSV purchase formats without an explicit migration plan. The latest nine-class console source is the baseline for this handover.

## Primary baseline architecture

`Main` → `Shopkeeper` login/register → main menu → `Inventory`, `CustomerKhata`, `CustomerTransactions`, `History`.

`CsvStorage` owns in-memory arrays and file load/save operations. `ConsoleInput` handles terminal prompts. `BillPrinter` prints the customer summary.

## Primary baseline files

- `products.csv`: ID, name, price, stock (no header in the supplied file; currently empty).
- `khata.csv`: CustomerID, CustomerName, Products, Total, Paid, Balance.
- `shopkeeper.csv`: OwnerName, ShopName, Username, Salt, PasswordHash (but the source writes empty Salt and plain-text password in the last field).
- `history.csv`: DateTime, Action, Name, Details, Amount.

Product and customer arrays have a maximum of 500 rows each. Low stock means stock <= 5. Customer balance is calculated as Total - Paid. Purchase line amount is quantity × current product price. A purchase reduces stock and increases the customer's Khata total. A payment increases Paid and reduces Balance; it cannot exceed the current balance.

## Existing functionality

- Register/login, multiple accounts allowed in the archived source.
- Product add/view/search/update/delete and low-stock listing.
- Customer add/view/details.
- Multi-item Khata purchases with stock deduction.
- Customer payment collection.
- Activity history and printed Khata summary.

All accounts currently share the same `products.csv`, `khata.csv`, and `history.csv`. The latest console version has no graphical dashboard or settings page.

## Important issues to respect

1. `shopkeeper.csv` header is misleading: password is plain text, not a hash.
2. Purchase text in console Khata is not a structured product-ID transaction record.
3. Product IDs use current row count + 1 and may be reused after deletions.
4. Product stock is saved before the customer's Khata; a later save failure can create inconsistent records.
5. CSV escaping is basic; commas are blocked in most required prompts, but separators like semicolons/colons are not universally blocked.
6. No per-shop data isolation exists.
7. No REST API exists. React cannot call Java methods or read the CSV files directly.
8. The supplied archive contains no populated sales/customer dataset and no automated tests.

## React integration direction

Preserve the CSV files on the Java side. Add a small Java HTTP/JSON layer; React calls it with `fetch()`. The current console methods that prompt through `Scanner` and print to the terminal must be exposed as parameter-based operations before they can serve a web UI. The earlier Swing `DataService` is a useful reference for parameter-based operations, but its Khata item serialization differs from the console version.

Use React + Vite + JavaScript + normal CSS + lucide-react. Add Recharts only for a chart that has reliable date-based data. Avoid Redux and unnecessary libraries for the first version.

## Existing report consistency

The newer revised/final reports describe the current console application and align with the nine-class source. An older report describes an 18-file Swing/AWT application and names `HisabKitab.java`/`SettingPage.java`; the actual Swing source ZIP contains `HisabKitabApp.java`/`SettingsPage.java`. Treat that older report as historical and use the inspected source archives as the authority for class names. The final report says five manual test cases passed, but no test scripts/logs were supplied and they were not rerun here.

## Documents in this folder

- `PROJECT_OVERVIEW.md`: project purpose, baseline choice, stack, runtime flow.
- `JAVA_CLASSES.md`: classes and responsibilities in both archives.
- `CSV_DATABASE.md`: exact current CSV layouts, relationships, and Swing-era extra files.
- `FEATURES_AND_LOGIC.md`: operation flows, validation, calculations, and known limitations.
- `REACT_CONVERSION_PLAN.md`: React design and Java-to-React integration approach.
- `BUSINESS_INSIGHTS.md`: calculations supported by data and their limits.
- `PROJECT_STRUCTURE.md`: suggested folder organization.

## Do not assume

- Do not assume the Swing and console CSV formats are interchangeable.
- Do not assume account-specific inventory/customer data exists.
- Do not assume passwords are hashed.
- Do not assume cash sales, profit, supplier tracking, or expenses are implemented.
- Do not invent API routes or modify source files without a separate implementation request.

## Inspection limits and clarifications

The newer nine-class console ZIP, the earlier ten-class console variant, the older Swing source ZIP, the README, and three project reports were available and inspected. The newer ZIP's CSV files are empty/header-only; there is no real business dataset to validate insight values. The Swing source archive does not include its runtime CSV/property files. No build configuration or automated test suite was included in the inspected archives, and no application compile/run test was performed during this documentation task.

Before implementation, confirm which version will be the actual backend baseline and whether the later one-account-only registration change was applied to the working source. The inspected nine-class ZIP still allows multiple accounts.
