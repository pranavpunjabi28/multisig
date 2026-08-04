package com.pranav.multisig.domain.entity;

import com.pranav.multisig.domain.enums.CosignerRole;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "cosigners")
@Getter
@Setter
@NoArgsConstructor
public class Cosigner {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "wallet_id", nullable = false)
    private Wallet wallet;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CosignerRole role;

    @Column(nullable = false)
    private String xpub;

    @Column(name = "derivation_path")
    private String derivationPath;
}
