# Kharismart Implementation Guide - AI Agent Playbook

This document is a step-by-step guide (playbook) to be fed to the AI Agent. Execute the stages below sequentially. **Do not jump to the next stage before the previous stage is completed, passes testing, and is successfully built.**

---

## 🏗️ Project Folder Structure (MVVM + Clean Architecture)
Ask the AI to build this folder structure at the beginning of the project:

```text
com.tokokharisma.kharismart/
│
├── data/                   # Data Layer
│   ├── local/              # Room Database, DAO, Entities
│   └── repository/         # Repository Implementation
│
├── domain/                 # Domain Layer (Optional but recommended)
│   ├── model/              # Pure data classes (UI Models)
│   └── repository/         # Repository Interface
│
├── ui/                     # Presentation Layer (Jetpack Compose)
│   ├── theme/              # Color, Typography, Shape (White & Sky Blue)
│   ├── components/         # Reusable UI (Button, Card, TextField, Pill)
│   ├── screens/            # Main Screens (Dashboard, POS, Inventory, etc.)
│   └── navigation/         # NavGraph & Routes
│
├── utils/                  # Utility Layer
│   ├── security/           # PBKDF2 Hashing
│   ├── camera/             # CameraX & Barcode Helper
│   ├── printer/            # Android PrintManager Helper
│   └── ext/                # Kotlin Extensions (Currency format, Date)
│
└── KharismartApp.kt        # Application class (Dependency Injection / manual init)
```

---

## 🚀 STAGE 1: Foundation Initialization & Security (Login & Lock Screen)

**Concept:**
Building the application foundation. Setup Jetpack Compose with the color theme from the design (White & Sky Blue). Create the Room database for the first time for the `users` table. Implement the security *hashing* algorithm for staff PINs and the *Lock Screen*.

**Prompt for AI Agent:**
> "Stage 1: Project Setup & Security. 
> 1. Create the folder structure according to the guide. 
> 2. Setup Jetpack Compose `Theme.kt` using White as the primary color and Sky Blue/Ocean Blue accents according to the design.
> 3. Create a Room Database with the `User` entity (fields: `user_id`, `username`, `name`, `pin_hash`, `role`, `status`). 
> 4. Create a security utility using `PBKDF2WithHmacSHA256` for PIN hashing. 
> 5. Create a `LockScreen.kt` screen with a large Numpad for 4-6 digit PIN input. Implement a 30-second lockout logic if incorrect 5 times, save its state in the ViewModel. Use DataStore or Room to store the first admin status."

**Stage 1 Testing:**
*   **Unit Testing:** Test the *hash* utility function (ensure the same *plaintext* produces a valid *hash* with its *salt*). Test the *lockout* logic in the ViewModel.
*   **Integration Testing:** Test DAO operations (Insert admin, search *user* by PIN *hash*).
*   **System Testing (UI):** Click the Numpad on the screen, verify responsive UI, ensure the 30-second *delay* appears on the screen after 5 failures.

**Build & Update APK:**
> "Run gradle build. Ensure there are no compilation errors. Create a script or run the command `./gradlew assembleDebug` to ensure the stage 1 APK can be installed and runs displaying the Lock Screen."

---

## 📦 STAGE 2: Inventory Management & Main Database

**Concept:**
Creating a CRUD (Create, Read, Update, Delete - Soft) system for Items and Categories. This is crucial as it relates to local photo storage and database relations.

**Prompt for AI Agent:**
> "Stage 2: Inventory & Media.
> 1. Add Room entities: `categories`, `products`, and `stock_movements`. Relate them strictly using ForeignKey.
> 2. Create the `InventoryScreen` and `AddEditProductScreen` screens.
> 3. Implement image storage logic: Use `BitmapFactory` to compress images from the Gallery to JPEG 80% (<1MB), save in `context.filesDir/product_photos/{UUID}.jpg`. Save the file name in the `products.photo` database field.
> 4. Use `Coil` to render images in the UI.
> 5. Apply the 'Pill' visual for stock status in the item list (Green = Safe, Yellow = Running Low, Red = Out of Stock)."

**Stage 2 Testing:**
*   **Unit Testing:** Stock checking logic (determining red/yellow/green Pill colors).
*   **Integration Testing:** Test Room Foreign Key relations (deleting a category fails if there are still products). Test read/write image *files* to internal storage.
*   **System Testing (UI):** Add an item from the UI, pick an image from the gallery, save it, and see if it appears in the list with the correct stock status color.

**Build & Update APK:**
> "Run `./gradlew assembleDebug`. Ensure the new APK supports gallery read permissions (if needed for older Androids) or uses the modern PhotoPicker. Test installation on an emulator/device."

---

## 🛒 STAGE 3: Point of Sale (POS), Barcode, & Atomic Checkout

**Concept:**
This is the core of the application. It involves CameraX for *scanning*, the shopping cart, *real-time* calculation, and most importantly: the *3-Way Checkout* with `db.withTransaction` (Atomic).

**Prompt for AI Agent:**
> "Stage 3: POS & Atomic Transaction.
> 1. Add Room entities: `transactions`, `transaction_items`, and `debts`.
> 2. Create the `PosScreen` screen. Left/top section for the product list, right/bottom section for the Cart.
> 3. Integrate CameraX and ML Kit Barcode Scanning. Also add a hidden `FocusRequester` to capture hardware scanner input (HID USB/Bluetooth).
> 4. Create a 3-Way *Checkout* dialog: Cash (calculate change), QRIS (verification checkbox), and Credit/Debt (mandatory to select/input customer name).
> 5. In `SaleRepository`, create a `checkout()` function that uses `db.withTransaction { ... }`. This function must: generate receipt_no, insert transaction, insert items, UPDATE item stock (throw Exception if stock becomes negative), and insert into stock_movements. Everything must be rolled back if one step fails."

