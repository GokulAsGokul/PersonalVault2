# Credit Card Management UI Implementation v1.0

## Scope
This branch adds the first navigable Compose UI prototype for the approved Credit Card Management FRS v1.0. It is intentionally a UI prototype, not a production finance implementation.

## Screens
- CC-01 Credit Cards Overview
- CC-02 Add Credit Card
- CC-03 Credit Card Details (overview, transactions and statements tabs)
- CC-04 Edit Credit Card
- CC-05 Statements list
- CC-06 Add Statement
- CC-07 Statement Details
- CC-08 Record Payment
- CC-09 Card Transactions
- CC-10 Transaction Filters
- CC-11 Credit Card Reports hub (seven report entries)

## Navigation
Finance Manager > Credit Cards opens `CreditCardManagementScreen`. Back from the module returns to Finance Manager. The module owns its internal screen state.

## Visual baseline
- Dark background: #120E18
- Surface: #211A2B
- Secondary surface: #2A2235
- Muted-purple border/accent: #70409A
- Light-purple secondary action: #D8B5E9
- Rounded cards and outlined fields, matching the Finance Manager / Password / Documents visual language.

## Current prototype behaviour
- Add/edit card form validates required fields, card number length (13–19 digits), MM/YY expiry, positive credit limit and billing/due days (1–31).
- Duplicate issuer + last-four combination warns before adding.
- Card list opens card details.
- Card details navigate to Transactions and Statements.
- Manual statement creation, statement status calculation, minimum-due status and multiple in-memory payment entries are represented.
- Payment amount cannot exceed statement remaining amount.
- Filters and seven report entries are presented.
- State is held in Compose memory only and is lost when the process/screen is recreated.

## Explicit implementation gaps (not production-ready)
- No Firestore model, repository, security rules or persistence.
- No card-number/expiry encryption, key handling, owner re-authentication or secure reveal flow.
- No integration with Income & Expense purchase/refund flows.
- No atomic bank-account debit + card-liability settlement. The payment screen is a UI prototype and does not post to Bank Accounts & Cash.
- No real active bank-account selector; payment-source input is placeholder UI.
- No transaction/fee/interest entry pipeline or statement-to-transaction reconciliation.
- No real date pickers, currency conversion, reminder scheduling, exports, report calculations, search implementation or full filter application.
- No automated tests or successful Android build verification recorded.

## Security and release boundary
Do not enter real card data in this prototype. Never add CVV, PIN or OTP fields. Before production use, encrypt card number and expiry on-device using the app's established vault-key architecture, verify the owner before reveal, enforce owner/spouse permissions in backend rules, and implement atomic linked accounting updates.
