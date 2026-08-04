package com.pranav.multisig.config;

import org.bitcoinj.base.BitcoinNetwork;
import org.bitcoinj.base.Network;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BitcoinNetworkConfig {

    @Value("${bitcoin.network:REGTEST}")
    private String network;

    @Bean
    public Network bitcoinNetwork() {
        return switch (network.toUpperCase()) {
            case "MAINNET" -> BitcoinNetwork.MAINNET;
            case "TESTNET" -> BitcoinNetwork.TESTNET;
            // REGTEST uses the same BIP32 version bytes and P2SH prefix as TESTNET
            default -> BitcoinNetwork.REGTEST;
        };
    }
}
