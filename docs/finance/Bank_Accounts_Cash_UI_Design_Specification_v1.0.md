# Personal Vault 2.0 — Bank Accounts & Cash Management
## UI Design Specification v1.0
**Status:** User-approved screen designs; implementation baseline  
**Source functional baseline:** Bank Accounts & Cash Management FRS v1.2  
**Target branch:** `feature/bank-accounts-cash-v1`

---

## 1. Design scope and principles

- Support India (INR) and Oman (OMR) as separate financial contexts.
- The account-management overview has an India/Oman selector only. It does not offer All Countries or convert balances.
- Consolidated INR reporting remains on the Finance Manager dashboard, not inside this module.
- Reuse one Transaction History screen for both all accounts in the selected country and an individual account.
- Use the existing Personal Vault Material 3 theme and established navigation/header components.
- Do not change unrelated Personal Vault screens or existing Finance Manager dashboard behaviour.

## 2. Approved screen inventory

| ID | Screen | Approval |
|---|---|---|
| BAC-01 | Bank Accounts & Cash Overview | Approved |
| BAC-02 | Bank Account Details | Approved |
| BAC-03 | Add Bank Account | Approved |
| BAC-04 | Add Cash Account | Approved |
| BAC-05 | Cash Account Details | Approved |
| BAC-06 | Add Income / Expense | Approved |
| BAC-07 | Transaction History | Approved |
| BAC-08 | Transaction Details | Approved |

There is no separate Closed Accounts screen.

## 3. BAC-01 — Bank Accounts & Cash Overview

- Country selector: India / Oman.
- India view shows only Indian accounts and INR amounts.
- Oman view shows only Omani accounts and OMR amounts.
- No All Countries selector, currency conversion, or combined INR/OMR total.
- Display bank account cards and Cash in Hand account card(s), current balance and Active/Closed status.
- Add action offers Bank Account or Cash Account.
- Open an account card to its matching details screen.
- Closed accounts remain visible for historical access.

## 4. BAC-02 — Bank Account Details

Display:
- Bank name, masked account number, account type, country/currency and status.
- Current balance, opening balance, total credits and total debits.
- Bank name, optional account holder name, branch, account type, opening balance and opening balance date.
- Transaction preview/history and an action to open the shared Transaction History screen filtered to this account.

Account number:
- Show full value during entry.
- Mask automatically after save.
- Provide reveal/hide control on details.

Opening balance is read-only after creation.

## 5. BAC-03 — Add Bank Account

| Field | Rule |
|---|---|
| Country | Required; India or Oman |
| Currency | Derived from country; read-only (INR / OMR) |
| Bank Name | Required |
| Account Holder Name | Optional |
| Account Number | Required |
| Branch | Required |
| Account Type | Required; Savings, Current, Salary |
| Opening Balance | Required; non-negative |
| Opening Balance Date | Required |

- Account number is masked after saving.
- Currency and country cannot be changed after creation.
- Opening balance cannot be edited after creation.

## 6. BAC-04 — Add Cash Account

- Country: India or Oman.
- Currency: automatically derived and read-only.
- Cash account name: fixed system-defined value **Cash in Hand** only; no custom naming.
- Opening balance and opening balance date are required.
- Opening balance is creation-only.

## 7. BAC-05 — Cash Account Details

Display:
- Cash in Hand, country, currency and Active/Closed status.
- Current balance, opening balance, total credits and total debits.
- Opening balance date.
- Transaction preview and route to shared Transaction History filtered to this cash account.
- Do not show bank-only fields.

## 8. Account lifecycle and selection

- Only two statuses: Active and Closed.
- No separate Closed Accounts screen.
- Status is visible on account cards and changeable from Account Details.
- Closing is permitted only when current balance is exactly zero.
- Closed accounts remain visible and historical details/transactions remain accessible.
- Closed accounts are excluded from every new Income/Expense payment-account dropdown.
- New Income/Expense transactions can select only Active accounts belonging to the selected transaction country.
- Exactly one account is selected per Income/Expense transaction.
- Account history is retained; accounts with transaction history cannot be deleted.

## 9. BAC-06 — Add Income / Expense

Fields:
- Transaction type: Income / Expense.
- Country: India / Oman.
- Amount (native currency).
- Category.
- Transaction date.
- Mandatory payment mode.
- Payment account (exactly one).
- Separate read-only Account Balance field immediately below Payment Account.
- Optional notes (200-character UI limit shown in approved mockup).

Payment account eligibility:
- Active accounts only.
- Selected country only.
- Bank and cash accounts are both eligible.
- Closed accounts are excluded.
- Changing country clears the selected account and displayed balance until a new eligible account is selected.
- Changing account refreshes the separate Account Balance field immediately.
- Balance is displayed in the account's native currency.

