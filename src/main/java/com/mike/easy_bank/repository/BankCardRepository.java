package com.mike.easy_bank.repository;

import com.mike.easy_bank.entity.BankCard;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BankCardRepository extends JpaRepository<BankCard, Long> {
}
