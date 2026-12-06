package com.mike.easy_bank.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class BankCard {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    private String cardNumber;
    private String cardName;
    private String expiryDate;
    private String cvv;

    @ManyToOne
    @JoinColumn(name = "customer_id")
    private Customer cardHolder;

    @OneToOne(mappedBy = "bankCard")
    private BankAccount bankAccount;
}
