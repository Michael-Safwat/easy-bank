package com.mike.easy_bank.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BankCardCreationData {
    private BankCard bankCard;
    private String cardNumber;
    private String cvv;
}
