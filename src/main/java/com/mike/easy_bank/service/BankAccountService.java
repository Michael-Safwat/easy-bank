package com.mike.easy_bank.service;


import com.mike.easy_bank.dto.*;
import com.mike.easy_bank.entity.BankAccount;
import com.mike.easy_bank.entity.BankCard;
import com.mike.easy_bank.entity.Customer;
import com.mike.easy_bank.entity.Status;
import com.mike.easy_bank.repository.BankAccountRepository;
import com.mike.easy_bank.repository.BankCardRepository;
import com.mike.easy_bank.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class BankAccountService {
    private final BankAccountRepository bankAccountRepository;
    private final CustomerRepository customerRepository;
    private final BankCardRepository bankCardRepository;
    private final CryptoService cryptoService;

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final int BANK_ACCOUNT_GENERATION_MAX_ATTEMPTS = 5;

    private static final String CARD_BIN = "400000"; // 6-digit Visa test BIN
    private static final int CARD_GENERATION_MAX_ATTEMPTS = 5;


    public AccountCreationResponse openAccount(AccountCreationRequest accountCreationRequest) {

        Customer customer = fetchOrCreateCustomerProfile(accountCreationRequest.getNid(), accountCreationRequest.getCustomerName());
        BankAccount bankAccount = createBankAccountForCustomer(customer, accountCreationRequest.getDepositAmount());
        BankCard bankCard = issueCardForCustomerAccount(bankAccount, customer);

        bankAccount.setBankCard(bankCard);
        bankAccountRepository.save(bankAccount);

        return new AccountCreationResponse(
                new CustomerSummaryDto(
                        customer.getName(),
                        customer.getNid()),
                new BankAccountDto(
                        bankAccount.getAccountNumber(),
                        bankAccount.getStatus(),
                        bankAccount.getBalance()),
                new BankCardDto(
                        cryptoService.aesDecrypt(bankCard.getCardNumber()),
                        bankCard.getCardName(),
                        bankCard.getExpiryDate(),
                        cryptoService.aesDecrypt(bankCard.getCvv()),
                        bankCard.getStatus())
        );
    }

    private Customer fetchOrCreateCustomerProfile(String nid, String name) {
        log.info("Creating customer profile or fetching existing one");
        Optional<Customer> customer = customerRepository.findByNid(nid);

        if (customer.isEmpty()) {
            Customer newCustomer = Customer.builder()
                    .name(name)
                    .nid(nid)
                    .bankAccounts(new ArrayList<>())
                    .bankCards(new ArrayList<>())
                    .build();
            return customerRepository.save(newCustomer);
        }
        return customer.get();
    }

    private BankAccount createBankAccountForCustomer(Customer customer, BigDecimal depositAmount) {
        log.info("Creating customer bank account");
        for (int attempt = 1; attempt <= BANK_ACCOUNT_GENERATION_MAX_ATTEMPTS; attempt++) {

            if (depositAmount == null) {
                depositAmount = BigDecimal.ZERO;
            }

            BankAccount bankAccount = BankAccount.builder()
                    .accountNumber(generateBankAccountNumber())
                    .status(Status.ACTIVE)
                    .balance(depositAmount)
                    .customer(customer)
                    .build();

            try {
                return bankAccountRepository.saveAndFlush(bankAccount);
            } catch (DataIntegrityViolationException e) {
                // Duplicate accountNumber hit the DB UNIQUE constraint; loop continues to next attempt
                if (attempt == BANK_ACCOUNT_GENERATION_MAX_ATTEMPTS) {
                    throw new IllegalStateException(
                            "Failed to generate a unique bank account number after " + BANK_ACCOUNT_GENERATION_MAX_ATTEMPTS + " attempts", e);
                }
            }
        }
        throw new IllegalStateException("Unexpected exit from account generation loop");
    }

    private String generateBankAccountNumber() {
        int randomNumber = SECURE_RANDOM.nextInt(1_000_000_000);
        String nineDigitNumber = String.format("%09d", randomNumber);
        return nineDigitNumber + calculateLuhnCheckDigit(nineDigitNumber);
    }

    private BankCard issueCardForCustomerAccount(BankAccount bankAccount, Customer customer) {
        log.info("Issuing customer bank card");
        for (int attempt = 1; attempt <= CARD_GENERATION_MAX_ATTEMPTS; attempt++) {
            String bankCardNumber = generateBankCardNumber();
            BankCard card = BankCard.builder()
                    .bankAccount(bankAccount)
                    .cardHolder(customer)
                    .cardName(customer.getName())
                    .cardNumber(cryptoService.aesEncrypt(bankCardNumber))
                    .cardNumberHash(cryptoService.hmacHash(bankCardNumber))
                    .lastFourDigits(bankCardNumber.substring(bankCardNumber.length()-4))
                    .cvv(cryptoService.aesEncrypt(generateCvv()))
                    .expiryDate(LocalDate.now().plusYears(3)
                            .withDayOfMonth(LocalDate.now().plusYears(3).lengthOfMonth()))
                    .status(Status.INACTIVE)
                    .build();

            try {
                return bankCardRepository.saveAndFlush(card);
            } catch (DataIntegrityViolationException e) {
                if (attempt == CARD_GENERATION_MAX_ATTEMPTS) {
                    throw new IllegalStateException(
                            "Failed to generate a unique card number after "
                                    + CARD_GENERATION_MAX_ATTEMPTS + " attempts", e);
                }
            }
        }
        throw new IllegalStateException("Unexpected exit from card generation loop");
    }

    private String generateBankCardNumber() {
        int randomPart = SECURE_RANDOM.nextInt(1_000_000_000);
        String nineRandomDigits = String.format("%09d", randomPart);

        String firstFifteenDigits = CARD_BIN + nineRandomDigits;
        int checkDigit = calculateLuhnCheckDigit(firstFifteenDigits);

        return firstFifteenDigits + checkDigit;
    }

    private String generateCvv() {
        return String.format("%03d", SECURE_RANDOM.nextInt(1000));
    }

    private int calculateLuhnCheckDigit(String number) {

        int sum = 0;
        boolean shouldDouble = true;

        for (int i = number.length() - 1; i >= 0; i--) {
            int digit = number.charAt(i) - '0';

            if (shouldDouble) {
                digit *= 2;
                if (digit > 9) {
                    digit -= 9;
                }
            }

            sum += digit;
            shouldDouble = !shouldDouble;
        }

        return (10 - (sum % 10)) % 10;
    }
}
