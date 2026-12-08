package com.acme.ticket.partner;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

final class PartnerSignature {

    private PartnerSignature() {
    }

    static boolean verify(String sharedSecret, byte[] body, String signatureHex) {
        if (signatureHex == null) {
            return false;
        }
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            md.update(sharedSecret.getBytes(StandardCharsets.UTF_8));
            md.update(body);
            byte[] expected = md.digest();
            return MessageDigest.isEqual(expected, HexFormat.of().parseHex(signatureHex));
        } catch (NoSuchAlgorithmException | IllegalArgumentException e) {
            return false;
        }
    }

    static String catalogEtag(byte[] json) {
        try {
            return "W/\"" + HexFormat.of().formatHex(MessageDigest.getInstance("SHA-1").digest(json)) + "\"";
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
