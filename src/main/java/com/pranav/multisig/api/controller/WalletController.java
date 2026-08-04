package com.pranav.multisig.api.controller;

import com.pranav.multisig.api.dto.RegisterWalletRequest;
import com.pranav.multisig.api.dto.WalletCreatedResponse;
import com.pranav.multisig.service.wallet.WalletRegistrationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/wallets")
@RequiredArgsConstructor
public class WalletController {

    private final WalletRegistrationService walletRegistrationService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public WalletCreatedResponse createWallet(@RequestBody @Valid RegisterWalletRequest request) {
        return walletRegistrationService.registerWallet(request);
    }
}
