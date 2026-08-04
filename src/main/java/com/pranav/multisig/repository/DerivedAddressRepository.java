package com.pranav.multisig.repository;

import com.pranav.multisig.domain.entity.DerivedAddress;
import com.pranav.multisig.domain.entity.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DerivedAddressRepository extends JpaRepository<DerivedAddress, Long> {
    List<DerivedAddress> findByWalletAndChange(Wallet wallet, Boolean change);
    Optional<DerivedAddress> findByWalletAndChangeAndAddressIndex(Wallet wallet, Boolean change, Integer index);

    long countByWalletAndChangeAndAddressIndexGreaterThanEqual(Wallet wallet, Boolean change, Integer fromIndex);
}
