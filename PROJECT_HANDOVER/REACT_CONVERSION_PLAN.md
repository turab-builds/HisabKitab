# React Frontend Conversion Plan

## 1. Goal

Replace the desktop/console presentation with a browser-based React interface while preserving the existing shop-management rules and CSV-backed data. The React application should not duplicate business calculations that belong in Java.

## 2. Suggested frontend design

Use the requested visual direction:

- Minimal, Notion-inspired layout.
- White content surfaces with a warm cream page background.
- Forest-green accent for primary actions and active navigation.
- A simple left sidebar and a clear page heading.
- Readable tables for inventory, customers, and history.
- Small summary cards for stock and credit totals.
- Responsive layout: sidebar collapses or becomes a mobile navigation menu on narrow screens.
- Lucide React icons only where they improve navigation or action clarity.
- Recharts only if a chart is genuinely useful and the backend supplies dated data.

Suggested pages based on confirmed functionality:

1. Login / Register.
2. Dashboard (summary cards can be computed from current data; label every metric precisely).
3. Inventory (list, add, search, edit, delete, low-stock filter).
4. Customer Khata (customer list, search, account details, purchases, payments).
5. Activity History.
6. Settings only if the team intentionally brings forward the older Swing settings behavior. The latest console baseline does not contain a settings module.

## 3. Technology choices

- React.js + Vite.
- JavaScript (no TypeScript required for this beginner project).
- Normal CSS or CSS modules; avoid adding a large UI framework.
- `lucide-react` for icons.
- `recharts` only for a simple chart if needed.
- React's built-in state and effects for local page state. No Redux or complex state library is necessary for the first version.

## 4. Backend integration: what is possible

A React app running in a browser cannot directly call Java static methods or directly read local Java CSV files. It needs a running Java process that exposes a communication interface over HTTP.

A realistic flow is:

```text
React UI (browser)
       |
       | HTTP requests / JSON responses
       v
Java backend (local server)
       |
       | calls existing business and storage logic
       v
CSV files on the backend machine
```

REST-style HTTP endpoints are therefore required if React and Java are separate applications. No REST API exists in either inspected archive today.

## 5. Which existing Java code is reusable?

### Latest console version

- `CsvStorage` contains the basic CSV persistence operations and array data structures. It can inform or partially support a backend, but its static arrays and console-oriented calling pattern need careful adaptation.
- `Shopkeeper` contains registration/login checks, but currently reads/writes plain-text credentials and has no web-session/token handling.
- `Inventory`, `CustomerKhata`, and `CustomerTransactions` contain useful business rules, but they prompt through `ConsoleInput` and print directly to the console. They cannot be called directly by React as-is.
- `History` contains reusable logging behavior but uses a fixed local filename and console display methods.
- `BillPrinter` is console output and would be replaced by a React bill/summary view or a backend response.
- `Main` is the console navigation loop and is not used as the web backend entry point.

### Earlier Swing version

- `DataService` is closer to a UI-independent service layer because it accepts parameters and returns values/errors rather than prompting for every operation.
- `Khata` is a reusable model class for customer totals, payments, and item data.
- `CsvStorage` can support Khata persistence, but the older Swing data format differs from the latest console format.
- Swing page classes (`LoginPage`, `HisabKitabApp`, `DashboardPage`, `InventoryPage`, `KhataPage`, `LowStockPage`, `HistoryPage`, `SettingsPage`) are desktop UI classes. React replaces these screens; it does not embed or reuse Swing components.

Do not combine `DataService` from the Swing archive with console `CsvStorage` or console `CustomerTransactions` until the data formats and business rules have been reconciled.

## 6. Required backend changes (planning only)

No source code has been changed in this handover. Before React can work, the Java side will need a small web/API layer and some separation between business logic and terminal input/output.

At a high level:

1. Choose one Java baseline (recommended: the latest nine-class console version if preserving the current classroom project is the priority).
2. Move or expose operations as parameter-based methods that return structured results instead of prompting with `Scanner` or printing to `System.out`.
3. Add a small Java HTTP server layer that accepts requests from React and returns JSON.
4. Keep CSV reads/writes inside Java; React should not open or edit CSV files directly.
5. Add clear error responses for invalid input, missing records, insufficient stock, and file errors.
6. Add CORS configuration for local Vite development, or serve the built React files from the Java server later.
7. Add a backup and data-migration step before changing the CSV format.

For a standard beginner-friendly Java web backend, a small Spring Boot application with its web starter is a practical option because it handles HTTP routing and JSON conversion. It adds a dependency and project setup, so it should be introduced only when the team is ready to build the API. A raw JDK HTTP server avoids a framework but requires more manual HTTP and JSON handling. Do not implement either approach until the chosen Java baseline and API responsibilities are agreed.

## 7. Preserve CSV storage

The Java backend should remain the only component that reads/writes CSV files. Initially, the existing CSV files can remain the storage format. Keep backups before any schema or encoding changes.

Before React is connected, resolve these known data issues:

- Plain-text password storage.
- Misleading `Salt,PasswordHash` header in `shopkeeper.csv`.
- Unstructured purchase descriptions in the Khata Products field.
- Product IDs generated from row count and possible reuse after deletion.
- No owner/shop ID in product, customer, or history rows (all accounts share the same files).
- Potential stock/Khata inconsistency if one save succeeds and the next fails.
- No robust CSV escaping for commas, quotes, and line breaks.

## 8. Suggested implementation order

1. Freeze and back up the selected Java source and CSV files.
2. Decide whether the target is the latest console code or the earlier Swing code; do not merge them casually.
3. Confirm the CSV schema and sample data format.
4. Separate input/output prompts from business operations.
5. Add the minimal Java HTTP/JSON layer.
6. Test each backend operation independently using sample data.
7. Build React layout and navigation.
8. Connect one feature at a time: login, inventory, customers, purchases, payments, history.
9. Add dashboard metrics only after the backend can calculate them consistently.
10. Test reloads, invalid inputs, stock limits, payment limits, and persistence across restarts.

## 9. Scope boundary

This document does not define API endpoint names, request/response JSON, database migration scripts, or a rewritten backend. Those require a separate design step after the team confirms which Java version is authoritative.
