# Product Requirements Document (PRD)

**Product Name:** Kharismart
**Platform:** Mobile App / Tablet (Responsive Portrait & Landscape Orientation)
**Client/User:** Toko Kharisma
**Document Status:** Version 2.0 (Updated with Technical Blueprint & Business Logic Integration)

---

## 1. Introduction
### 1.1 Product Objective
Kharismart is a Point of Sale (POS) and store management application designed specifically for Toko Kharisma. This application integrates a cashier system, stock management, profit and loss recording, debt book management, and operational financial analytics into a single aesthetic and independent *offline-first* platform.

---

## 2. Design & User Interface (UI/UX)
* **Visual Style:** *Clean, Aesthetic, Minimalist*.
* **Primary Color:** White - to provide a spacious feel.
* **Secondary/Accent Color:** Ocean Blue / Sky Blue - for primary action buttons (*Checkout*).
* **Typography:** Modern Sans-serif font.
* **Visual Indicators:** Use of status labels (*Pills*) for stock: Safe (Green), Running Low (Yellow), Out of Stock (Red).

---

## 3. Features and Functional Requirements

### 3.1 Lock Screen & Security
Replaces the traditional Splash Screen with a staff authentication layer.
* **PIN System:** 4-6 digit numbers for *login*. The PIN is not stored in plain text (uses *PBKDF2 Hash*).
* **Lockout:** A 30-second delay (*lockout*) if the PIN is entered incorrectly 5 consecutive times.
* **Auto-Lock:** The application automatically locks if there is no activity (*idle*) according to the time specified in the settings (e.g., 5 minutes).
* **Account Recovery (Recovery Code):** A "Forgot Admin PIN?" button that uses a unique one-time code (e.g., KHARISMA-XXXX-XXXX) to reset the PIN if the admin forgets it.

### 3.2 Home Menu (Main Dashboard)
* **Main Data Visuals:** 
  * Target Progress Ring (A circular visual showing the achievement of daily/weekly/monthly targets in percentages).
  * Profit/Loss, Cash Revenue, and Total Receivables Cards.
* **Shortcut List:** Info on low stock (threshold can be adjusted, e.g., < 5) and Best-Selling Items.

### 3.3 Item Management Menu (Inventory)
* **Item Master:** Name, Category, Selling Price, Capital Price (COGS), Stock, Minimum Stock Limit, and Barcode.
* **Photo Storage:** Supports item photos that are compressed (<1MB) and stored in the device's local storage, rather than weighing down the *database*.
* **Stock Modification Logic (Highly Important):**
  * **Restock:** Increases stock quantity **and** is recorded as a store cash expense/purchase. Includes an option to automatically update the Capital Price.
  * **Stock Opname (Physical Adjustment):** If items are lost/damaged, this feature changes the stock count with a written reason, but it is **not** calculated as an operational revenue or expense.
  * *Soft Delete:* Items cannot be deleted from the system if they have ever been sold (to maintain report history); their status can only be deactivated.

### 3.4 Scan Menu (Cashier/POS System & Checkout)
* **Item Input:** Supports hardware *barcode* scanners (USB/Bluetooth HID) *seamlessly*, camera input (ML Kit), and manual search.
* **Flexible Price Adjustment:** Edit price per item or directly discount the *Grand Total* in the cart.
* **3-Way Payment Flow (*Atomic Transaction*):**
  1. **Cash:** Cashier inputs the cash amount. The system calculates the change.
  2. **QRIS:** Displays the store's static QRIS code. The cashier **must** check the verification *checkbox* (Funds received in m-banking) before processing the order.
  3. **Credit (Debt):** Must fill in/select the customer's name. Cash payment = Rp 0, 100% goes into receivables.
  * **Split Payment:** (As per original concept) If a customer pays partially, the remainder automatically becomes a debt record under that customer's name.
* **Receipt Numbering:** Automatically sequential with the format `TRX-YYYYMMDD-001`.

### 3.5 Financial Management & Report Analytics Menu
* **Manual Finance (Cash Book):** Recording of Operational Expenses (electricity, salary, cleaning) and Miscellaneous Income.
* **Strict Accounting Formulas (Systematic):**
  * *Revenue* = Total Cash purchases + QRIS + Credit.
  * *Gross Profit* = Revenue minus Total Capital Price of sold items.
  * *Net Profit* = Gross Profit + Miscellaneous Income - Operational Expenses.
  * **Physical Cash Balance:** This is the money that should be in the drawer. (Cash/QRIS Revenue + Debt Repayments - Expenses - Restock Purchases).
* **CSV Export:** All report period data can be exported into a `.csv` *spreadsheet* format and shared via WhatsApp/Email.

### 3.6 History & Return Menu
* **Sales History:** Transaction history. 
  * *Access Limits:* Cashiers can only view today's transaction history. Admins can view any period (Weekly/Monthly).
* **Reprint/Copy:** Ability to reopen past receipts and reprint them with a "COPY/REPRINT" stamp mark.

### 3.7 Receivables Management (Debt Book)
* **Debt Ledger:** A list of customers who owe money with "Paid" or "Unpaid" status.
* **Repayment System:** Debt payments (Cash/QRIS) automatically reduce the remaining receivables and add that amount to the "Physical Cash Balance" for the day.
* **Debt Origin:** Debts originating from Cashier (POS) transactions can be clicked to view the shopping receipt, and this type of debt cannot be arbitrarily deleted. Admins can also add manual debt records outside the cashier desk.

### 3.8 Settings & Staff Management (Admin Only)
* **Staff Management:** Admins can add Cashier accounts, reset other staff PINs, and deactivate staff accounts (with system protection: the last active admin cannot be deactivated).
* **Store Settings:** Input store name, receipt *footer* message (e.g., "Thank You"), and monthly revenue target settings.

---

## 4. Additional Support Systems

* **Receipt Printing System (Printing Adapter):** Utilizes the `Android PrintManager` system. Receipts are rendered into neat monospaced HTML pages, allowing them to be printed directly to a *Bluetooth Thermal Printer*, saved as a PDF, or shared as **Plain text via WhatsApp** (Share Intent).
* **Disaster Recovery (Local Backup & Restore):** Since this application is purely *Offline-First* without a *server*, Admins can use the **Manual Backup** feature. The system will bundle the SQLite *database* and the item photos folder into a single `.zip` file (e.g., `kharismart_2026-11-15.zip`) which can be manually saved to a Flash Drive (via OTG) or Google Drive.

---

## 5. Technical Standards & Application Development Principles
(Same as before, tailored to `Jetpack Compose` and `Room SQLite` architecture per system directives).
* User-Centered (Large cashier numpad).
* Clarity & Simplicity (Maximum of 3 clicks to checkout).
* **Reliability (Offline-First):** Transactions use `Room db.withTransaction` (Atomic). If the power goes out mid-*checkout*, transactions will not be partially saved (anti-corruption).
* Performance (Response speed < 1 second with local SQLite *indexing*).