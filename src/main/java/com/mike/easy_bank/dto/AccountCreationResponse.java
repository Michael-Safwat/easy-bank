package com.mike.easy_bank.dto;


public record AccountCreationResponse(
        CustomerSummaryDto customer,
        BankAccountDto bankAccount,
        BankCardDto bankCard
) {}
