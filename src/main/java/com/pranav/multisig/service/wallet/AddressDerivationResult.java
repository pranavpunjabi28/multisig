package com.pranav.multisig.service.wallet;

public record AddressDerivationResult(
    String address,
    String redeemScriptHex,  // P2WSH script: OP_0 <SHA256(witnessScript)>
    String witnessScriptHex  // Multisig script: OP_2 <pub1> <pub2> <pub3> OP_3 OP_CHECKMULTISIG
) {}
