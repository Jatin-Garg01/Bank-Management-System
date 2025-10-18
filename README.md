# Bank Management System - Evaluation Ready

## Overview
Console-based + REST API banking system for evaluation. Features:
- Customers (unique email)
- Accounts (unique account number)
- Transactions (deposit, withdraw, loan credit)
- Loans (apply, approve, reject)
- Account closure workflow (customer requests, manager approves/rejects)
- Console menu + REST endpoints (Postman collection included)

## Setup
1. Create database in MySQL:
   ```sql
   CREATE DATABASE bankdb;
   ```
2. Update `src/main/resources/application.properties` if MySQL credentials differ.
3. Build & run:
   ```bash
   mvn clean install
   mvn spring-boot:run
   ```

## Quick Postman examples (use http://localhost:8080)
- Create customer (JSON body):
  POST /api/customers
  ```json
  { "name":"Tarun", "email":"tarun@example.com" }
  ```
- Open account:
  POST /api/accounts/{customerId}?initialDeposit=2000
- Deposit:
  POST /api/accounts/{accountId}/deposit  body: {"amount":500}
- Withdraw:
  POST /api/accounts/{accountId}/withdraw body: {"amount":200}
- Apply loan:
  POST /api/loans/apply/{customerId}?amount=1000
- Approve loan:
  POST /api/loans/{loanId}/approve
- Request account closure (customer):
  POST /api/accounts/{accountId}/closure
- Approve closure (manager):
  POST /api/manager/closures/{requestId}/approve

## Demo plan for evaluation
1. Create customer -> open account -> deposit -> withdraw.
2. Apply for loan -> manager approves -> show transaction credited.
3. Request closure with non-zero balance -> show rejection message.
4. Withdraw remaining funds -> request closure -> manager approves -> account deleted.
5. Show Postman collection to run same flows via API.

