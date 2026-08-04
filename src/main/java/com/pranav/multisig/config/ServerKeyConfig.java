package com.pranav.multisig.config;

import org.bitcoinj.crypto.DeterministicKey;
import org.bitcoinj.crypto.HDKeyDerivation;
import org.bitcoinj.crypto.MnemonicCode;
import org.bitcoinj.crypto.MnemonicException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.List;

@Configuration
public class ServerKeyConfig {

    @Value("${bitcoin.server-seed-mnemonic}")
    private String mnemonic;

    /**
     * Loads the BIP39 mnemonic once on startup and creates the root BIP32 master key.
     * The plaintext seed never touches disk or DB — it lives only in JVM heap.
     * For production: replace this bean with a KMS decrypt call; the rest of the
     * codebase is unchanged.
     */
    @Bean
    public DeterministicKey serverMasterKey() {
        List<String> words = Arrays.asList(mnemonic.trim().split("\\s+"));
        try {
            MnemonicCode.INSTANCE.check(words);
        } catch (MnemonicException e) {
            throw new IllegalStateException("Invalid bitcoin.server-seed-mnemonic: " + e.getMessage(), e);
        }
        byte[] seed = MnemonicCode.toSeed(words, "");
        return HDKeyDerivation.createMasterPrivateKey(seed);
    }
}
