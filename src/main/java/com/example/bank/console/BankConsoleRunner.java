package com.example.bank.console;

import com.example.bank.model.Account;
import com.example.bank.model.Transaction;
import com.example.bank.model.AccountClosureRequest;
import com.example.bank.service.BankService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Scanner;

@Component
public class BankConsoleRunner implements CommandLineRunner {

    private final BankService bankService;

    public BankConsoleRunner(BankService bankService) {
        this.bankService = bankService;
    }

    @Override
    public void run(String... args) throws Exception {
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("\n=== Bank Management System ===");
            System.out.println("1. Run Console Menu");
            System.out.println("2. Exit");
            System.out.print("Choose option: ");
            String input = sc.nextLine().trim();
            if (input.isEmpty()) continue;
            int opt;
            try { opt = Integer.parseInt(input); } catch (NumberFormatException e) { System.out.println("Please enter a number."); continue; }
            if (opt == 1) runMenu(sc);
            else break;
        }
    }

    private void runMenu(Scanner sc) {
        while (true) {
            System.out.println("\nMain Menu:");
            System.out.println("1. Customer Panel");
            System.out.println("2. Manager Panel");
            System.out.println("0. Back");
            System.out.print("Choose option: ");
            String s = sc.nextLine().trim();
            if (s.isEmpty()) continue;
            int p;
            try { p = Integer.parseInt(s); } catch (NumberFormatException e) { System.out.println("Enter a valid number."); continue; }
            if (p==0) return;
            if (p==1) customerPanel(sc); else if (p==2) managerPanel(sc);
        }
    }

    private void customerPanel(Scanner sc) {
        System.out.print("Enter Customer ID: ");
        String s = sc.nextLine().trim();
        if (s.isEmpty()) { System.out.println("Cancelled."); return; }
        long cid;
        try { cid = Long.parseLong(s); } catch (NumberFormatException e) { System.out.println("Invalid ID"); return; }

        while (true) {
            System.out.println("\n--- Customer Panel ---");
            System.out.println("1. View Accounts"); System.out.println("2. Deposit"); System.out.println("3. Withdraw"); System.out.println("4. View Transactions"); System.out.println("5. Apply Loan"); System.out.println("6. Request Account Closure"); System.out.println("0. Back");
            System.out.print("Choose: ");
            String in = sc.nextLine().trim();
            if (in.isEmpty()) continue;
            int c;
            try { c = Integer.parseInt(in); } catch (NumberFormatException e) { System.out.println("Enter a valid number."); continue; }
            try {
                if (c==0) break;
                switch(c) {
                    case 1 -> { var accs = bankService.getAccountsByCustomer(cid); printAccounts(accs); }
                    case 2 -> { System.out.print("Account ID: "); long aid=Long.parseLong(sc.nextLine()); System.out.print("Amount: "); double amt=Double.parseDouble(sc.nextLine()); bankService.deposit(aid, amt); System.out.println("Deposited."); }
                    case 3 -> { System.out.print("Account ID: "); long aid=Long.parseLong(sc.nextLine()); System.out.print("Amount: "); double amt=Double.parseDouble(sc.nextLine()); bankService.withdraw(aid, amt); System.out.println("Withdrawn."); }
                    case 4 -> { System.out.print("Account ID: "); long aid=Long.parseLong(sc.nextLine()); var txs = bankService.getTransactionsByAccount(aid); printTransactions(txs); }
                    case 5 -> { System.out.print("Loan amount: "); double amt=Double.parseDouble(sc.nextLine()); bankService.applyLoan(cid, amt); System.out.println("Loan applied."); }
                    case 6 -> { System.out.print("Account ID to close: "); long aid=Long.parseLong(sc.nextLine()); try { bankService.requestAccountClosure(aid); System.out.println("Closure requested."); } catch(Exception ex) { System.out.println("Error: "+ex.getMessage()); } }
                }
            } catch (Exception e){ System.out.println("Error: "+e.getMessage()); }
        }
    }

    private void managerPanel(Scanner sc) {
        while(true) {
            System.out.println("\n--- Manager Panel ---");
            System.out.println("1. Add Customer"); System.out.println("2. View Customers"); System.out.println("3. Open Account"); System.out.println("4. View All Accounts"); System.out.println("5. Approve/Reject Loans"); System.out.println("6. View All Transactions"); System.out.println("7. View/Approve Account Closures"); System.out.println("0. Back");
            System.out.print("Choose: ");
            String in = sc.nextLine().trim();
            if (in.isEmpty()) continue;
            int c;
            try { c = Integer.parseInt(in); } catch (NumberFormatException e) { System.out.println("Enter a valid number."); continue; }

            try {
                if (c==0) break;
                switch(c) {
                    case 1 -> { System.out.print("Name: "); String name=sc.nextLine(); System.out.print("Email: "); String email=sc.nextLine(); try { var cu = bankService.addCustomer(name,email); System.out.println("Added: "+cu); } catch(Exception ex) { System.out.println("Error: "+ex.getMessage()); } }
                    case 2 -> { bankService.getAllCustomers().forEach(System.out::println); }
                    case 3 -> { System.out.print("Customer ID: "); long cid=Long.parseLong(sc.nextLine()); System.out.print("Initial deposit: "); double amt=Double.parseDouble(sc.nextLine()); try { var a=bankService.openAccount(cid, amt); System.out.println("Opened: "+a); } catch(Exception ex) { System.out.println("Error: "+ex.getMessage()); } }
                    case 4 -> { var accounts = bankService.getAllAccounts(); if (accounts.isEmpty()) System.out.println("No accounts."); else printAccounts(accounts); }
                    case 5 -> { bankService.getAllLoans().forEach(System.out::println); System.out.print("Loan ID to approve (or 0 to skip): "); long lid=Long.parseLong(sc.nextLine()); if(lid>0){ try { bankService.approveLoan(lid); System.out.println("Approved."); } catch(Exception ex) { System.out.println("Error: "+ex.getMessage()); } } }
                    case 6 -> { bankService.getAllTransactions().forEach(System.out::println); }
                    case 7 -> { var reqs = bankService.getAllClosureRequests(); if (reqs.isEmpty()) System.out.println("No closure requests."); else { printClosure(reqs); System.out.print("Request ID to approve (or 0): "); long rid=Long.parseLong(sc.nextLine()); if(rid>0){ try { bankService.approveClosure(rid); System.out.println("Closure approved and account deleted."); } catch(Exception ex) { System.out.println("Error: "+ex.getMessage()); } } } }
                }
            } catch(Exception e){ System.out.println("Error: "+e.getMessage()); }
        }
    }

    private void printAccounts(java.util.List<Account> accounts) {
        System.out.println("\n-------------------------------");
        System.out.printf("%-5s %-15s %-25s %-15s %-10s%n", "ID", "AccountNo", "Customer", "Email", "Balance");
        System.out.println("-------------------------------");
        for (var acc : accounts) {
            System.out.printf("%-5d %-15s %-25s %-15s %-10.2f%n", acc.getId(), acc.getAccountNumber(), acc.getCustomer().getName(), acc.getCustomer().getEmail(), acc.getBalance());
        }
        System.out.println("-------------------------------");
    }

    private void printTransactions(java.util.List<Transaction> txs) {
        System.out.println("\n-------------------------------");
        System.out.printf("%-5s %-10s %-20s %-20s%n", "ID", "Amount", "Type", "DateTime");
        System.out.println("-------------------------------");
        for (var t : txs) {
            System.out.printf("%-5d %-10.2f %-20s %-20s%n", t.getId(), t.getAmount(), t.getType(), t.getDateTime());
        }
        System.out.println("-------------------------------");
    }

    private void printClosure(java.util.List<AccountClosureRequest> reqs) {
        System.out.println("\n-------------------------------");
        System.out.printf("%-5s %-10s %-10s %-20s%n", "ID", "AccountID", "Status", "RequestedAt");
        System.out.println("-------------------------------");
        for (var r : reqs) {
            System.out.printf("%-5d %-10d %-10s %-20s%n", r.getId(), r.getAccount().getId(), r.getStatus(), r.getRequestDate());
        }
        System.out.println("-------------------------------");
    }
}
