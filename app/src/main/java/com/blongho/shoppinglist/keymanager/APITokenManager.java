package com.blongho.shoppinglist.keymanager;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKeys;

import com.blongho.shoppinglist.util.AppLogger;

import java.io.IOException;
import java.security.GeneralSecurityException;

public class APITokenManager {
    private static final String TAG = "APITokenManager";
    private static final String PREFS_NAME = "secure_prefs";
    private static final String TOKEN_KEY = "auth_token";
    private SharedPreferences sharedPreferences;

    public APITokenManager(Context context) {
        try {
            // Create or retrieve the master key for encryption
            String masterKeyAlias = MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC);

            // Initialize EncryptedSharedPreferences
            sharedPreferences = EncryptedSharedPreferences.create(
                    PREFS_NAME,
                    masterKeyAlias,
                    context,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            );
        } catch (GeneralSecurityException | IOException e) {
            e.printStackTrace();
            AppLogger.error(TAG, e.getMessage());
        }
    }

    // Save the token securely
    public void saveToken(final String token) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(TOKEN_KEY, token); // The token will be encrypted automatically
        editor.apply();
    }

    // Retrieve the token securely
    public String getToken() {
        return sharedPreferences.getString(TOKEN_KEY, null);
    }

    // Clear the token (for logout)
    public void clearToken() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.remove(TOKEN_KEY);
        editor.apply();
    }
}
