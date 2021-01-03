package com.blongho.shoppinglist.database.remote;

import android.content.Context;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.blongho.shoppinglist.EntryPoint;
import com.blongho.shoppinglist.R;
import com.blongho.shoppinglist.interfaces.AuthListener;
import com.blongho.shoppinglist.model.User;
import com.blongho.shoppinglist.util.AppLogger;
import com.blongho.shoppinglist.util.Constants;
import com.blongho.shoppinglist.util.Utils;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

/**
 * Class that requests authentication and user information from the remote data source and maintains
 * an in-memory cache of login status and user credentials information.
 */
public class RemoteAuthRepository {

  private static final String TAG = "RemoteAuthRepository";
  private final MutableLiveData<User> currentUser = new MutableLiveData<>();
  private final FirebaseAuth auth;
  private final DatabaseReference database;
  private AuthListener listener;
  // If user credentials will be cached in local storage, it is recommended it be encrypted
  // @see https://developer.android.com/training/articles/keystore
  private User user = null;
  private final Context context;
  private final Handler handler;

  // private constructor : singleton access
  public RemoteAuthRepository(final Context context) {
    this.context = context;
    auth = FirebaseAuth.getInstance();
    database = FirebaseDatabase.getInstance().getReference(Constants.NODE_USERS);
    final HandlerThread thread = new HandlerThread(TAG);
    thread.start();
    handler = new Handler(thread.getLooper());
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

            user[0] = null;
          }
        });
    return Utils.getUserFromFirebaseUser(user[0]);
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

            user[0] = null;
          }
        });
    return Utils.getUserFromFirebaseUser(user[0]);
  }

  public LiveData<User> getCurrentUser() {
    FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
    currentUser.setValue(Utils.getUserFromFirebaseUser(user));
    return currentUser;
  }

  public void sendVerificationEmail() {
    EntryPoint.AppExecutor.submit(() -> {
      FirebaseAuth auth = FirebaseAuth.getInstance();
      FirebaseUser user = auth.getCurrentUser();

      user.sendEmailVerification()
          .addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
              new Handler(Looper.getMainLooper())
                  .post(() -> listener.onAuthCompleted("Email sent"));
            }
          });
    });
  }

  public void setListener(final AuthListener listener) {
    this.listener = listener;
  }

  /**
   * Insert a user into the users node in the remote database.
   *
   * @param user the user to add
   */
  public void insert(final User user) {
    EntryPoint.AppExecutor.submit(() -> database.child(user.getUid()).setValue(user));
  }

  public void updateEmail(final String email) {
    EntryPoint.AppExecutor.submit(() -> {
      FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
      database.child(user.getUid()).child("email").setValue(email).addOnCompleteListener(
          task -> {
            if (task.isSuccessful()) {
              handler
                  .post(() -> listener.onAuthCompleted(context.getString(R.string.email_updated)));
            } else if (task.isCanceled()) {
              handler
                  .post(() -> listener.onAuthFailure(context.getString(R.string.error_unexpected)));
            }
          }
      );
      user.updateEmail(email).addOnCompleteListener(
          task -> handler.post(() ->
              listener.onAuthCompleted(context.getString(R.string.email_updated))));

    });

  }

  public void updatePassword(final String password) {
    EntryPoint.AppExecutor.submit(() -> {
      FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
      user.updatePassword(password)
          .addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
              handler.post(
                  () -> listener.onAuthCompleted(context.getString(R.string.password_updated)));
              AppLogger.info(TAG, context.getString(R.string.password_updated));
            } else if (task.isCanceled()) {
              handler
                  .post(() -> listener.onAuthFailure(context.getString(R.string.error_unexpected)));
              AppLogger.error(TAG, context.getString(R.string.error_unexpected));
            }
          });
    });

  }

  public void delete() {
    new MaterialAlertDialogBuilder(context)
        .setTitle(context.getString(R.string.confirm))
        .setMessage(context.getString(R.string.unrevokable_action_warning))
        .setPositiveButton(android.R.string.ok, (dialog, which) -> {
          FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

          user.delete()
              .addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                  AppLogger.info(TAG, "User account deleted.");
                  dialog.dismiss();
                }
              });
        })
        .setNegativeButton(android.R.string.cancel, (dialog, which) -> dialog.dismiss())
        .create()
        .show();
  }

  public void update(final User user) {
    EntryPoint.AppExecutor.submit(() -> {
      database.child(user.getUid()).updateChildren(user.toHashMap());
      updateEmail(user.getEmail());
      updatePassword(user.getPassword());
    });
  }
}