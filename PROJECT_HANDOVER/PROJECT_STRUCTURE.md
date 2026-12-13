# Recommended Project Folder Structure

The structure below keeps the existing Java source intact and places the React work beside it. It is a recommendation, not a change to the current project.

```text
Hisab-Kitab/
│
├── existing-java-project/              # Keep the original project unchanged initially
│   ├── Source_Code/
│   │   ├── Main.java
│   │   ├── Shopkeeper.java
│   │   ├── CsvStorage.java
│   │   ├── Inventory.java
│   │   ├── CustomerKhata.java
│   │   ├── CustomerTransactions.java
│   │   ├── ConsoleInput.java
│   │   ├── History.java
│   │   └── BillPrinter.java
│   ├── products.csv
│   ├── khata.csv
│   ├── shopkeeper.csv
│   ├── history.csv
│   ├── Run_HisabKitab.bat
│   └── README.md
│
├── backend/                             # Add only when starting web integration
│   ├── src/main/java/...                # Java HTTP/API layer and adapted services
│   ├── src/main/resources/              # Configuration only; CSV data should be stored deliberately
│   └── pom.xml                          # If Spring Boot/Maven is selected
│
├── frontend/                            # React + Vite
│   ├── public/
│   ├── src/
│   │   ├── assets/
│   │   ├── components/
│   │   ├── pages/
│   │   ├── services/                    # fetch() functions for Java API calls
│   │   ├── styles/
│   │   ├── App.jsx
│   │   └── main.jsx
│   ├── index.html
│   ├── package.json
│   └── vite.config.js
│
└── PROJECT_HANDOVER/
    ├── PROJECT_OVERVIEW.md
    ├── JAVA_CLASSES.md
    ├── CSV_DATABASE.md
    ├── FEATURES_AND_LOGIC.md
    ├── REACT_CONVERSION_PLAN.md
    ├── BUSINESS_INSIGHTS.md
    ├── PROJECT_STRUCTURE.md
    └── HANDOVER_SUMMARY.md
```

## Folder responsibilities

- `existing-java-project/`: preserved copy of the currently working console project and its CSV files. Do not overwrite it while experimenting with the web version.
- `backend/`: future Java web application. It should own the CSV files and expose business operations over HTTP. It is not present in the supplied source archives.
- `frontend/`: future React interface. It should contain page components, reusable UI components, CSS, and a small API service folder.
- `PROJECT_HANDOVER/`: documentation for developers and AI coding assistants.

## Suggested React page/component organization

```text
src/
├── components/
│   ├── Sidebar.jsx
│   ├── PageHeader.jsx
│   ├── SummaryCard.jsx
│   ├── DataTable.jsx
│   └── ConfirmDialog.jsx
├── pages/
│   ├── LoginPage.jsx
│   ├── DashboardPage.jsx
│   ├── InventoryPage.jsx
│   ├── KhataPage.jsx
│   └── HistoryPage.jsx
├── services/
│   └── api.js
├── styles/
│   ├── global.css
│   └── layout.css
├── App.jsx
└── main.jsx
```

Keep the first version small. Add separate files only when a component or page becomes large enough to justify it. Settings can be added later if the team confirms which settings from the older Swing version should be carried forward.
