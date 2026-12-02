# VoltBill – Monthly Electricity Bill Estimator

**Course:** ICT602 – Mobile Technology and Development  
**Student:** Ismahani Binti Amirul (`2024298552`)  
**Language:** Java (Android Studio, XML Views, SQLite)

## Overview
VoltBill estimates monthly electricity bills in Malaysia using tiered kWh block tariff rates and a 0%–5% rebate slider. All calculations are stored locally in an offline SQLite database and can be reviewed, edited, or deleted at any time.

## Features
- **Bill Estimator:** Month selector (Jan–Dec), numeric kWh input (1–1000 kWh), and 0%–5% rebate slider with instant same-page results (`Total Charges` and `Final Cost`).
- **Block Tariff Calculation:**
  - 1 – 200 kWh: 21.8 sen/kWh
  - 201 – 300 kWh: 33.4 sen/kWh
  - 301 – 600 kWh: 51.6 sen/kWh
  - 601 – 1000 kWh: 54.6 sen/kWh
- **Local SQLite Database:** Saves all inputs and outputs offline.
- **Saved Bills ListView:** Displays Month and Final Cost, with tap-to-open detail view for editing and deleting records.
- **About Page:** Student profile, course info, copyright statement, clickable GitHub URL, and usage guide.
- **Deep Rose Light Theme:** Custom colors, toolbar, and vector icons locked to Light Mode.
