# Web Implementation Notes

This folder documents the original console project. The web implementation is an additional application, not a replacement of the original Java console source.

## Current web pages

- Login / registration
- Dashboard
- Inventory
- Customer Khata (customer list, detail modal, purchases, payments)
- Activity History

## Architecture

- `frontend/`: React + Vite; calls HTTP endpoints using `fetch()`.
- `backend/`: Spring Boot REST API; validates inputs and performs business operations.
- `backend/data/`: CSV files used by the web version.
- `original-java/`: exact supplied console Java classes and original CSVs, kept separate and unmodified.

The console classes use `Scanner`, `System.out`, and static arrays. They are not directly called from the browser-facing API. The backend is a small parameter-based adaptation of the inspected rules. This avoids trying to call console prompts from an HTTP request.

## CSV compatibility

- Product rows remain four comma-separated fields without a header: ID, name, price, stock.
- Khata remains the six-column format with its header.
- Account rows use the original five-field shape: owner, shop, username, empty salt field, plain-text password. The header remains the original `Salt,PasswordHash` wording even though the last field is not hashed, for file compatibility.
- History remains five columns with the original header.

## Deliberate scope choices

- One account is allowed because the original product data files are shared by every account; allowing multiple accounts would show the same inventory and customer records to each account.
- Purchases remain Khata purchases, and stock is deducted at purchase time.
- Payment cannot exceed the outstanding balance.
- Low stock means stock quantity less than or equal to five.
- The original console source does not contain a Settings page, so this first web version does not invent one.
- The web backend is intended for a local student project/demo. It does not provide production-grade authentication or authorization. Do not deploy it publicly as-is.

## Known limitations to review before real use

- Passwords are plain text to preserve the original beginner-level account format.
- The frontend stores the logged-in profile in browser local storage. Backend endpoints are not protected by a server-side session/token.
- CSV writing is simple comma-separated text, not a full RFC CSV implementation. Names/details with commas are rejected or cleaned.
- A purchase updates product and customer files sequentially. There is no transaction/rollback if the second file write fails.
- The supplied CSV data had no populated shop records, so manual end-to-end testing with real legacy data remains necessary.
