package com.pranav.multisig.api.dto;

public record WalletCreatedResponse(
    String walletId,
    String serverXpub,
    String descriptor,
    String firstReceiveAddress,
    String network
) {}
