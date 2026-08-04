package com.pranav.multisig.service.wallet;

import org.springframework.stereotype.Service;

/**
 * Builds Bitcoin output descriptors in the format understood by BDK, Sparrow, and Coldcard.
 *
 * The sortedmulti() function handles BIP67 pubkey sorting automatically at every index —
 * no manual sorting needed here. The key origin [fingerprint/path] is metadata for hardware
 * wallets and allows them to locate the signing key in their BIP32 hierarchy.
 */
@Service
public class DescriptorService {

    /**
     * Builds a sh(wsh(sortedmulti(...))) descriptor for receive or change addresses.
     *
     * Format: sh(wsh(sortedmulti(2,[fp1/path1]xpub1/change/*,[fp2/path2]xpub2/change/*,[fp3/path3]xpub3/change/*)))
     *
     * @param serverFp   master fingerprint of the server key (4 hex bytes, e.g. "d34db33f")
     * @param serverPath derivation path of the server account key (e.g. "48h/1h/0h/1h")
     * @param serverXpub account-level xpub for the server key
     * @param mobileFp   master fingerprint for the mobile key ("00000000" if unknown)
     * @param mobilePath derivation path for the mobile account key
     * @param mobileXpub account-level xpub for the mobile key
     * @param hwFp       master fingerprint for the hardware wallet ("00000000" if unknown)
     * @param hwPath     derivation path for the hardware wallet account key
     * @param hwXpub     account-level xpub for the hardware wallet key
     * @param change     0 for receive addresses, 1 for change addresses
     */
    public String buildDescriptor(
            String serverFp, String serverPath, String serverXpub,
            String mobileFp, String mobilePath, String mobileXpub,
            String hwFp, String hwPath, String hwXpub,
            int change) {

        String serverKey = formatKey(serverFp, serverPath, serverXpub, change);
        String mobileKey = formatKey(mobileFp, mobilePath, mobileXpub, change);
        String hwKey = formatKey(hwFp, hwPath, hwXpub, change);

        return String.format("sh(wsh(sortedmulti(2,%s,%s,%s)))", serverKey, mobileKey, hwKey);
    }

    private String formatKey(String fingerprint, String path, String xpub, int change) {
        // [fingerprint/path]xpub/change/*
        return String.format("[%s/%s]%s/%d/*", fingerprint, path, xpub, change);
    }
}
