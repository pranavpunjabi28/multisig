package com.pranav.multisig.api.controller;

import com.pranav.multisig.api.dto.NextAddressResponse;
import com.pranav.multisig.service.wallet.AddressIssuanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/addresses")
@RequiredArgsConstructor
public class AddressController {

    private final AddressIssuanceService addressIssuanceService;

    @GetMapping("/receive")
    public NextAddressResponse nextReceiveAddress(
            @RequestHeader("X-Wallet-Id") String walletIdHeader) {
        UUID walletId;
        try {
            walletId = UUID.fromString(walletIdHeader);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid X-Wallet-Id header");
        }
        return addressIssuanceService.issueNextReceiveAddress(walletId);
    }
}
