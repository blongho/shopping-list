package com.blongho.shoppinglist.data;

import android.content.Context;
import android.widget.ProgressBar;

import com.blongho.shoppinglist.R;
import com.blongho.shoppinglist.model.User;
import com.blongho.shoppinglist.util.AppLogger;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import es.dmoral.toasty.Toasty;

/**
 * Class that requests authentication and user information from the remote data source and maintains an in-memory cache
 * of login status and user credentials information.
 */
public class RemoteAuthRepository {

    private static final String TAG = "RemoteAuthRepository";
    private static volatile RemoteAuthRepository instance;
    final ProgressBar loading;
    private final Context ctx;
    private final FirebaseAuth auth;
    // If user credentials will be cached in local storage, it is recommended it be encrypted
    // @see https://developer.android.com/training/articles/keystore
    private User user = null;

    // private constructor : singleton access
    private RemoteAuthRepository(final Context ctx, final ProgressBar loading) {
        this.ctx = ctx;
        this.loading = loading;
        auth = FirebaseAuth.getInstance();
    }

    public static RemoteAuthRepository getInstance(final Context context, final ProgressBar loading) {
        if (instance == null) {
            instance = new RemoteAuthRepository(context, loading);
        }
        return instance;
    }

    public boolean isLoggedIn() {
        return user != null;
    }

    public void logout() {
        user = null;
        auth.signOut();
    }

    private void setLoggedInUser(User user) {
        this.user = user;
        // If user credentials will be cached in local storage, it is recommended it be encrypted
        // @see https://developer.android.com/training/articles/keystore
    }

    public User singUpWithEmailAndPassword(final String email, final String password) {
        final FirebaseUser[] user = {null};
        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        // Sign in success, update UI with the signed-in user's information
                        user[0] = auth.getCurrentUser();
                        AppLogger.info(TAG, "createUserWithEmail:success " + user[0].getEmail());
                    } else {
                        // If sign in fails, display a message to the user.
                        AppLogger.warn(TAG, "createUserWithEmail:failure" + task.getException().getMessage());
                        Toasty.info(ctx, ctx.getString(R.string.error_sign_in_cancelled)).show();
                        user[0] = null;
                    }
                });
        return userFromFirebaseUser(user[0]);
    }

    public User loginWithEmailAndPassword(final String email, final String password) {
        final FirebaseUser[] user = {null};
        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        // Sign in success, update UI with the signed-in user's information
                        user[0] = auth.getCurrentUser();
                        AppLogger.info(TAG, "createUserWithEmail:success " + user[0].getEmail());
                    } else {
                        // If sign in fails, display a message to the user.
                        AppLogger.warn(TAG, "createUserWithEmail:failure" + task.getException().getMessage());
                        Toasty.info(ctx, ctx.getString(R.string.error_sign_in_cancelled)).show();
                        user[0] = null;
                    }
                });
        return userFromFirebaseUser(user[0]);
    }

    private User userFromFirebaseUser(final FirebaseUser fbUser) {
        if (fbUser == null) {
            return null;
        }
        User user = new User();
        if (!fbUser.getEmail().isEmpty()) {
            user.setEmail(fbUser.getEmail());
        }
        if (!fbUser.getDisplayName().isEmpty()) {
            user.setName(fbUser.getDisplayName());
        }
        return user;
    }
}