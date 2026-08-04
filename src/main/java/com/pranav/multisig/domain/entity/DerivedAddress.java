package com.pranav.multisig.domain.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "derived_addresses")
@Getter
@Setter
@NoArgsConstructor
public class DerivedAddress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "wallet_id", nullable = false)
    private Wallet wallet;

    @Column(nullable = false, unique = true)
    private String address;

    @Column(name = "redeem_script", nullable = false, columnDefinition = "TEXT")
    private String redeemScript;

    @Column(name = "witness_script", nullable = false, columnDefinition = "TEXT")
    private String witnessScript;

    @Column(nullable = false)
    private Boolean change = false;

    @Column(name = "address_index", nullable = false)
    private Integer addressIndex;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();
}
