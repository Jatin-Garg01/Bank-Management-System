package com.example.bank.controller;

import com.example.bank.model.Loan;
import com.example.bank.service.BankService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/loans")
public class LoanController {
    private final BankService bankService;

    public LoanController(BankService bankService){ this.bankService = bankService; }

    @PostMapping("/apply/{customerId}")
    public ResponseEntity<?> apply(@PathVariable Long customerId, @RequestParam double amount){
        try {
            return ResponseEntity.ok(bankService.applyLoan(customerId, amount));
        } catch(RuntimeException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @PostMapping("/{loanId}/approve")
    public ResponseEntity<?> approve(@PathVariable Long loanId){
        try {
            return ResponseEntity.ok(bankService.approveLoan(loanId));
        } catch(RuntimeException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @PostMapping("/{loanId}/reject")
    public ResponseEntity<?> reject(@PathVariable Long loanId){
        try {
            return ResponseEntity.ok(bankService.rejectLoan(loanId));
        } catch(RuntimeException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<List<Loan>> all(){ return ResponseEntity.ok(bankService.getAllLoans()); }
}
