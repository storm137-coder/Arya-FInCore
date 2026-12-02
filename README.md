# FinCore — Java OOP Banking & Loan Management System

A beginner-friendly Java OOP mini-project demonstrating **Encapsulation**, **Inheritance**, **Polymorphism**, and **Abstraction**, available in both **Console CLI** and **Web UI (HTML/CSS/JS + Java `HttpServer`)** modes with zero external dependencies.

## Features

- **Customer Management**: Add customers and view customer details (`CUST101`, name, phone)
- **Bank Account Management**: Create Savings (`4%` interest, `Rs. 500` min balance) & Current (`0%` interest, `Rs. 5000` overdraft) accounts, view details & balance
- **Banking Operations**: Deposit, withdraw, transfer funds (with optional remark), and view transaction history
- **Loan Management**: Apply for Personal Loan (`12.0%` p.a.) or Home Loan (`8.5%` p.a.), view loan details, and calculate monthly EMI

## Project Structure

```text
FinCore/
├── Main.java                       # Console CLI entry point
├── WebServer.java                  # Built-in JDK HttpServer REST backend
├── BankService.java                # Core business logic (ArrayList & HashMap)
├── BankAccount.java                # Abstract base account class
├── SavingsAccount.java             # Subclass with min balance & interest
├── CurrentAccount.java             # Subclass with overdraft facility
├── Customer.java                   # Customer model
├── Transaction.java                # Transaction audit record
├── Loan.java                       # Abstract loan base class + EMI calculator
├── PersonalLoan.java               # Subclass (12.0% p.a.)
├── HomeLoan.java                   # Subclass (8.5% p.a.)
├── InsufficientFundsException.java # Custom checked exception
└── web/
    ├── index.html                  # Semantic HTML frontend
    ├── styles.css                  # Responsive CSS styles
    └── app.js                      # Vanilla JS frontend (fetch API)
```

## How to Run

Compile all Java files:
```bash
javac *.java
```

### Option 1: Web Application (`http://localhost:8080`)
```bash
java WebServer
```
Then open `http://localhost:8080` in your browser.

### Option 2: Console Application
```bash
java Main
```
