# Business Insights: What the Existing Data Can Support

## 1. Latest console version

The latest console version stores products, customer balances, and dated activity entries. This is enough for several useful summaries, but some calculations require careful interpretation.

| Insight | Can it be calculated? | Source and explanation |
|---|---|---|
| Total product types | Yes | Count valid rows in `products.csv`. |
| Total units currently in stock | Yes | Sum the Stock column in `products.csv`. |
| Low-stock products | Yes | Filter products with stock less than or equal to 5, matching `Inventory.lowStock()`. |
| Total customers | Yes | Count valid customer rows in `khata.csv`. |
| Total outstanding credit | Yes | Sum the Balance column in `khata.csv`. |
| Highest-credit customer | Yes | Find the customer row with the largest Balance. |
| Total amount recorded as purchases | Yes, with a defined meaning | Sum `PURCHASE` event Amount values in `history.csv`, or sum customer Total values. Do not call this verified cash revenue; these are Khata purchases. |
| Total payments received | Yes | Sum `PAYMENT` event Amount values in `history.csv`, or sum customer Paid values. |
| Most/least sold product | Possible if history rows are complete and parseable | `PURCHASE` Details contain product name and quantity, e.g. `Rice x 2`. Aggregate quantities from those records. Existing customer Products text is less structured and less reliable. |
| Most frequent customer | Possible with a chosen definition | Count `PURCHASE` history entries per customer. This measures recorded purchase events, not necessarily unique visits. |
| Sales trend by day/week | Possible if history is complete | Group `PURCHASE` events by the date portion of DateTime. The console logger includes timestamps. |
| Cash sales vs credit sales | No | The latest console purchase flow always updates Khata. There is no payment-mode field or independent cash-sale operation. Payments are recorded separately. |
| Profit or margin | No | No cost price, purchase cost, supplier cost, or expense data is stored. |
| Net profit | No | Requires cost and expense information not present in the CSV files. |
| Supplier performance / reorder recommendations | No | Supplier identity, lead times, and reorder quantities are not stored. |
| Customer lifetime value beyond recorded spend | Limited | Customer Total and Paid provide accumulated recorded amounts, but no customer acquisition date, visit count beyond history events, or margin data. |

## 2. What can be calculated from the supplied archive right now?

The CSV files inside `HisabKitab_9_Files.zip` contain no populated shop records:

- `products.csv` is empty.
- `khata.csv` contains only its header.
- `history.csv` contains only its header.
- `shopkeeper.csv` contains only its header.

Therefore, no real business insight values can be reported from the archive. The table above describes calculations the application could perform once valid shop data exists; it does not claim that the sample archive has sales or customers.

## 3. Earlier Swing version insights

The older Swing source contains additional calculations:

- `DataService.metrics()` calculates product type count, total units in stock, unresolved credit, alert-account count, active-customer count, total-customer count, and low-stock count.
- `DataService.weekly()` groups `PURCHASE` and `PAYMENT` events from `activity_log.csv` into the latest seven days.
- `DataService.recordSnapshot()` writes daily inventory/credit/alert/customer snapshots to `dashboard_history.csv`.
- `SettingsPage.refresh()` calculates most sold product, least sold product, highest credit customer, and a frequent-customer measure from `products.csv` and `khata.csv`.

The Swing Settings page's product-sales parser expects each item in Khata Products to look like `name:quantity:amount;`. This is different from the latest console version's free-text format (`name x quantity (Rs. amount);`). Do not rely on the Swing insight parser against console-generated Khata rows without a migration/parser update.

Also note:
- Swing's `DashboardPage` labels a card “Total Products” but displays `unitsInStock`; this is a label/value mismatch.
- Swing's frequent-customer measure counts product entries parsed from the Khata string, not verified store visits.
- The least-sold product calculation initializes all current products with zero sales, so an unsold product may be shown as least sold.
- The dashboard chart is purchases versus payments, not cash sales versus credit sales. `PURCHASE` represents Khata purchase value and `PAYMENT` represents cash received later.

## 4. Additional data needed for better analytics

To calculate more reliable insights in a future version, consider adding structured transaction rows rather than storing all purchase items as one text field. Useful future fields could include a transaction ID, timestamp, customer ID, product ID, quantity, unit price at sale time, line total, payment method, and transaction type. Cost price and expense records would be needed for profit calculations.

These are recommendations for future design, not fields present in the inspected project.
