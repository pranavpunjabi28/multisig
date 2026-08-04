package com.pranav.multisig.api.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class RegisterWalletRequest {

    // Accepts full key origin format: [fingerprint/path]tpub...
    // or a plain xpub without origin metadata.
    @NotBlank(message = "mobileXpub is required")
    private String mobileXpub;

    @NotBlank(message = "hardwareXpub is required")
    private String hardwareXpub;
}
