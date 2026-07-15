# Java OOP Banking Application

A console-based banking system built to demonstrate the four pillars of
object-oriented programming in Java: **encapsulation**, **inheritance**,
**polymorphism**, and **abstraction**.

## Features

- Create customers and open Savings, Current, or Fixed Deposit accounts
- Deposit, withdraw, and transfer funds between accounts
- View per-account transaction statements
- Apply monthly interest across every interest-bearing account
- Each account type enforces its own withdrawal rules:
  - **Savings**: cannot drop below a $100 minimum balance
  - **Current**: can go negative up to an agreed overdraft limit
  - **Fixed Deposit**: locked until the term matures

## How the OOP pillars map to the code

| Pillar | Where it lives |
|---|---|
| **Encapsulation** | `Account` keeps `balance`, `accountNumber`, and transaction `history` private, exposing them only through controlled methods (`deposit`, `withdraw`, `getBalance`, `getHistory`). |
| **Abstraction** | `Account` is an abstract class with an abstract `withdraw()` method — callers work with the concept of "an account" without knowing its concrete rules. `InterestBearing` is an interface abstracting "can earn interest." |
| **Inheritance** | `SavingsAccount`, `CurrentAccount`, and `FixedDepositAccount` all extend `Account`, reusing deposit logic, balance tracking, and transaction history. |
| **Polymorphism** | `Bank.applyMonthlyInterestToAll()` calls `applyInterest()` on any `InterestBearing` account without knowing its concrete type. `withdraw()` behaves differently depending on which subclass is invoked, even when called through a plain `Account` reference. |

## Project structure

```
src/com/skillaudit/banking/
  Account.java                  abstract base class
  InterestBearing.java          interface for interest accrual
  SavingsAccount.java           minimum-balance rule
  CurrentAccount.java           overdraft rule
  FixedDepositAccount.java      maturity-lock rule
  Transaction.java              immutable transaction record
  Customer.java                 owns one or more accounts
  Bank.java                     facade over customers/accounts
  InsufficientFundsException.java  custom checked exception
  BankingApp.java                main() + console menu
```

## Building and running

Requires JDK 11+.

```bash
# from the project root
mkdir out
javac -d out $(find src -name "*.java")
java -cp out com.skillaudit.banking.BankingApp
```

On Windows PowerShell:

```powershell
New-Item -ItemType Directory -Force out
Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName } | Out-File sources.txt -Encoding utf8
javac -d out "@sources.txt"
java -cp out com.skillaudit.banking.BankingApp
```

The app seeds two demo accounts (Alice's Savings, Bob's Current) on startup
so you can explore the menu immediately.

## Sample session

```
--- Menu ---
1. Create customer
2. Open account
3. Deposit
4. Withdraw
5. Transfer between accounts
6. View account statement
7. Apply monthly interest to all accounts
8. List customers and accounts
0. Exit
```
