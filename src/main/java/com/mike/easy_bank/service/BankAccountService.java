package com.mike.easy_bank.service;


import com.mike.easy_bank.dto.*;
import com.mike.easy_bank.entity.*;
import com.mike.easy_bank.repository.BankAccountRepository;
import com.mike.easy_bank.repository.BankCardRepository;
import com.mike.easy_bank.repository.CustomerRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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

    private static final String CARD_BIN = "400000"; // 6-digit Visa test BIN


    @Transactional
    public AccountCreationResponse openAccount(AccountCreationRequest accountCreationRequest) {

        Customer customer = fetchOrCreateCustomerProfile(accountCreationRequest.getNid(), accountCreationRequest.getCustomerName());
        BankAccount bankAccount = createBankAccountForCustomer(customer, accountCreationRequest.getDepositAmount());
        BankCardCreationData bankCardCreationData = issueCardForCustomerAccount(bankAccount, customer);
        BankCard bankCard = bankCardCreationData.getBankCard();
        linkBankCardToBankAccount(bankAccount, bankCard);

        return new AccountCreationResponse(
                new CustomerSummaryDto(
                        customer.getName(),
                        customer.getNid()),
                new BankAccountDto(
                        bankAccount.getAccountNumber(),
                        bankAccount.getStatus(),
                        bankAccount.getBalance()),
                new BankCardDto(
                        bankCardCreationData.getCardNumber(),
                        bankCard.getCardName(),
                        bankCard.getExpiryDate(),
                        bankCardCreationData.getCvv(),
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

        if (depositAmount == null) {
            depositAmount = BigDecimal.ZERO;
        }

        BankAccount bankAccount = BankAccount.builder()
                .accountNumber(generateBankAccountNumber())
                .status(Status.ACTIVE)
                .balance(depositAmount)
                .customer(customer)
                .build();

        return bankAccountRepository.save(bankAccount);
    }

    private String generateBankAccountNumber() {
        int randomNumber = SECURE_RANDOM.nextInt(1_000_000_000);
        String nineDigitNumber = String.format("%09d", randomNumber);
        return nineDigitNumber + calculateLuhnCheckDigit(nineDigitNumber);
    }

    private BankCardCreationData issueCardForCustomerAccount(BankAccount bankAccount, Customer customer) {
        log.info("Issuing customer bank card");

        String bankCardNumber = generateBankCardNumber();
        String cvv = generateCvv();
        BankCard card = BankCard.builder()
                .bankAccount(bankAccount)
                .cardHolder(customer)
                .cardName(customer.getName())
                .cardNumber(cryptoService.aesEncrypt(bankCardNumber))
                .cardNumberHash(cryptoService.hmacHash(bankCardNumber))
                .lastFourDigits(bankCardNumber.substring(bankCardNumber.length() - 4))
                .cvv(cryptoService.aesEncrypt(cvv))
                .expiryDate(LocalDate.now().plusYears(3).withDayOfMonth(LocalDate.now().plusYears(3).lengthOfMonth()))
                .status(Status.INACTIVE)
                .build();

        return new BankCardCreationData(bankCardRepository.save(card), bankCardNumber, cvv);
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

    private void linkBankCardToBankAccount(BankAccount bankAccount, BankCard bankCard) {
        bankAccount.setBankCard(bankCard);
        bankAccountRepository.save(bankAccount);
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