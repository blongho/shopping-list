package com.blongho.shoppinglist.database.remote;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.AsyncTask;
import android.os.Handler;
import android.os.Looper;
import android.widget.ProgressBar;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.blongho.shoppinglist.model.User;
import com.blongho.shoppinglist.util.AppLogger;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/*
 * @see https://github.com/firebase/snippets-android/blob/7dcc5793545bc0db4bc518341a0a6b28b52698d4/auth/app/src/main/java/com/google/firebase/quickstart/auth/MainActivity.java#L500-L500
 */
public class RemoteUserRepository {

  private static final String TAG = "UserRepository";
  private FirebaseAuth firebaseAuth;
  private FirebaseUser firebaseUser;
  private final MutableLiveData<User> mutableLiveData = new MutableLiveData<>();
  private final MutableLiveData<Boolean> loginSuccessListener = new MutableLiveData<>();
  private final MutableLiveData<Boolean> emailUpdateSuccessListener = new MutableLiveData<>();
  private final MutableLiveData<Boolean> passwordUpdateListener = new MutableLiveData<>();
  private Context context;

  public RemoteUserRepository(Application application) {
    context = application.getApplicationContext();

  }

  private User getUserFromFirebaseUser(@Nullable final FirebaseUser user) {
    if (user == null) {
      return null;
    } else {
      final String email = user.getEmail() != null ? user.getEmail() : "";
      final String displayName = user.getDisplayName() != null ? user.getDisplayName() : "";
      final String phoneNumber = user.getPhoneNumber() != null ? user.getPhoneNumber() : "";
      final String photoUrl = user.getPhotoUrl() != null ? user.getPhotoUrl().toString() : "";
      return new User(displayName, email, phoneNumber, photoUrl);
    }
  }

  public LiveData<User> getCurrentUser() {
    return mutableLiveData;
  }

  public LiveData<Boolean> getLoginSuccess() {
    return loginSuccessListener;
  }

  public void setCurrentUser(@Nullable final User user) {
    mutableLiveData.setValue(user);
  }

  public void setCurrentUserFromFirebase(@Nullable final FirebaseUser firebaseUser) {
    mutableLiveData.setValue(getUserFromFirebaseUser(firebaseUser));
  }

  public void logOut() {
    new Handler(Looper.getMainLooper()).post(() -> {
      FirebaseAuth.getInstance().signOut();
      firebaseUser = null;
      setCurrentUserFromFirebase(firebaseUser);
    });

  }

  /**
   * Sign in with username and password. <br> There should be check if email and password are valid
   * before calling this method
   */
  public void signInWithEmailAndPassWord(final String email, final String password,
      @Nullable final ProgressBar progressBar) {
      FirebaseAuth.getInstance().signInWithEmailAndPassword(email, password)
          .addOnCompleteListener( new OnCompleteListener<AuthResult>() {
            @Override
            public void onComplete(@NonNull final Task<AuthResult> task) {
              if (task.isSuccessful()) {
                // sign in success -> where to
                FirebaseUser firebaseUser =  FirebaseAuth.getInstance().getCurrentUser();
                setCurrentUserFromFirebase(firebaseUser);
                loginSuccessListener.setValue(true);
              } else {
                // sign in failed
                setCurrentUserFromFirebase(null);
                loginSuccessListener.setValue(false);
              }
            }

          });

  }

  /**
   * Update the user email
   * <p>Client must check that the email is valid before calling this method</p>
   *
   * @param email The new email
   */
  public void updateEmail(final String email) {
    new Handler(Looper.getMainLooper()).post(() -> {
      FirebaseUser firebaseUser =  FirebaseAuth.getInstance().getCurrentUser();
      if (firebaseUser != null) {
        firebaseUser.updateEmail(email)
            .addOnCompleteListener(new OnCompleteListener<Void>() {
              @Override
              public void onComplete(@NonNull Task<Void> task) {
                if (task.isSuccessful()) {
                  AppLogger.debug(TAG, "User email address updated.");
                  emailUpdateSuccessListener.setValue(true);
                } else {
                  emailUpdateSuccessListener.setValue(false);
                }
              }
            });
      }
    });

  }

  public LiveData<Boolean> getEmailUpdateListener() {
    return emailUpdateSuccessListener;
  }

  public void updatePassword(final String newPassword) {
    new Handler(Looper.getMainLooper()).post(() -> {
      FirebaseUser firebaseUser =  FirebaseAuth.getInstance().getCurrentUser();
      if (firebaseUser != null) {
        firebaseUser.updatePassword(newPassword)
            .addOnCompleteListener(new OnCompleteListener<Void>() {
              @Override
              public void onComplete(@NonNull Task<Void> task) {
                if (task.isSuccessful()) {
                  AppLogger.debug(TAG, "User password updated.");
                  passwordUpdateListener.setValue(true);
                } else {
                  passwordUpdateListener.setValue(false);
                }
              }
            });
      }
    });

  }

  public LiveData<Boolean> getPassWordUpdateListener() {
    return passwordUpdateListener;
  }

}
