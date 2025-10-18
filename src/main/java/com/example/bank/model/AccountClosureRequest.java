package com.example.bank.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "account_closure_request")
public class AccountClosureRequest {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    private String status; // PENDING, APPROVED, REJECTED
    private LocalDateTime requestDate;

    public AccountClosureRequest(){}
    public AccountClosureRequest(Account account){
        this.account = account; this.status = "PENDING"; this.requestDate = LocalDateTime.now();
    }

    public Long getId(){ return id; }
    public Account getAccount(){ return account; }
    public String getStatus(){ return status; }
    public void setStatus(String status){ this.status = status; }
    public LocalDateTime getRequestDate(){ return requestDate; }

    @Override public String toString(){
        return "ClosureRequest{id="+id+", accountId="+(account!=null?account.getId():"N/A")+", status="+status+", date="+requestDate+"}";
    }
}
