package com.mike.easy_bank.dto;

import com.mike.easy_bank.entity.Status;

import java.math.BigDecimal;

public record BankAccountDto(
        String accountNumber,
        Status status,
        BigDecimal balance
) {}
