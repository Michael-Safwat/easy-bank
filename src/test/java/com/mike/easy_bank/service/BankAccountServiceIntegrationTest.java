package com.mike.easy_bank.service;

import com.mike.easy_bank.dto.AccountCreationRequest;
import com.mike.easy_bank.dto.AccountCreationResponse;
import com.mike.easy_bank.entity.BankAccount;
import com.mike.easy_bank.entity.BankCard;
import com.mike.easy_bank.entity.Customer;
import com.mike.easy_bank.entity.Status;
import com.mike.easy_bank.repository.BankAccountRepository;
import com.mike.easy_bank.repository.BankCardRepository;
import com.mike.easy_bank.repository.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;

@Testcontainers
@SpringBootTest
public class BankAccountServiceIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>(DockerImageName.parse("postgres:16"));

    @Autowired
    BankAccountService bankAccountService;

    @Autowired
    BankAccountRepository bankAccountRepository;
    @Autowired
    CustomerRepository customerRepository;
    @MockitoSpyBean
    BankCardRepository bankCardRepository;

    @BeforeEach
    void setUp() {
        bankAccountRepository.deleteAllInBatch();
        bankCardRepository.deleteAllInBatch();
        customerRepository.deleteAllInBatch();
    }

    @Test
    void openAccountSuccess() {
        String nid = "1234567891234567";
        String name = "mike";
        BigDecimal amount = new BigDecimal("250.00");
        AccountCreationRequest accountCreationRequest = AccountCreationRequest.builder()
                .nid(nid)
                .customerName(name)
                .depositAmount(amount)
                .build();

        AccountCreationResponse response = bankAccountService.openAccount(accountCreationRequest);

        assertEquals(1, bankAccountRepository.count());
        assertEquals(1, customerRepository.count());
        assertEquals(1, bankCardRepository.count());

        Customer savedCustomer = customerRepository.findByNid(nid).orElseThrow();
        BankAccount savedAccount = bankAccountRepository.findAll().getFirst();
        BankCard savedCard = bankCardRepository.findAll().getFirst();

        assertEquals(name, savedCustomer.getName());
        assertEquals(amount, savedAccount.getBalance());
        assertEquals(Status.ACTIVE, savedAccount.getStatus());
        assertEquals(Status.INACTIVE, savedCard.getStatus());

        assertNotNull(savedAccount.getBankCard());
        assertEquals(savedCard.getId(), savedAccount.getBankCard().getId());
        assertEquals(savedCustomer.getId(), savedCard.getCardHolder().getId());
        assertEquals(savedCustomer.getId(), savedAccount.getCustomer().getId());
        assertNotEquals(response.bankCard().cardNumber(), savedCard.getCardNumber());
        assertNotEquals(response.bankCard().cvv(), savedCard.getCvv());
    }

    @Test
    void openAccountFails() {
        String nid = "1234567891234567";
        String name = "mike";
        AccountCreationRequest accountCreationRequest = AccountCreationRequest.builder()
                .nid(nid)
                .customerName(name)
                .build();

        doThrow(new RuntimeException("Simulated DB failure")).when(bankCardRepository).save(any());

        assertThrows(RuntimeException.class, () -> bankAccountService.openAccount(accountCreationRequest));

        assertEquals(0, bankAccountRepository.count());
        assertEquals(0, customerRepository.count());
        assertEquals(0, bankCardRepository.count());
    }
}
