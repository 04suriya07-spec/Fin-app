# FinApp v2.0 Roadmap

The following plan outlines the upgrades to make FinApp more **user-efficient** and **useful** while maintaining its core philosophy of privacy and simplicity.

## 🚀 1. Search & History (Efficiency Upgrade)
Currently, the Home Screen only shows recent transactions. As data grows, users need to find past expenses.
- **Feature**: Search Bar on Home Screen.
- **Capability**: Search by Merchant Name (e.g., "Swiggy") or Category.
- **Implementation**:
    - Add `searchTransactions(query: String)` to DAO.
    - Create a dedicated `SearchScreen` or expandable search bar.

## 📊 2. Visual Category Breakdown (Insight Upgrade)
Text-based summaries are good, but visuals are faster to parse.
- **Feature**: A simple horizontal bar chart under the "Intent Summary".
- **Visual**:
    - [ Food (40%) | Transport (20%) | Other (40%) ]
- **Implementation**:
    - Use a custom Canvas drawing (keep it lightweight, no heavy chart libraries).
    - Color-coded categories for instant recognition.

## ✏️ 3. Transaction Editing (Control Upgrade)
SMS parsing isn't perfect. Sometimes amounts are wrong, or users want to split a bill.
- **Feature**: "Edit Amount" option in the Bottom Sheet.
- **Implementation**:
    - Add text field to `CategoryBottomSheet`.
    - Allow updating `amount` in `TransactionRepository`.

## 📂 4. Data Export (Trust Upgrade)
Users feel safer knowing they can leave.
- **Feature**: Export to CSV.
- **Implementation**:
    - Generate a `.csv` file from Room database.
    - Use Android `ShareSheet` to let user email or save it to Drive.

## 🔔 5. Bill Reminders (Proactive Help)
The app already detects "BILLS" category.
- **Feature**: Predict recurring bills.
- **Implementation**:
    - If "Netflix" appears on the 5th of every month for 3 months...
    - Show a gentle banner on the 4th: "Netflix bill likely due tomorrow."

## 🛠 Planned Technical Improvements
1.  **Paging 3 Integration**: For infinite scrolling through thousands of transactions in a History screen.
2.  **Testing**: Add Unit Tests for `SmsParseWorker` regex logic (critical for handling edge cases like "INR 1,200.00").
