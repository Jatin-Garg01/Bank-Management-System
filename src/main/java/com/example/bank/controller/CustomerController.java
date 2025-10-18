package com.example.bank.controller;

import com.example.bank.model.Customer;
import com.example.bank.service.BankService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {
    private final BankService bankService;

    public CustomerController(BankService bankService){ this.bankService = bankService; }

    @PostMapping
    public ResponseEntity<?> add(@RequestBody Customer customer){
        try {
            return ResponseEntity.ok(bankService.addCustomer(customer.getName(), customer.getEmail()));
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest().body(java.util.Map.of("error", ex.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<List<Customer>> all(){ return ResponseEntity.ok(bankService.getAllCustomers()); }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable Long id){
        return ResponseEntity.of(bankService.getCustomerById(id));
    }
}
