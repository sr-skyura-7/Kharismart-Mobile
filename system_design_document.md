# System Design Document
**Project Name:** Kharismart POS & Store Management  
**Platform:** Android (Tablet/Mobile)  
**Main Technologies:** Kotlin, Jetpack Compose, Room (SQLite)  
**Document Version:** 1.0  

---

## 1. Introduction
This document outlines the technical architecture, database design, tech stack, and business logic flow for the Kharismart application. This application operates entirely on an *Offline-First* principle, emphasizing system reliability, data integrity (atomic transactions), and high responsiveness (load time < 1 second).

---

## 2. System Architecture
Kharismart uses the **MVVM (Model-View-ViewModel)** architectural pattern combined with the **Repository Pattern** for Separation of Concerns.

*   **UI Layer (Jetpack Compose):** Visual components that are completely *stateless*. Reads *StateFlow* from the ViewModel and sends user events back to the ViewModel.
*   **ViewModel Layer:** Stores presentation logic (UI State), manages light form validation, and executes Kotlin *Coroutines* for communication to the *Repository*.
*   **Repository Layer:** The center of *Business Logic*. Maintains business rules (e.g., stock cannot be negative, *restock* vs. *stock opname* logic) and aggregates calls from multiple DAOs within a single `db.withTransaction`.
*   **Data Layer (Room/SQLite):** Direct communication to the local database and local file storage.

---

## 3. Technology Stack & Dependencies
*   **Programming Language:** Kotlin (version 2.0+)
*   **UI Toolkit:** Jetpack Compose (Material 3)
*   **Database:** Room 2.6+ (SQLite abstraction with KSP Compiler)
*   **Asynchronous & Reactive:** Kotlin Coroutines & `kotlinx.coroutines.flow.StateFlow`
*   **Image Loading & Handling:** Coil (for UI rendering) & Android `BitmapFactory` (for internal compression).
*   **Barcode Scanning:** CameraX + Google ML Kit Barcode Scanning.
*   **Cryptography:** `java.security.MessageDigest` (PBKDF2WithHmacSHA256 for PIN Hashing).

---

## 4. Database Schema Design (Room SQLite)

**Design Principles:** 
1. All currency/money values (Cash, Profit, Price) use the `Long` data type (not *Float/Double*) to avoid decimal precision issues. 
2. Data relations use `ForeignKey` with strict `CASCADE` or `RESTRICT` rules.

### Main Entity Tables:

1.  `users`
    *   `user_id` (Long, PK, AutoInc)
    *   `username` (String, Unique)
    *   `name` (String)
    *   `pin_hash` (String) - *Format: "saltHex:hashHex"*
    *   `role` (String) - *Enum: "admin", "cashier"*
    *   `status` (Int) - *1 (Active), 0 (Inactive)*
    *   `recovery_hash` (String, Nullable)

2.  `categories` & `products`
    *   **products**: `product_id` (Long, PK), `barcode` (String, Unique, Nullable), `name` (String), `category_id` (Long, FK), `price` (Long), `cost_price` (Long), `stock` (Int), `min_stock` (Int), `photo` (String - *only stores file name, e.g., "prod_123.jpg"*), `status` (Int).

3.  `transactions` & `transaction_items`
    *   **transactions**: `transaction_id` (Long, PK), `user_id` (Long, Cashier FK), `receipt_no` (String, Unique), `date` (String, ISO-8601 WIB), `method` (String - *cash, qris, credit*), `total` (Long), `paid` (Long), `change_due` (Long), `total_cost` (Long), `gross_profit` (Long).
    *   **transaction_items**: `item_id`, `transaction_id` (FK), `product_id` (FK), `quantity` (Int), `price` (Long), `cost_price` (Long), `subtotal` (Long).

4.  `stock_movements` (Inventory Audit Trail)
    *   `movement_id` (Long, PK), `product_id` (FK), `transaction_id` (FK, Nullable), `type` (String - *initial, restock, sale, adjustment*), `quantity_change` (Int), `stock_after` (Int), `total_cost` (Long, Nullable).

5.  `debts` & `debt_payments` (Receivables Management)
    *   **debts**: `debt_id` (Long, PK), `transaction_id` (FK, Unique, Nullable - *null if manual debt*), `customer_name` (String), `total_amount` (Long), `paid_amount` (Long), `status` (String - *unpaid, paid*).

