# Digital Wallet System

A Java console application that simulates a multi-user digital payments platform using Core Java. It handles file-based persistence natively without external libraries, ensures high precision handling for monetary values through `BigDecimal`, and incorporates strict edge-case catching exceptions.

## Architecture

- **Core Java**: Java 11+, adhering exclusively to OOP principles.
- **Persistence**: Plain flat text-based tracking directly using Java standard File I/O interfaces (`BufferedReader` / `BufferedWriter`) implemented with try-with-resources.
- **Service Segregation**: A standalone scalable `WalletService` module without direct Scanner references ensuring unit testing maintainability, delegating states from `FileManager`.

## Structure

```
dwallt/
│
├── data/
│   ├── .gitkeep
│   ├── users.txt         # Auto-generated runtime data (do not modify manually)
│   ├── accounts.txt
│   └── transactions.txt
│
└── src/
    └── com/
        └── wallet/
            ├── exceptions/
            │   ├── AccountNotFoundException.java
            │   ├── AuthenticationException.java
            │   ├── DuplicateUserException.java
            │   ├── InsufficientFundsException.java
            │   └── InvalidAmountException.java
            │
            ├── Account.java
            ├── FileManager.java
            ├── Main.java
            ├── Transaction.java
            ├── TransactionStatus.java
            ├── TransactionType.java
            ├── User.java
            └── WalletService.java
```

## Compilation

Navigate to the project root directory and run:
```sh
mkdir -p bin
javac -d bin -sourcepath src src/com/wallet/Main.java
```
Or for PowerShell:
```powershell
mkdir bin
javac -d bin -sourcepath src src\com\wallet\Main.java
```

## Running the Application

Execute the compiled application starting from the main class:
```sh
java -cp bin com.wallet.Main
```

## Sample Console Session

```text
=================================================
       Welcome to Digital Wallet System
=================================================

--- MENU ---
[1] Register
[2] Login
[3] Balance
[4] Deposit
[5] Withdraw
[6] Transfer
[7] History
[0] Exit
Select an option: 1
Enter full name: Alice Bob
Enter email address: alice@example.com
Enter password: test
Registration successful. Please login.

--- MENU ---
[1] Register
[2] Login
...
Select an option: 2
Enter email: alice@example.com
Enter password: test
Login successful! Welcome, Alice Bob

--- MENU ---
Logged in as: Alice Bob (alice@example.com)
...
Select an option: 4
Enter deposit amount: 50.00
Deposit of $50.00 successful.
Current Balance: $50.00
...
```
