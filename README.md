# Wallet App: Income and Expense Tracker

A desktop app for tracking personal income and expenses, written in Java with a Swing GUI. It keeps two accounts (Bank Account and Cash), supports income, expenses and transfers between accounts, and saves everything between runs.

Built as a homework project for the Programming 3 course.

## Features

- **Two accounts:** Bank Account and Cash, each with its own balance plus a combined total.
- **Income and expenses** with amount, date, category, account and an optional description.
- **Transfers** between accounts. They move money without counting as income or spending, so the total stays the same.
- **Categories:** built-in income categories (Salary, Scholarship, Gift) and expense categories (Groceries, Rent, Transportation, Education), plus your own. Duplicate names are rejected.
- **History table** of all records. Any record can be removed and the balances are recalculated.
- **Input checks:** amounts must be positive, dates must be valid, and an expense cannot push an account below zero.
- **Saving:** data is stored with Java serialization in `wallet.dat` and loaded on the next start. On first run the app asks for starting balances.
- **Clear all data** from the File menu to start a fresh wallet.

## Tech

- Java, Swing (`JFrame`, `JTable`, dialogs, menus)
- Java collections (`ArrayList`) and object serialization
- JUnit 5 unit tests (13 tests)

## Project structure

```
src/
  wallet/   app code (Main, WalletApp GUI, WalletManager, WalletData,
            Transaction, Transfer, Category, FileManager, StatisticsManager, enums)
  tests/    JUnit 5 tests
docs/       class diagram
```

## Class diagram

![Class diagram](docs/class-diagram.png)

## How to run

**IntelliJ IDEA:** open the project folder, then run `wallet.Main`.

**Command line** (JDK 17 or newer):

```bash
javac -d out src/wallet/*.java
java -cp out wallet.Main
```

## Tests

The tests use JUnit 5 and live in `src/tests/`. In IntelliJ, right-click the `tests` folder and choose **Run 'Tests in tests'**. Tests write to their own temporary file, so your real `wallet.dat` is never touched.

What they cover: adding income and expenses, rejecting an expense larger than the balance, transfers keeping the total the same, rejecting a transfer to the same account, duplicate categories, saving and reloading, removing a transfer, income and expense totals, and the file manager.
