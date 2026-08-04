package com.pranav.multisig.service.key;

import org.bitcoinj.base.Network;
import org.bitcoinj.crypto.ChildNumber;
import org.bitcoinj.crypto.DeterministicKey;
import org.bitcoinj.crypto.HDKeyDerivation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HexFormat;

@Service
public class ServerKeyService {

    private final DeterministicKey masterKey;
    private final Network network;
    private final int coinType;

    public ServerKeyService(
            DeterministicKey serverMasterKey,
            Network bitcoinNetwork,
            @Value("${bitcoin.derivation.coin-type:1}") int coinType) {
        this.masterKey = serverMasterKey;
        this.network = bitcoinNetwork;
        this.coinType = coinType;
    }

    /**
     * Derives the server's account-level xpub for the given wallet.
     * Path: m/48'/coinType'/walletIndex'/1'  (BIP48, script type 1' = P2SH-P2WSH)
     */
    public String deriveAccountXpub(int walletIndex) {
        DeterministicKey accountKey = deriveAccountKey(walletIndex);
        return accountKey.serializePubB58(network);
    }

    /**
     * Returns the BIP48 derivation path string for a given wallet index.
     */
    public String derivationPath(int walletIndex) {
        return String.format("48h/%dh/%dh/1h", coinType, walletIndex);
    }

    /**
     * Returns the master key fingerprint (first 4 bytes of HASH160(masterPubKey)).
     * Used in descriptor key origin notation: [fingerprint/path]xpub
     */
    public String masterFingerprint() {
        byte[] identifier = masterKey.getIdentifier(); // = HASH160(masterPubKey)
        return HexFormat.of().formatHex(new byte[]{identifier[0], identifier[1], identifier[2], identifier[3]});
    }

    private DeterministicKey deriveAccountKey(int walletIndex) {
        DeterministicKey key = masterKey;
        key = HDKeyDerivation.deriveChildKey(key, new ChildNumber(48, true));
        key = HDKeyDerivation.deriveChildKey(key, new ChildNumber(coinType, true));
        key = HDKeyDerivation.deriveChildKey(key, new ChildNumber(walletIndex, true));
        key = HDKeyDerivation.deriveChildKey(key, new ChildNumber(1, true));
        return key;
    }
}
