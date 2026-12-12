package com.mike.easy_bank.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountCreationRequest {

    @NotNull(message = "Customer name can't be missing")
    @NotEmpty(message = "Customer name can't be empty")
    private String customerName;

    @NotNull(message = "Customer national ID can't be missing")
    @NotEmpty(message = "Customer national ID can't be empty")
    private String nid;

    @PositiveOrZero(message = "Deposit amount must be positive number")
    private BigDecimal depositAmount;
}
