package com.blongho.householdexpenses.data;

import android.app.Activity;
import android.util.Log;
import androidx.annotation.NonNull;
import com.blongho.householdexpenses.model.User;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/**
 * Class that requests authentication and user information from the remote data source and maintains
 * an in-memory cache of login status and user credentials information.
 */
public class AuthRepository {

  private static final String TAG = "AuthRepository";
  private FirebaseAuth firebaseAuth;
  private User user = null;
  private AuthRepositoryListener listener;

  private AuthRepository() {
    firebaseAuth = FirebaseAuth.getInstance();
  }

  private static volatile AuthRepository instance;


  public static AuthRepository getInstance() {
    if (instance == null) {
      instance = new AuthRepository();
    }
    return instance;
  }

  public boolean isLoggedIn() {
    return user == null;
  }

  public User getCurrentUser() {
    final FirebaseUser firebaseUser = firebaseAuth.getCurrentUser();
    if (firebaseUser != null) {
      user = new User(firebaseUser.getDisplayName(), firebaseUser.getEmail());
      if (firebaseUser.getPhoneNumber() != null) {
        user.setPhoneNumber(firebaseUser.getPhoneNumber());
      }
      if (firebaseUser.getPhotoUrl() != null) {
        user.setImageUrl(firebaseUser.getPhotoUrl().toString());
      }
      return user;
    }
    return null;
  }

  public void logout() {
    user = null;
    firebaseAuth.signOut();
  }

  private void setLoggedInUser(final User user) {
    this.user = user;
  }

  /**
   * Sign in a user with email and password. <br> validate the values first
   *
   * @param email the email
   * @param password the password
   */
  public void signInWithEmailAndPassWord(Activity activity, final String email,
      final String password) {
    firebaseAuth.createUserWithEmailAndPassword(email, password)
        .addOnCompleteListener(activity, new OnCompleteListener<AuthResult>() {
          @Override
          public void onComplete(@NonNull Task<AuthResult> task) {
            if (task.isSuccessful()) {
              // Sign in success, update UI with the signed-in user's information
              Log.d(TAG, "createUserWithEmail:success");
              FirebaseUser user = firebaseAuth.getCurrentUser();
              //listener.onSuccess(getUserFromFirebaseUser(user));
            } else {
              // If sign in fails, display a message to the user.
              Log.w(TAG, "createUserWithEmail:failure", task.getException());

              //listener.onFailure("Authentication falied");
            }

            // ...
          }
        })
        .addOnFailureListener(activity, new OnFailureListener() {
          @Override
          public void onFailure(@NonNull final Exception e) {
            listener.onFailure(e.getMessage());
          }
        });

  }

  public interface AuthRepositoryListener {

    void onSuccess(final User user);

    void onFailure(final String failure);
  }

  private User getUserFromFirebaseUser(final FirebaseUser firebaseUser) {
    if (firebaseUser != null) {
      User user = new User(firebaseUser.getDisplayName(), firebaseUser.getEmail());
      if (firebaseUser.getPhoneNumber() != null) {
        user.setPhoneNumber(firebaseUser.getPhoneNumber());
      }
      if (firebaseUser.getPhotoUrl() != null) {
        user.setImageUrl(firebaseUser.getPhotoUrl().toString());
      }
      return user;
    }
    return null;
  }
}
