package com.pranav.multisig.service.wallet;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parses the BIP380 key origin expression format: [fingerprint/path]xpub
 *
 * Used by Coldcard, BDK, Sparrow, and BlueWallet when exporting account xpubs.
 * Both full origin format and plain xpubs are accepted.
 */
public record KeyOrigin(String fingerprint, String path, String xpub) {

    private static final Pattern ORIGIN_FORMAT =
        Pattern.compile("^\\[([0-9a-fA-F]{8})/([^\\]]+)\\](.+)$");

    public static KeyOrigin parse(String input) {
        Matcher m = ORIGIN_FORMAT.matcher(input.trim());
        if (m.matches()) {
            return new KeyOrigin(m.group(1), m.group(2), m.group(3));
        }
        return new KeyOrigin("00000000", "", input.trim());
    }
}
