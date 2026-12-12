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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BankAccountServiceTest {

    @Mock
    private BankAccountRepository bankAccountRepository;
    @Mock
    private CustomerRepository customerRepository;
    @Mock
    private BankCardRepository bankCardRepository;
    @Mock
    private CryptoService cryptoService;

    @InjectMocks
    private BankAccountService bankAccountService;

    @Test
    void openAccountShouldReturnAccountCreationResponse() {
        String name = "mike";
        String nid = "1234567891234567";
        AccountCreationRequest accountCreationRequest = AccountCreationRequest.builder()
                .customerName(name)
                .nid(nid)
                .build();

        when(customerRepository.save(any())).thenAnswer(returnsFirstArg());
        when(bankCardRepository.save(any())).thenAnswer(returnsFirstArg());
        when(bankAccountRepository.save(any())).thenAnswer(returnsFirstArg());
        when(cryptoService.aesEncrypt(anyString())).thenReturn("encrypted-value");
        when(cryptoService.hmacHash(anyString())).thenReturn("hashed-value");

        AccountCreationResponse accountCreationResponse = bankAccountService.openAccount(accountCreationRequest);

        ArgumentCaptor<BankCard> cardCaptor = ArgumentCaptor.forClass(BankCard.class);
        ArgumentCaptor<BankAccount> bankAccountCaptor = ArgumentCaptor.forClass(BankAccount.class);

        verify(bankCardRepository).save(cardCaptor.capture());
        verify(customerRepository).save(any());
        verify(bankAccountRepository, times(2)).save(bankAccountCaptor.capture());


        BankCard savedCard = cardCaptor.getValue();
        BankAccount savedBankAccount = bankAccountCaptor.getValue();

        assertNotNull(accountCreationResponse);
        assertEquals(name, accountCreationResponse.customer().name());
        assertEquals(nid, accountCreationResponse.customer().nid());
        assertEquals(10L, accountCreationResponse.bankAccount().accountNumber().length());
        assertEquals(name, accountCreationResponse.bankCard().cardName());
        assertEquals(16, accountCreationResponse.bankCard().cardNumber().length());
        assertEquals(3, accountCreationResponse.bankCard().cvv().length());
        assertEquals(savedCard, savedBankAccount.getBankCard());
        assertEquals(BigDecimal.ZERO, savedBankAccount.getBalance());
        assertEquals("encrypted-value", savedCard.getCardNumber());
        assertEquals("encrypted-value", savedCard.getCvv());
        assertEquals("hashed-value", savedCard.getCardNumberHash());
        assertEquals(Status.INACTIVE, savedCard.getStatus());
    }

    @Test
    void openAccountCustomerExistsDepositSent() {
        String name = "mike";
        String nid = "1234567891234567";
        AccountCreationRequest accountCreationRequest = AccountCreationRequest.builder()
                .customerName(name)
                .nid(nid)
                .depositAmount(new BigDecimal("100"))
                .build();

        Customer existingCustomer = Customer.builder()
                .name(name)
                .nid(nid)
                .build();

        when(customerRepository.findByNid(any())).thenReturn(Optional.of(existingCustomer));
        when(bankCardRepository.save(any())).thenAnswer(returnsFirstArg());
        when(bankAccountRepository.save(any())).thenAnswer(returnsFirstArg());

        AccountCreationResponse accountCreationResponse = bankAccountService.openAccount(accountCreationRequest);

        verifyNoMoreInteractions(customerRepository);
        verify(customerRepository, times(0)).save(any());

        assertEquals(BigDecimal.valueOf(100L), accountCreationResponse.bankAccount().balance());
    }
}
