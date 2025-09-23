package com.banking.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public record User(
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        Long userId,
        String name,
        String address
) {
}
