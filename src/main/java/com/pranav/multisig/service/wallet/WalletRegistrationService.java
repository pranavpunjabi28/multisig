package com.pranav.multisig.service.wallet;

import com.pranav.multisig.api.dto.RegisterWalletRequest;
import com.pranav.multisig.api.dto.WalletCreatedResponse;
import com.pranav.multisig.domain.entity.Cosigner;
import com.pranav.multisig.domain.entity.Wallet;
import com.pranav.multisig.domain.enums.CosignerRole;
import com.pranav.multisig.repository.CosignerRepository;
import com.pranav.multisig.repository.DerivedAddressRepository;
import com.pranav.multisig.repository.WalletRepository;
import com.pranav.multisig.service.key.ServerKeyService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class WalletRegistrationService {

    private final WalletRepository walletRepository;
    private final CosignerRepository cosignerRepository;
    private final DerivedAddressRepository derivedAddressRepository;
    private final ServerKeyService serverKeyService;
    private final AddressDerivationService addressDerivationService;
    private final DescriptorService descriptorService;
    private final AddressBatchService addressBatchService;

    @Value("${bitcoin.network:REGTEST}")
    private String network;

    @Value("${bitcoin.derivation.coin-type:1}")
    private int coinType;

    @Transactional
    public WalletCreatedResponse registerWallet(RegisterWalletRequest request) {
        KeyOrigin mobile   = KeyOrigin.parse(request.getMobileXpub());
        KeyOrigin hardware = KeyOrigin.parse(request.getHardwareXpub());

        addressDerivationService.validateXpub(mobile.xpub());
        addressDerivationService.validateXpub(hardware.xpub());

        // 1. Persist wallet row to get the auto-generated id (used as BIP32 account index)
        Wallet wallet = new Wallet();
        wallet.setNetwork(network.toUpperCase());
        wallet = walletRepository.save(wallet);

        int walletIndex = wallet.getId().intValue();
        wallet.setWalletIndex(walletIndex);

        // 2. Derive server account xpub at m/48'/coinType'/walletIndex'/1'
        String serverXpub = serverKeyService.deriveAccountXpub(walletIndex);
        String serverFp   = serverKeyService.masterFingerprint();
        String serverPath = serverKeyService.derivationPath(walletIndex);

        // BIP48: mobile/hardware always account=0; trust path from key origin if provided
        String mobilePath   = mobile.path().isEmpty()
            ? String.format("48h/%dh/0h/1h", coinType) : mobile.path();
        String hardwarePath = hardware.path().isEmpty()
            ? String.format("48h/%dh/0h/1h", coinType) : hardware.path();

        // 3. Build sortedmulti receive descriptor
        String descriptor = descriptorService.buildDescriptor(
            serverFp,               serverPath,   serverXpub,
            mobile.fingerprint(),   mobilePath,   mobile.xpub(),
            hardware.fingerprint(), hardwarePath, hardware.xpub(),
            0
        );
        wallet.setDescriptor(descriptor);
        wallet = walletRepository.save(wallet);

        // 4. Persist cosigners
        persistCosigner(wallet, CosignerRole.SERVER,   serverXpub,     serverPath);
        persistCosigner(wallet, CosignerRole.MOBILE,   mobile.xpub(),   mobilePath);
        persistCosigner(wallet, CosignerRole.HARDWARE, hardware.xpub(), hardwarePath);

        // 5. Pre-derive receive address batch[0..BATCH_SIZE-1] — address requests become pure DB lookups
        addressBatchService.deriveBatch(
            wallet, serverXpub, mobile.xpub(), hardware.xpub(),
            0, 0, AddressBatchService.BATCH_SIZE
        );

        // 6. Return index-0 as firstReceiveAddress (already in DB from batch above)
        String firstAddress = derivedAddressRepository
            .findByWalletAndChangeAndAddressIndex(wallet, false, 0)
            .orElseThrow()
            .getAddress();

        return new WalletCreatedResponse(
            wallet.getExternalId().toString(),
            serverXpub,
            descriptor,
            firstAddress,
            network.toUpperCase()
        );
    }

    private void persistCosigner(Wallet wallet, CosignerRole role, String xpub, String path) {
        Cosigner c = new Cosigner();
        c.setWallet(wallet);
        c.setRole(role);
        c.setXpub(xpub);
        c.setDerivationPath(path);
        cosignerRepository.save(c);
    }
}
