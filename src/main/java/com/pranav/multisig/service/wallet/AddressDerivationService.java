package com.pranav.multisig.service.wallet;

import org.bitcoinj.base.Address;
import org.bitcoinj.base.Network;
import org.bitcoinj.crypto.ChildNumber;
import org.bitcoinj.crypto.DeterministicKey;
import org.bitcoinj.crypto.ECKey;
import org.bitcoinj.crypto.HDKeyDerivation;
import org.bitcoinj.script.Script;
import org.bitcoinj.script.ScriptBuilder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;

@Service
public class AddressDerivationService {

    private final Network network;

    public AddressDerivationService(Network bitcoinNetwork) {
        this.network = bitcoinNetwork;
    }

    /**
     * Derives a P2SH-P2WSH 2-of-3 multisig address from three account-level xpubs.
     *
     * Script structure:
     *   witnessScript  = OP_2 <pub1> <pub2> <pub3> OP_3 OP_CHECKMULTISIG  (BIP67 sorted)
     *   redeemScript   = OP_0 <SHA256(witnessScript)>                       (P2WSH)
     *   scriptPubKey   = OP_HASH160 <HASH160(redeemScript)> OP_EQUAL        (P2SH)
     */
    public AddressDerivationResult derive(String xpub1, String xpub2, String xpub3, int change, int index) {
        ECKey key1 = deriveChildKey(xpub1, change, index);
        ECKey key2 = deriveChildKey(xpub2, change, index);
        ECKey key3 = deriveChildKey(xpub3, change, index);

        // BIP67: lexicographic sort on compressed public key bytes — use bitcoinj's built-in comparator
        List<ECKey> sorted = new ArrayList<>(List.of(key1, key2, key3));
        sorted.sort(ECKey.PUBKEY_COMPARATOR);

        Script witnessScript = ScriptBuilder.createMultiSigOutputScript(2, sorted);
        Script redeemScript  = ScriptBuilder.createP2WSHOutputScript(witnessScript);
        Script p2shOutput    = ScriptBuilder.createP2SHOutputScript(redeemScript);
        Address address      = p2shOutput.getToAddress(network);

        return new AddressDerivationResult(
            address.toString(),
            HexFormat.of().formatHex(redeemScript.program()),
            HexFormat.of().formatHex(witnessScript.program())
        );
    }

    /**
     * Validates that a given xpub string can be parsed by BitcoinJ against the configured network.
     */
    public void validateXpub(String xpub) {
        try {
            // bitcoinj 0.17.1: deserializeB58 takes (String, Network) — no parent-key parameter
            DeterministicKey.deserializeB58(xpub, network);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid xpub: " + e.getMessage());
        }
    }

    private ECKey deriveChildKey(String xpub, int change, int index) {
        DeterministicKey accountKey = DeterministicKey.deserializeB58(xpub, network);
        DeterministicKey changeKey  = HDKeyDerivation.deriveChildKey(accountKey, new ChildNumber(change, false));
        DeterministicKey indexKey   = HDKeyDerivation.deriveChildKey(changeKey,  new ChildNumber(index,  false));
        return ECKey.fromPublicOnly(indexKey.getPubKey());
    }
}