6.  `finance` (Manual Cash Records)
    *   `finance_id` (Long, PK), `type` (String - *income, expense*), `category` (String), `amount` (Long), `date` (String).

---

## 5. Critical Business Logic Flow (Business Logic Rules)

### 5.1 Atomic Cashier Transactions (The 3-Way Checkout)
Every *checkout* process in `SaleRepository` must be wrapped in a `database.withTransaction { ... }` block. If one step fails, all data is rolled back.
*Transaction Steps:*
1. Calculate COGS (`total_cost`) and gross profit on the *backend* (do not trust UI input).
2. Generate `receipt_no` sequentially.
3. `INSERT` into `transactions` & `transaction_items`.
4. Execute `UPDATE products SET stock = stock - qty WHERE product_id = X AND stock >= qty`. If the returned *rows affected* = 0, throw an `Exception` (Negative Stock) and cancel the transaction.
5. `INSERT` log into `stock_movements`.
6. If method = `credit`, `INSERT` into `debts`.

### 5.2 Image Storage Logic
To maintain SQLite performance:
1. Images selected via UI (Camera/Gallery) will be downscaled (max dimension 1200px) and compressed (JPEG 80%) using `BitmapFactory`.
2. File must be `< 1 MB`.
3. Stored in `context.filesDir/product_photos/{UUID}.jpg`.
4. The `products.photo` database field only stores the string `{UUID}.jpg`.

### 5.3 Accounting & Analytics Formulas (BR-14)
Queried via SQLite aggregations (`SUM`):
*   **Net Profit:** `SUM(gross_profit from transactions) + SUM(amount from finance_income) - SUM(amount from finance_expense)`
*   **Physical Cash Balance:** `SUM(sales method cash & qris) + SUM(debt payments method cash & qris) + SUM(finance_income) - SUM(finance_expense) - SUM(total_cost from stock_movements type restock)`

---

## 6. Security Architecture

1.  **Device Data Protection (Storage):** The application utilizes internal storage (`context.filesDir`) which is natively encrypted by the Android OS (Sandbox) so other applications cannot steal photos or the database.
2.  **Staff Authentication (Hashing):** 
    * PINs are never stored in *plaintext*.
    * Uses `SecureRandom` for a 16-byte *Salt*, hashed with `PBKDF2WithHmacSHA256` (10,000 iterations).
3.  **Lockout System:** Lockout logic (30 seconds after 5 consecutive failures) will be stored in `StateFlow` and reset upon successful login.

---

## 7. Disaster Recovery (Backup & Restore Mechanism)

Given its *Offline-First* nature, a local *Backup* strategy is crucial:
1.  **Backup Pipeline:**
    *   Execute `PRAGMA wal_checkpoint(TRUNCATE)` to ensure all SQLite Write-Ahead Logging queues are merged into the main database file.
    *   Create an in-memory `.zip` stream containing: `kharismart.db`, the `product_photos/` folder, and `manifest.json`.
    *   Written to the Directory selected by the user using the Android Storage Access Framework (SAF).
2.  **Restore Pipeline:**
    *   Extract the `.zip` to the *cache dir*.
    *   Verify the integrity of the `.db` file with `PRAGMA integrity_check` (prevents corrupt files from entering the system).
    *   Stop the Room Database instance, replace the original `.db` file with the extracted result.
    *   *Restart Application Process*.

---

## 8. External Hardware Integration

1.  **Barcode Scanner (USB/Bluetooth HID):**
    *   The application relies on *KeyEvent* handling. The scanner will be read as an external keyboard typing numbers very fast and ending with the `ENTER` key (KeyCode 66).
    *   The Compose UI will have a hidden `FocusRequester` that captures this input without requiring the user to tap the text box field first.
2.  **Receipt Printing:**
    *   The application renders a static HTML string (table structure, monospace CSS).
    *   The HTML is sent to an off-screen `WebView`, then utilizes `android.print.PrintManager` to trigger the Android system print dialog.
    *   This is compatible with modern bluetooth thermal printers that support the Android print system (without needing to write raw ESC/POS drivers), and automatically supports the "Save as PDF" function.