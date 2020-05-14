package com.blongho.shoppinglist.viewmodel;

import android.app.Application;
import androidx.annotation.Nullable;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.blongho.shoppinglist.database.remote.RemoteUserRepository;
import com.blongho.shoppinglist.model.User;
import com.google.firebase.auth.FirebaseUser;

public class AuthViewModel extends AndroidViewModel {

  private static final String TAG = "AuthViewModel";
  private MutableLiveData<User> loggedInUser = new MutableLiveData<>();

  private final RemoteUserRepository repository;

  AuthViewModel(Application application) {
    super(application);
    repository = new RemoteUserRepository(application);
  }

  public void login(String email, String password) {
    repository.signInWithEmailAndPassWord(email, password, null);
  }

  public LiveData<User> getCurrentUser() {
    return loggedInUser;
  }

  public void setCurrentUser(final User user) {
    loggedInUser.setValue(user);
  }

  public void sendVerificationEmail(final String email) {
  }

  void signOut() {
    repository.logOut();
  }

  private void signInWithEmailAndPassWord(final String email, final String password) {
    repository.signInWithEmailAndPassWord(email, password, null);
  }

  public LiveData<Boolean> loginSuccessListener() {
    return repository.getLoginSuccess();
  }

  /**
   * Client wants to update their email
   *
   * @param email The new email address
   * <p>The validity of the email should be checked by the developer</p>
   */
  public void updateEmail(final String email) {
    repository.updateEmail(email);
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

  public LiveData<Boolean> EmailUpdateListener() {
    return repository.getEmailUpdateListener();
  }

  public void updatePassWord(final String newPassword) {
    repository.updatePassword(newPassword);
  }

  public LiveData<Boolean> PassWordUpdateListener() {
    return repository.getPassWordUpdateListener();
  }
}
