package com.example.bank.model;

import jakarta.persistence.*;

@Entity
@Table(name = "loan")
public class Loan {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    private double amount;

    @Enumerated(EnumType.STRING)
    private LoanStatus status;

    public Loan(){}
    public Loan(Customer customer, double amount, LoanStatus status){ this.customer = customer; this.amount = amount; this.status = status; }

    public Long getId(){ return id; }
    public Customer getCustomer(){ return customer; }
    public double getAmount(){ return amount; }
    public LoanStatus getStatus(){ return status; }
    public void setStatus(LoanStatus status){ this.status = status; }

    @Override public String toString(){
        return "Loan{id="+id+", customer="+(customer!=null?customer.getName():"N/A")+", amount="+amount+", status="+status+"}";
    }
}
