package com.mike.easy_bank.resource;

import com.mike.easy_bank.dto.AccountCreationRequest;
import com.mike.easy_bank.dto.AccountCreationResponse;
import com.mike.easy_bank.service.BankAccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class BankAccountResource {

    private final BankAccountService bankAccountService;

    @PostMapping("/openAccount")
    public ResponseEntity<AccountCreationResponse> openAccount(@Valid @RequestBody AccountCreationRequest accountCreationRequest){
        log.info("Starting opening account for customer");
        AccountCreationResponse accountCreationResponse = bankAccountService.openAccount(accountCreationRequest);
        return new ResponseEntity<>(accountCreationResponse, HttpStatus.CREATED);
    }
}
