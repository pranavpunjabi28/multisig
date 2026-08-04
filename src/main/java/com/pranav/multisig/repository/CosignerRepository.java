package com.pranav.multisig.repository;

import com.pranav.multisig.domain.entity.Cosigner;
import com.pranav.multisig.domain.entity.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CosignerRepository extends JpaRepository<Cosigner, Long> {
    List<Cosigner> findByWallet(Wallet wallet);
}
