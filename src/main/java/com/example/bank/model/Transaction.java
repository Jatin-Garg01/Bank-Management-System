package com.example.bank.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "transaction")
public class Transaction {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    private double amount;
    private String type;
    private LocalDateTime dateTime;

    public Transaction(){}
    public Transaction(Account account, double amount, String type, LocalDateTime dateTime){
        this.account = account; this.amount = amount; this.type = type; this.dateTime = dateTime;
    }

    public Long getId(){ return id; }
    public Account getAccount(){ return account; }
    public double getAmount(){ return amount; }
    public String getType(){ return type; }
    public LocalDateTime getDateTime(){ return dateTime; }

    @Override public String toString(){
        return "Transaction{id="+id+", accountId="+(account!=null?account.getId():"N/A")+", amount="+amount+", type="+type+", dateTime="+dateTime+"}";
    }
}
