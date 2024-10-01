package com.blongho.shoppinglist.keymanager;

import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;

import java.security.KeyStore;
import java.security.SecureRandom;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;


public final class KeyStoreManager {
    private static final String KEY_ALIAS = "NId0d9PfbHlhIGfOVyh2HIQ0TIZ11hsq";

    // Create a secret key and store it in the Android Keystore
    public void createKey() throws Exception {
        KeyGenerator keyGenerator = KeyGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");

        keyGenerator.init(
                new KeyGenParameterSpec.Builder(KEY_ALIAS,
                        KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                        .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                        .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                        .build());

        keyGenerator.generateKey();
    }

    // Retrieve the secret key from the Keystore
    public static SecretKey getSecretKey() throws Exception {
        KeyStore keyStore = KeyStore.getInstance("AndroidKeyStore");
        keyStore.load(null);
        return ((KeyStore.SecretKeyEntry) keyStore.getEntry(KEY_ALIAS, null)).getSecretKey();
    }


    // Generate a random string for KEY_ALIAS
    public static String generateKeyAlias() {
        final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        final int ALIAS_LENGTH = 32; // You can adjust the length as needed

        final SecureRandom random = new SecureRandom();
        final StringBuilder alias = new StringBuilder(ALIAS_LENGTH);

        for (int i = 0; i < ALIAS_LENGTH; i++) {
            alias.append(CHARACTERS.charAt(random.nextInt(CHARACTERS.length())));
        }

        return alias.toString();
    }
}
