package com.pranav.multisig.service.wallet;

import com.pranav.multisig.api.dto.NextAddressResponse;
import com.pranav.multisig.domain.entity.DerivedAddress;
import com.pranav.multisig.domain.entity.Wallet;
import com.pranav.multisig.repository.DerivedAddressRepository;
import com.pranav.multisig.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AddressIssuanceService {

    private final WalletRepository walletRepository;
    private final DerivedAddressRepository derivedAddressRepository;
    private final AddressBatchService addressBatchService;

    @Transactional
    public NextAddressResponse issueNextReceiveAddress(UUID walletId) {
        Wallet wallet = walletRepository.findByExternalId(walletId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Wallet not found"));

        int index = wallet.getNextReceiveIndex();

        // Pure DB lookup — zero Bitcoin crypto on the hot path
        DerivedAddress addr = derivedAddressRepository
            .findByWalletAndChangeAndAddressIndex(wallet, false, index)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                "Address pool exhausted — refill in progress, retry shortly"));

        wallet.setNextReceiveIndex(index + 1);
        walletRepository.save(wallet);

        // Count remaining pre-derived addresses and trigger refill for THIS wallet only if running low
        long remaining = derivedAddressRepository
            .countByWalletAndChangeAndAddressIndexGreaterThanEqual(wallet, false, index + 1);

        if (remaining < AddressBatchService.REFILL_THRESHOLD) {
            addressBatchService.scheduleRefill(
                walletId, 0, index + 1 + (int) remaining, AddressBatchService.BATCH_SIZE
            );
        }

        return new NextAddressResponse(addr.getAddress(), index);
    }
}
