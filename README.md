# FinApp – Financial Awareness App (Android)

FinApp is a privacy-first Android application that passively tracks UPI-based
expenses via SMS and provides real-time financial awareness without manual input
or enforced budgets.

## Why FinApp?
Most finance apps overwhelm users with charts or restrict them with budgets.
FinApp focuses on reducing cognitive load by providing context only when it
matters — and silence when it doesn’t.

## Key Features
- Passive expense tracking via SMS (no manual entry)
- Rule-based expense categorization with user-driven learning
- Monthly financial intent (soft limits, not enforcement)
- Real-time, contextual feedback at the moment of spending
- Fully on-device processing (privacy-first)

## Architecture
- MVVM with Repository Pattern
- Hilt for Dependency Injection
- Room (SQLite) for persistence
- WorkManager for background SMS processing
- Jetpack Compose with reactive StateFlow UI

## High-Level Flow
SMS → BroadcastReceiver → WorkManager → Repository → Room
Room → Flow → ViewModel → Jetpack Compose UI

## Privacy
- No bank access
- No payment processing
- No network calls
- All data stays on-device

## Architecture Diagram
```
Incoming SMS
     ↓
SmsReceiver
     ↓
WorkManager (SmsParseWorker)
     ↓
TransactionRepository
     ↓
Room Database
     ↓
Flow / StateFlow
     ↓
HomeViewModel
     ↓
Jetpack Compose UI
```
