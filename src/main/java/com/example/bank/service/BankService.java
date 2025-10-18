package com.example.bank.service;

import com.example.bank.model.*;
import com.example.bank.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class BankService {
    private final CustomerRepository customerRepo;
    private final AccountRepository accountRepo;
    private final TransactionRepository transactionRepo;
    private final LoanRepository loanRepo;
    private final AccountClosureRequestRepository closureRepo;

    public BankService(CustomerRepository customerRepo, AccountRepository accountRepo,
                       TransactionRepository transactionRepo, LoanRepository loanRepo,
                       AccountClosureRequestRepository closureRepo) {
        this.customerRepo = customerRepo;
        this.accountRepo = accountRepo;
        this.transactionRepo = transactionRepo;
        this.loanRepo = loanRepo;
        this.closureRepo = closureRepo;
    }

    // Customer
    public Customer addCustomer(String name, String email){
        customerRepo.findByEmail(email).ifPresent(c -> { throw new RuntimeException("Customer with this email already exists"); });
        Customer c = new Customer(name,email);
        return customerRepo.save(c);
    }

    public List<Customer> getAllCustomers(){ return customerRepo.findAll(); }

    public Optional<Customer> getCustomerById(Long id){ return customerRepo.findById(id); }

    // Account
    public Account openAccount(Long customerId, double initialDeposit){
        if(initialDeposit < 0) throw new RuntimeException("Initial deposit must be non-negative");
        Customer c = customerRepo.findById(customerId).orElseThrow(() -> new RuntimeException("Customer not found"));
        Account acc = new Account(c, initialDeposit);
        Account saved = accountRepo.save(acc);
        transactionRepo.save(new Transaction(saved, initialDeposit, "DEPOSIT", LocalDateTime.now()));
        return saved;
    }

    public List<Account> getAllAccounts(){ return accountRepo.findAll(); }

    public List<Account> getAccountsByCustomer(Long customerId){ return accountRepo.findByCustomerId(customerId); }

    // Transactions
    @Transactional
    public Transaction deposit(Long accountId, double amount){
        if(amount <= 0) throw new RuntimeException("Deposit amount must be positive");
        Account acc = accountRepo.findById(accountId).orElseThrow(() -> new RuntimeException("Account not found"));
        acc.setBalance(acc.getBalance() + amount);
        accountRepo.save(acc);
        return transactionRepo.save(new Transaction(acc, amount, "DEPOSIT", LocalDateTime.now()));
    }

    @Transactional
    public Transaction withdraw(Long accountId, double amount){
        if(amount <= 0) throw new RuntimeException("Withdraw amount must be positive");
        Account acc = accountRepo.findById(accountId).orElseThrow(() -> new RuntimeException("Account not found"));
        if (acc.getBalance() < amount) throw new RuntimeException("Insufficient balance");
        acc.setBalance(acc.getBalance() - amount);
        accountRepo.save(acc);
        return transactionRepo.save(new Transaction(acc, amount, "WITHDRAW", LocalDateTime.now()));
    }

    public List<Transaction> getTransactionsByAccount(Long accountId){
        return transactionRepo.findByAccountId(accountId);
    }

    public List<Transaction> getAllTransactions(){ return transactionRepo.findAll(); }

    // Loans
    public Loan applyLoan(Long customerId, double amount){
        if(amount <= 0) throw new RuntimeException("Loan amount must be positive");
        Customer c = customerRepo.findById(customerId).orElseThrow(() -> new RuntimeException("Customer not found"));
        Loan l = new Loan(c, amount, LoanStatus.PENDING);
        return loanRepo.save(l);
    }

    @Transactional
    public Loan approveLoan(Long loanId){
        Loan l = loanRepo.findById(loanId).orElseThrow(() -> new RuntimeException("Loan not found"));
        if(l.getStatus() != LoanStatus.PENDING) throw new RuntimeException("Loan already processed");
        l.setStatus(LoanStatus.APPROVED);
        loanRepo.save(l);
        List<Account> accounts = accountRepo.findByCustomerId(l.getCustomer().getId());
        if(accounts.isEmpty()) throw new RuntimeException("Customer has no account to credit loan amount");
        Account acc = accounts.get(0);
        acc.setBalance(acc.getBalance() + l.getAmount());
        accountRepo.save(acc);
        transactionRepo.save(new Transaction(acc, l.getAmount(), "LOAN_APPROVAL", LocalDateTime.now()));
        return l;
    }

    public Loan rejectLoan(Long loanId){
        Loan l = loanRepo.findById(loanId).orElseThrow(() -> new RuntimeException("Loan not found"));
        if(l.getStatus() != LoanStatus.PENDING) throw new RuntimeException("Loan already processed");
        l.setStatus(LoanStatus.REJECTED);
        return loanRepo.save(l);
    }

    public List<Loan> getAllLoans(){ return loanRepo.findAll(); }

    // Account closure
    public AccountClosureRequest requestAccountClosure(Long accountId){
        Account acc = accountRepo.findById(accountId).orElseThrow(() -> new RuntimeException("Account not found"));
        if(acc.getBalance() > 0) throw new RuntimeException("Cannot request closure: account balance must be zero");
        AccountClosureRequest r = new AccountClosureRequest(acc);
        return closureRepo.save(r);
    }

    public List<AccountClosureRequest> getAllClosureRequests(){ return closureRepo.findAll(); }

    @Transactional
    public AccountClosureRequest approveClosure(Long requestId){
        AccountClosureRequest r = closureRepo.findById(requestId).orElseThrow(() -> new RuntimeException("Closure request not found"));
        if(!r.getStatus().equals("PENDING")) throw new RuntimeException("Request already processed");
        r.setStatus("APPROVED");
        Long aid = r.getAccount().getId();
        List<Transaction> txs = transactionRepo.findByAccountId(aid);
        transactionRepo.deleteAll(txs);
        accountRepo.deleteById(aid);
        return closureRepo.save(r);
    }

    @Transactional
    public AccountClosureRequest rejectClosure(Long requestId){
        AccountClosureRequest r = closureRepo.findById(requestId).orElseThrow(() -> new RuntimeException("Closure request not found"));
        if(!r.getStatus().equals("PENDING")) throw new RuntimeException("Request already processed");
        r.setStatus("REJECTED");
        return closureRepo.save(r);
    }
}
