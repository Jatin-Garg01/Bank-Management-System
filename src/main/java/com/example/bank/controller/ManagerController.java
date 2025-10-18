package com.example.bank.controller;

import com.example.bank.model.AccountClosureRequest;
import com.example.bank.service.BankService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/manager")
public class ManagerController {
    private final BankService bankService;

    public ManagerController(BankService bankService){ this.bankService = bankService; }

    @GetMapping("/closures")
    public ResponseEntity<List<AccountClosureRequest>> closures(){ return ResponseEntity.ok(bankService.getAllClosureRequests()); }

    @PostMapping("/closures/{id}/approve")
    public ResponseEntity<?> approve(@PathVariable Long id){
        try { return ResponseEntity.ok(bankService.approveClosure(id)); }
        catch(RuntimeException ex) { return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage())); }
    }

    @PostMapping("/closures/{id}/reject")
    public ResponseEntity<?> reject(@PathVariable Long id){
        try { return ResponseEntity.ok(bankService.rejectClosure(id)); }
        catch(RuntimeException ex) { return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage())); }
    }
}
