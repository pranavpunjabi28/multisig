package com.pranav.multisig.service.wallet;

import com.pranav.multisig.domain.entity.Cosigner;
import com.pranav.multisig.domain.entity.DerivedAddress;
import com.pranav.multisig.domain.entity.Wallet;
import com.pranav.multisig.domain.enums.CosignerRole;
import com.pranav.multisig.repository.CosignerRepository;
import com.pranav.multisig.repository.DerivedAddressRepository;
import com.pranav.multisig.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AddressBatchService {

    static final int BATCH_SIZE = 20;
    static final int REFILL_THRESHOLD = 5;

    private final WalletRepository walletRepository;
    private final CosignerRepository cosignerRepository;
    private final DerivedAddressRepository derivedAddressRepository;
    private final AddressDerivationService addressDerivationService;

    /**
     * Synchronous batch derivation — called at wallet creation with xpubs already in memory.
     * Runs within the caller's transaction.
     */
    public void deriveBatch(Wallet wallet, String serverXpub, String mobileXpub,
                            String hardwareXpub, int change, int fromIndex, int count) {
        List<DerivedAddress> batch = new java.util.ArrayList<>(count);
        for (int i = fromIndex; i < fromIndex + count; i++) {
            AddressDerivationResult r = addressDerivationService.derive(
                serverXpub, mobileXpub, hardwareXpub, change, i);
            DerivedAddress addr = new DerivedAddress();
            addr.setWallet(wallet);
            addr.setAddress(r.address());
            addr.setRedeemScript(r.redeemScriptHex());
            addr.setWitnessScript(r.witnessScriptHex());
            addr.setChange(change == 1);
            addr.setAddressIndex(i);
            batch.add(addr);
        }
        derivedAddressRepository.saveAll(batch);
    }

    /**
     * Async refill — fires in a background thread for the specific wallet that ran low.
     * Loads cosigners from DB in its own transaction — safe to call across thread boundaries.
     */
    @Async
    @Transactional
    public void scheduleRefill(UUID walletId, int change, int fromIndex, int count) {
        Wallet wallet = walletRepository.findByExternalId(walletId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Wallet not found during refill"));

        List<Cosigner> cosigners = cosignerRepository.findByWallet(wallet);
        String serverXpub   = xpubByRole(cosigners, CosignerRole.SERVER);
        String mobileXpub   = xpubByRole(cosigners, CosignerRole.MOBILE);
        String hardwareXpub = xpubByRole(cosigners, CosignerRole.HARDWARE);

        deriveBatch(wallet, serverXpub, mobileXpub, hardwareXpub, change, fromIndex, count);
    }

    private String xpubByRole(List<Cosigner> cosigners, CosignerRole role) {
        return cosigners.stream()
            .filter(c -> c.getRole() == role)
            .map(Cosigner::getXpub)
            .findFirst()
            .orElseThrow(() -> new IllegalStateException("Missing cosigner role: " + role));
    }
}
