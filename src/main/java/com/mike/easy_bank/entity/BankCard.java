package com.mike.easy_bank.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BankCard {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    @Column(nullable = false)
    private String cardNumber;
    @Column(unique = true, nullable = false)
    private String cardNumberHash;
    @Column(nullable = false)
    private String lastFourDigits;
    private String cardName;
    private LocalDate expiryDate;
    @Column(nullable = false)
    private String cvv;
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Status status;
    private String pin;

    @ManyToOne
    @JoinColumn(name = "customer_id")
    private Customer cardHolder;

    @OneToOne(mappedBy = "bankCard")
    private BankAccount bankAccount;
}
