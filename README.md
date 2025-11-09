# Console-Based Banking Application (Java)

A simple console-based banking system built in Core Java.  
This project demonstrates Object-Oriented Programming (OOP), Collections, File I/O, and custom exception handling.  
It allows users to create accounts, deposit money, withdraw money, check balances, and save/load account data.

---

## 🎯 Features

- Create new bank accounts
- Deposit money
- Withdraw money with validation
- Check account balance
- List all accounts
- File-based data persistence (`accounts.txt`)
- Custom exceptions for:
  - Invalid amount
  - Insufficient funds
  - Account not found

---

## 🧠 Concepts Used

- **OOP Principles**: Classes, Objects, Encapsulation
- **Collections**: `ArrayList<Account>`
- **Exception Handling**: `try-catch`, custom exceptions
- **File I/O**: `FileWriter`, `FileReader`, `PrintWriter`, `Scanner`
- **Console I/O**: `Scanner`, `System.out.println()`
- **CSV-style data storage**

---

## 📂 Project Structure

```
BankingApp.java
accounts.txt        (Created after first run)
```

`BankingApp.java` contains:
- `BankingApp` (main class)
- `Bank` class
- `Account` class
- Custom exceptions:
  - `InvalidAmountException`
  - `InsufficientFundsException`
  - `NoSuchAccountException`

---

## ✅ How to Run

1. Open any Java compiler or IDE  
   Example: https://www.programiz.com/java-programming/online-compiler/

2. Copy and paste the full code from `BankingApp.java`

3. Run the program

4. Use the menu options:

```
1) Create Account
2) Deposit
3) Withdraw
4) Check Balance
5) List All Accounts
0) Save & Exit
```

5. When you choose **Save & Exit**, all account data is saved to `accounts.txt`.

---

## 📄 Data File Format (accounts.txt)

Each line is stored as:

```
accountNumber,accountHolderName,balance
```

Example:

```
1001,Rohit,1300.0
1002,Asha,500.0
```

---

## 🖥 Sample Output

```
====================================
      Console Banking Application
====================================
1) Create Account
2) Deposit
3) Withdraw
4) Check Balance
5) List All Accounts
0) Save & Exit
====================================
Choose option: 1
Enter Account Number: 1001
Enter Account Holder Name: Rohit
Enter Opening Balance: 1000
Account created successfully.
```

---

## 👤 Author

**Rohit**  
Student Project – Core Java

