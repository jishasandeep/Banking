package com.banking.controller;


import com.banking.service.BankingService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/bank")
public class BankController {

    private final BankingService service;

    public BankController(BankingService service) {
        this.service = service;
    }

    @PostMapping("/{id}/deposit/{amount}")
    public String deposit(@PathVariable Long id, @PathVariable BigDecimal amount) {
        service.deposit(id, amount);
        return "Deposited " + amount;
    }

    @PostMapping("/{id}/withdraw/{amount}")
    public String withdraw(@PathVariable Long id, @PathVariable BigDecimal amount) {
        service.withdrawal(id, amount);
        return "Withdrew " + amount;
    }

    @GetMapping("/{id}/balance")
    public String balance(@PathVariable Long id) {
        return "Balance = " + service.balanceEnquiry(id);
    }
}
