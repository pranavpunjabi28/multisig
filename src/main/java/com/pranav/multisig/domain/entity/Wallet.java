package com.pranav.multisig.domain.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "wallets")
@Getter
@Setter
@NoArgsConstructor
public class Wallet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "external_id", nullable = false, updatable = false, unique = true)
    private UUID externalId = UUID.randomUUID();

    @Column(name = "wallet_index", unique = true)
    private Integer walletIndex;

    @Column(nullable = false)
    private String status = "ACTIVE";

    @Column(nullable = false)
    private String network;

    @Column(columnDefinition = "TEXT")
    private String descriptor;

    @Column(name = "next_receive_index", nullable = false)
    private Integer nextReceiveIndex = 1;

    @Column(name = "next_change_index", nullable = false)
    private Integer nextChangeIndex = 0;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();
}
