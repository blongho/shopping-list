package com.blongho.shoppinglist.keymanager;

import android.util.Base64;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

public class EncryptionHelper {
    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final int GCM_IV_LENGTH = 12;

    /**
     * Encrypt the token
     * @param key the secrete key
     * @param token the api token
     * @return the encrypted key
     * @throws Exception an exception
     */
    public static String encrypt(final SecretKey key, final String token) throws Exception {
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);

        // Generate a random IV
        byte[] iv = new byte[GCM_IV_LENGTH];
        new SecureRandom().nextBytes(iv);
        GCMParameterSpec spec = new GCMParameterSpec(128, iv);

        // Encrypt the token
        cipher.init(Cipher.ENCRYPT_MODE, key, spec);
        byte[] encrypted = cipher.doFinal(token.getBytes(StandardCharsets.UTF_8));

        // Concatenate IV and encrypted token, then encode to Base64
        byte[] encryptedWithIv = new byte[iv.length + encrypted.length];
        System.arraycopy(iv, 0, encryptedWithIv, 0, iv.length);
        System.arraycopy(encrypted, 0, encryptedWithIv, iv.length, encrypted.length);

        return Base64.encodeToString(encryptedWithIv, Base64.DEFAULT);
    }

    /**
     * Decrypt the token
     * @param key the secrete key
     * @param encryptedData the encrypted account
     * @return the decrypted key
     * @throws Exception the exception thrown
     */
    public static String decrypt(final SecretKey key, final String encryptedData) throws Exception {
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);

        byte[] encryptedWithIv = Base64.decode(encryptedData, Base64.DEFAULT);

        // Extract the IV from the first part of the data
        byte[] iv = new byte[GCM_IV_LENGTH];
        System.arraycopy(encryptedWithIv, 0, iv, 0, iv.length);
        GCMParameterSpec spec = new GCMParameterSpec(128, iv);

        // Extract the encrypted token
        byte[] encrypted = new byte[encryptedWithIv.length - GCM_IV_LENGTH];
        System.arraycopy(encryptedWithIv, GCM_IV_LENGTH, encrypted, 0, encrypted.length);

        // Decrypt the token
        cipher.init(Cipher.DECRYPT_MODE, key, spec);
        byte[] decrypted = cipher.doFinal(encrypted);

        return new String(decrypted, StandardCharsets.UTF_8);
    }
}
