package com.acme.stock.finance;

import java.security.GeneralSecurityException;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import javax.crypto.spec.IvParameterSpec;

public class CostFileCrypto {

    private final SecretKey aesKey;
    private final byte[] legacyKeyMaterial;

    public CostFileCrypto(SecretKey aesKey, byte[] legacyKeyMaterial) {
        this.aesKey = aesKey;
        this.legacyKeyMaterial = legacyKeyMaterial.clone();
    }

    public byte[] encrypt(byte[] csv) throws GeneralSecurityException {
        Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, aesKey);
        return cipher.doFinal(csv);
    }

    public byte[] encryptForLegacyBranch(byte[] csv, byte[] iv) throws GeneralSecurityException {
        SecretKey desKey = SecretKeyFactory.getInstance("DES").generateSecret(new DESKeySpec(legacyKeyMaterial));
        Cipher legacy = Cipher.getInstance("DES/CBC/PKCS5Padding");
        legacy.init(Cipher.ENCRYPT_MODE, desKey, new IvParameterSpec(iv));
        return legacy.doFinal(csv);
    }
}
