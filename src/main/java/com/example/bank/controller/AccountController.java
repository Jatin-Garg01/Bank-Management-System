package com.example.bank.controller;

import com.example.bank.model.Account;
import com.example.bank.model.Transaction;
import com.example.bank.service.BankService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {
    private final BankService bankService;

    public AccountController(BankService bankService){ this.bankService = bankService; }

    @PostMapping("/{customerId}")
    public ResponseEntity<?> open(@PathVariable Long customerId, @RequestParam double initialDeposit){
        try {
            return ResponseEntity.ok(bankService.openAccount(customerId, initialDeposit));
        } catch(RuntimeException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<List<Account>> all(){ return ResponseEntity.ok(bankService.getAllAccounts()); }

    @GetMapping("/byCustomer/{customerId}")
    public ResponseEntity<List<Account>> byCustomer(@PathVariable Long customerId){
        return ResponseEntity.ok(bankService.getAccountsByCustomer(customerId));
    }

    @PostMapping("/{accountId}/deposit")
    public ResponseEntity<?> deposit(@PathVariable Long accountId, @RequestBody Map<String,Double> body){
        try {
            double amount = body.getOrDefault("amount", 0.0);
            return ResponseEntity.ok(bankService.deposit(accountId, amount));
        } catch(RuntimeException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @PostMapping("/{accountId}/withdraw")
    public ResponseEntity<?> withdraw(@PathVariable Long accountId, @RequestBody Map<String,Double> body){
        try {
            double amount = body.getOrDefault("amount", 0.0);
            return ResponseEntity.ok(bankService.withdraw(accountId, amount));
        } catch(RuntimeException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @PostMapping("/{accountId}/closure")
    public ResponseEntity<?> requestClosure(@PathVariable Long accountId){
        try {
            return ResponseEntity.ok(bankService.requestAccountClosure(accountId));
        } catch(RuntimeException ex) {
            return ResponseEntity.badRequest().body(java.util.Map.of("error", ex.getMessage()));
        }
    }

    @GetMapping("/{accountId}/transactions")
    public ResponseEntity<List<Transaction>> txs(@PathVariable Long accountId){
        return ResponseEntity.ok(bankService.getTransactionsByAccount(accountId));
    }
}
