package com.blongho.shoppinglist.database.remote;

import android.content.Context;
import android.net.Uri;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import androidx.annotation.NonNull;
import com.blongho.shoppinglist.R;
import com.blongho.shoppinglist.model.User;
import com.blongho.shoppinglist.util.AppLogger;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthEmailException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseUser;
import es.dmoral.toasty.Toasty;
import java.lang.ref.WeakReference;

/**
 * Class that requests authentication and user information from the remote data source and maintains
 * an in-memory cache of login status and user credentials information.
 */
public class RemoteAuthRepository {

  private static final String TAG = "RemoteAuthRepository";
  private static RemoteAuthRepository instance = null;
  private WeakReference<Context> context;
  private FirebaseAuth auth;
  // If user credentials will be cached in local storage, it is recommended it be encrypted
  // @see https://developer.android.com/training/articles/keystore
  private User user = null;

  // private constructor : singleton access
  private RemoteAuthRepository() {
  }

  public void init(final Context applicationContext) {
    if (context == null) {
      context = new WeakReference<>(applicationContext.getApplicationContext());
    }
    auth = FirebaseAuth.getInstance();
  }

  public static RemoteAuthRepository getInstance() {
    if (instance == null) {
      instance = new RemoteAuthRepository();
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

  public FirebaseUser getCurrentFireBaseUser() {
    return auth.getCurrentUser();
  }

  private void setLoggedInUser(User user) {
    this.user = user;
    // If user credentials will be cached in local storage, it is recommended it be encrypted
    // @see https://developer.android.com/training/articles/keystore
  }

  public User singUpWithEmailAndPassword(final String email, final String password,
      final ProgressBar loading) {
    final FirebaseUser[] user = {null};
    loading.setVisibility(View.VISIBLE);
    auth.createUserWithEmailAndPassword(email, password)
        .addOnCompleteListener(task -> {
          loading.setVisibility(View.GONE);
          if (task.isSuccessful()) {
            // Sign in success, update UI with the signed-in user's information
            user[0] = auth.getCurrentUser();
            AppLogger.info(TAG, "createUserWithEmail:success " + user[0].getEmail());
          } else {
            // If sign in fails, display a message to the user.
            AppLogger.warn(TAG, "createUserWithEmail:failure" + task.getException().getMessage());

            user[0] = null;
          }
        })
        .addOnFailureListener(e -> {
          if (e instanceof FirebaseAuthUserCollisionException) {
            Toasty.info(context.get(), "A user with those credentials already exists")
                .show();
          }
        });
    return userFromFirebaseUser(user[0]);
  }

  public static User userFromFirebaseUser(final FirebaseUser firebaseUser) {
    User user = null;
    if (firebaseUser != null) {
      // Name, email address, and profile photo Url
      final String name = firebaseUser.getDisplayName();
      final String email = firebaseUser.getEmail();
      final Uri photoUrl = firebaseUser.getPhotoUrl();

      // Check if user's email is verified
      // boolean emailVerified = firebaseUser.isEmailVerified();

      // The user's ID, unique to the Firebase project. Do NOT use this value to
      // authenticate with your backend server, if you have one. Use
      // FirebaseUser.getIdToken() instead.
      // String uid = firebaseUser.getUid();
      user = new User(name, email);
      user.setName(name);
      if (photoUrl != null) {
        user.setImageUrl(photoUrl.getPath().toLowerCase());
      }
    }
    return user;
  }

  public User loginWithEmailAndPassword(final String email, final String password,
      final ProgressBar loading) {
    loading.setVisibility(View.VISIBLE);
    final FirebaseUser[] user = {null};
    auth.signInWithEmailAndPassword(email, password)
        .addOnCompleteListener(task -> {
          loading.setVisibility(View.GONE);
          if (task.isSuccessful()) {
            // Sign in success, update UI with the signed-in user's information
            Log.d(TAG, "signInWithEmail:success");
            user[0] = auth.getCurrentUser();
            Toasty.info(context.get(), "Sign in successful")
                .show();
          } else {
            // If sign in fails, display a message to the user.
            AppLogger.warn(TAG, "createUserWithEmail:failure" + task.getException().getMessage());
            Toasty.info(context.get(), context.get().getString(R.string.error_sign_in_cancelled))
                .show();
            user[0] = null;
          }

        }).addOnFailureListener(new OnFailureListener() {
      @Override
      public void onFailure(@NonNull final Exception e) {
        if (e instanceof FirebaseAuthEmailException) {

        }
      }
    });
    return userFromFirebaseUser(user[0]);
  }
}