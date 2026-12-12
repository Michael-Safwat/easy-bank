package com.mike.easy_bank.dto;

import com.mike.easy_bank.entity.Status;

import java.time.LocalDate;

public record BankCardDto(
        String cardNumber,
        String cardName,
        LocalDate expiryDate,
        String cvv,
        Status status
) {}
