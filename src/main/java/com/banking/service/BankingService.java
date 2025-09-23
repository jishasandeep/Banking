package com.banking.service;

import com.banking.model.Account;
import com.banking.repository.AccountRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@AllArgsConstructor
@Service
@Slf4j
public class BankingService {
    private final AccountRepository accountRepository;


    public void saveAccount(Account account){
        accountRepository.save(account);
    }

    public List<Account> getAllAccounts(){
        return accountRepository.findAll();
    }
    public Account getAccountById(Long accountId){
        return accountRepository.findById(accountId).orElse(null);
    }

    public Account getAccountByNumber(String accountNumber){
        return accountRepository.findByAccountNumber(accountNumber).orElseThrow(()-> new RuntimeException("Account Not found"));
    }

    @Transactional
    public void deposit(Long accountId,BigDecimal amount){
            Account account = accountRepository.findById(accountId).orElseThrow();
            account.setAmount(account.getAmount().add(amount));
            accountRepository.save(account);

    }

    @Transactional
    public void withdrawal(Long accountId,BigDecimal amount){
            Account account = accountRepository.findById(accountId)
                    .orElseThrow(()-> new RuntimeException("Account not found!"));
            BigDecimal balance = account.getAmount().subtract(amount);
            if(balance.doubleValue()<0) throw new RuntimeException("Insufficient balance");

            account.setAmount(balance);
            accountRepository.save(account);
    }

    @Transactional(readOnly = true)
    public BigDecimal balanceEnquiry(Long accountId){
            return  accountRepository
                    .findById(accountId).orElseThrow(() ->  new RuntimeException("Account not found!"))
                    .getAmount();

    }

}
