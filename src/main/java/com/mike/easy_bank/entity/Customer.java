package com.mike.easy_bank.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Getter
@Setter
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    private String name;

    @OneToMany(cascade = CascadeType.ALL, mappedBy = "customer")
    private List<BankAccount> bankAccounts;

    @OneToMany(cascade = CascadeType.ALL, mappedBy = "cardHolder")
    private List<BankCard> bankCards;
}