**Stage 3 Testing:**
*   **Unit Testing:** Cart total calculation, change calculation, and manual price deduction in the cart.
*   **Integration Testing:** **(Crucial)** Test Room `withTransaction`. Simulate a failure during stock update, ensure the `transactions` table remains empty (successful *rollback*).
*   **System Testing (UI):** Scan a *barcode*, item enters the cart, process Cash *checkout*, ensure item stock in the database decreases in *real-time*.

**Build & Update APK:**
> "Rebuild the APK. Test by connecting an external keyboard (simulating a barcode scanner) to see if the input is captured by the application."

---

## 📊 STAGE 4: Dashboard, Finance, & Analytics

**Concept:**
Reading the generated data from transactions and beautifully displaying it on the Dashboard. Creating a manual cash book.

**Prompt for AI Agent:**
> "Stage 4: Dashboard & Cash Book.
> 1. Create the `finance` entity for manual income/expenses.
> 2. Create the `DashboardScreen` screen. Display the Target Progress Ring (circular Progress Indicator), and summary cards: Profit/Loss, Cash Revenue, Total Receivables.
> 3. Create an aggregation Room query (`SUM`) in the DAO to calculate Net Profit and Physical Cash Balance according to the formula in the PRD (BR-14).
> 4. Create `FinanceScreen` to record operational expenses (electricity, salary). Ensure this input affects the Physical Cash Balance on the Dashboard reactively (using StateFlow)."

**Stage 4 Testing:**
*   **Unit Testing:** Test the net profit mathematical formula in the ViewModel.
*   **Integration Testing:** Test Room `SUM` queries and combining multiple *Flows* using `combine` from *Kotlin Coroutines*.
*   **System Testing (UI):** Add a cash expense of 50,000, then look at the Dashboard, ensure the Physical Cash Balance decreases by 50,000 in *real-time* without having to *refresh* the page.

**Build & Update APK:**
> "Compile and run the build. Check the stability of Bottom/Side Navigation from POS to Dashboard and vice versa."

---

## 📝 STAGE 5: Receivables Management & History

**Concept:**
Managing customers who owe money (as a continuation of the "Credit/Debt" *checkout* method) and viewing transaction history.

**Prompt for AI Agent:**
> "Stage 5: Receivables & History.
> 1. Create the `DebtLedgerScreen` screen to view the list of customers in debt along with their Paid/Unpaid status.
> 2. Create a 'Pay Debt' feature. When paid, update the status in the `debts` entity and ensure the Physical Cash Balance on the dashboard increases.
> 3. Create the `HistoryScreen` screen to view receipt history based on today (cashier) or a calendar (admin).
> 4. Apply access rights filtering: hide the monthly period calendar if login role = cashier."

**Stage 5 Testing:**
*   **Unit Testing:** Payment validation logic (cannot pay more than the remaining debt).
*   **Integration Testing:** Ensure updating the debt table triggers the *Flow* for the Dashboard.
*   **System Testing (UI):** Click debt history, pay in full, check if it enters the physical cash calculation.

**Build & Update APK:**
> "Create Release/Debug APK. Ensure navigation to the debt details page runs smoothly."

---

## 🖨️ STAGE 6: Hardware Integration (Printer) & Backup

**Concept:**
Advanced features for real store operations, namely receipt printing via the Android system and *Disaster Recovery*.

**Prompt for AI Agent:**
> "Stage 6: Export, Printer, & Backup.
> 1. Create the `ReceiptPrinter` utility. Generate a monospaced HTML string containing receipt data (store name, date, items, total).
> 2. Use an off-screen `WebView` and `android.print.PrintManager` to prompt the native Android print dialog.
> 3. Create a utility to export transaction data to `.csv` and use Android Share Intent (send to WA).
> 4. Implement Local Backup feature. Create a function that executes `PRAGMA wal_checkpoint(TRUNCATE)`, zips the `kharismart.db` file along with the `product_photos/` folder, and allows the user to save it via the Storage Access Framework (SAF)."

**Stage 6 Testing:**
*   **Unit Testing:** Test HTML generator (ensure HTML string is not null and formatting is correct). Test CSV creator.
*   **Integration Testing:** Test creating a ZIP file in the *cache* directory before sending it to SAF.
*   **System Testing (UI):** Press "Print Receipt", ensure the *default print dialog popup* from Android appears (where the user can choose "Save as PDF" or their bluetooth printer).

**Build & Update APK:**
> "Run build. Perform thorough testing on a real device (tablet/phone) because Print and Storage Access Framework (SAF) features often behave differently between emulators and physical devices."

---

## 🏁 STAGE 7: Finalization & Comprehensive System Testing

**Concept:**
Full *Quality Assurance* (QA) stage and release preparation.

**Prompt for AI Agent:**
> "Stage 7: Optimization & Final Build.
> 1. Inspect all screens to ensure there are no *memory leaks* from StateFlow or Coil.
> 2. Apply R8/ProGuard rules for code obfuscation and APK size optimization.
> 3. Conduct end-to-end System Testing: Login -> Add Item (with photo) -> Perform Sales in 3 ways (Cash, QRIS, Debt) -> Check Profit/Loss Dashboard -> Print Receipt -> Logout.
> 4. Create configurations to export a certified Release APK (Signed APK)."

**Stage 7 Testing:**
*   **End-to-End (E2E) Testing:** Simulate a full day of store operations.
*   **Stress Testing:** Insert 1000 dummy items into the database to see if the Compose UI (*LazyColumn*) remains *smooth* < 1 second according to the PRD target.

**Final Build:**
> "Generate Signed APK. The application is ready to be handed over to the Client (Toko Kharisma)."