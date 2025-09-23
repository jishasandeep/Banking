package com.banking.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;


@Data
@Entity
@RequiredArgsConstructor
public class Account{
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long accountId;
        private String accountNumber;
        private Long userId;
        private BigDecimal amount;
        @Version
        private Long version;


        public Account(String accountNumber, Long userId, BigDecimal amount) {
            this.accountNumber = accountNumber;
            this.userId = userId;
            this.amount = amount;
        }

        public Account(String accountNumber, BigDecimal amount) {
            this.accountNumber = accountNumber;
            this.amount = amount;
        }
}
