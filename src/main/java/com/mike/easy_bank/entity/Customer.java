package com.mike.easy_bank.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    private String name;
    @Column(unique = true, nullable = false)
    private String nid;

    @OneToMany(cascade = CascadeType.ALL, mappedBy = "customer")
    private List<BankAccount> bankAccounts;

    @OneToMany(cascade = CascadeType.ALL, mappedBy = "cardHolder")
    private List<BankCard> bankCards;
}