Accounting:
- Income increases the selected account balance.
- Expense decreases the selected account balance.
- Prevent negative balances.
- Account update and linked Income/Expense posting must commit consistently.
- Opening balances are not income.

## 10. Expense validation

In Expense mode, additionally show:
- Balance After Transaction = Current Account Balance − Expense Amount.
- A sufficient-balance state when the result is zero or positive.
- An insufficient-balance warning when the result is negative.
- Disable/reject Save when the expense would make the balance negative.
- Recalculate immediately when amount or selected account changes.

## 11. BAC-07 — Transaction History

One reusable screen:
- From Overview: All Accounts in the selected country.
- From an account's Details screen: same screen filtered to that account.
- All transactions shown by default; no separate Income and Expense tabs.
- Search and date-range filtering.
- Transaction type filter (All / Income / Expense) inside the filter panel.
- Group transactions by date.
- Show category, type, payment mode, date and amount.
- Income uses positive/green treatment; Expense uses negative/red treatment.
- All Accounts summary aggregates only within the selected country/native currency.
- India and Oman are never combined on this screen.
- Closed accounts remain included in historical account-specific and country history.

## 12. BAC-08 — Transaction Details

Display:
- Category, transaction type, payment mode and amount.
- Transaction date, payment account, category and country.
- Account balance before and after the transaction.
- Notes, if present.
- Created timestamp and last-updated timestamp.

Actions and rules:
- Edit a transaction: recalculate the affected account balance immediately and validate against negative-balance rules.
- Delete a transaction: reverse its balance impact automatically; follow the approved transaction-retention/audit policy.
- If the linked account is Closed, historical details remain viewable but Edit and Delete are disabled.
- Preserve audit history for changes.

## 13. Shared access and security

- Owner has full management access.
- Household member has read-only access to account and transaction information.
- Enforce authorization in repository/backend and Firestore rules, not only by hiding UI actions.
- Follow the existing vault encryption and household access architecture.
- Finance operations are online-only; do not queue writes for offline sync.

## 14. Explicitly excluded

- Bank feed/synchronization, statement import/reconciliation.
- Overdrafts or negative balances.
- Account statuses other than Active and Closed.
- Custom cash-account names.
- Editing opening balance after account creation.
- Attachments on Income/Expense transactions.
- Cross-country account selection.
- Combined INR/OMR balances in this module.
- Separate Income and Expense history tabs.
- A separate Closed Accounts screen.

## 15. Detailed-design points to resolve before live data rollout

1. Resolved: exactly one Cash in Hand account per country. The UI prevents adding a second cash account for the same country.
2. Confirm the final allowed payment-mode values against the already-approved Income & Expense FRS. The v1.2 bank/cash FRS states payment mode is mandatory but leaves transfer-specific modes for detailed design.
3. Confirm whether account holder name, account number and bank details are encrypted at rest using the existing finance-data encryption pattern; implementation must not invent a parallel crypto scheme.
4. Confirm the exact transaction category list/source of truth from the approved Income & Expense FRS.

These are not changes to the approved screen layouts; they are implementation/data-contract safeguards.


## 16. Implementation status — initial UI integration

The first implementation pass adds:
- The approved UI specification to the repository.
- A Bank Accounts & Cash Compose screen with country selection, account cards, add-bank/add-cash forms, account details, account status action, Income/Expense entry, separate live-in-form account-balance display, expense balance-after calculation, and history/detail navigation.
- Finance Manager navigation from the Bank Accounts & Cash module tile to the new screen.

**This pass is a UI/navigation prototype only.** Account and transaction state currently exists in Compose memory and is lost when the screen/process is recreated. It is not yet connected to Firestore, the vault encryption layer, the owner/household authorization repository, or atomic linked Income/Expense posting. Do not use it for real financial records.

Not yet implemented in this pass:
- Persistent Firestore data model, repository, transactions/batch posting and security rules.
- Integration with the authoritative Income & Expense category store and linked ledger records.
- Transaction edit/delete/restore UI and audit history.
- Account deletion safeguards, search/sort, date filters, and full summary calculations.
- Household read-only authorization enforcement at repository and Firestore-rule level.
- Automated tests and verified Android build.

The next implementation phase must complete and test the secure persistence layer before this prototype is used with real data.
\n\n## 17. Confirmed cash-account cardinality\n\nExactly one Cash in Hand account is permitted in India and exactly one in Oman. The same fixed label is used in both countries; the country identifier distinguishes the records. The add flow must prevent a duplicate for the selected country.\n