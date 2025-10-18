package com.example.bank.model;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "account", uniqueConstraints = @UniqueConstraint(columnNames = "account_number"))
public class Account {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "account_number", nullable = false, unique = true)
    private String accountNumber;

    @ManyToOne
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    private double balance;

    public Account(){}

    public Account(Customer customer, double balance){
        this.customer = customer;
        this.balance = balance;
        this.accountNumber = generateAccountNumber();
    }

    private String generateAccountNumber(){
        // simple unique account number (UUID truncated). In real systems use proper format.
        return UUID.randomUUID().toString().replaceAll("-","").substring(0,12);
    }

    public Long getId(){ return id; }
    public String getAccountNumber(){ return accountNumber; }
    public Customer getCustomer(){ return customer; }
    public void setCustomer(Customer customer){ this.customer = customer; }
    public double getBalance(){ return balance; }
    public void setBalance(double balance){ this.balance = balance; }

    @Override public String toString(){
        return "Account{id="+id+", accountNumber="+accountNumber+", customer=" + (customer!=null?customer.getName():"N/A") +", balance="+balance+"}";
    }
}
