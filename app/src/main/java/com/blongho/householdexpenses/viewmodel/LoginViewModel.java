package com.blongho.householdexpenses.viewmodel;

import android.app.Activity;
import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.blongho.householdexpenses.data.AuthRepository;
import com.blongho.householdexpenses.model.User;
import com.blongho.householdexpenses.util.AppUtils;

public class LoginViewModel extends AndroidViewModel {

  private MutableLiveData<User> loggedInUser = new MutableLiveData<>();
  private AuthRepository authRepository;

  LoginViewModel(Application application) {
    super(application);
    this.authRepository = AuthRepository.getInstance();
   // loggedInUser.setValue(authRepository.getCurrentUser());
  }

  public void login(Activity activity, String email, String password) {
    authRepository.signInWithEmailAndPassWord(activity, email, password);
  }


  private boolean isEmailValid(String email) {
    return AppUtils.isValidEmail(email);
  }

  private boolean isPasswordValid(String password) {
    return AppUtils.isValidPassword(password);
  }

  public LiveData<User> getCurrentUser() {
    return loggedInUser;
  }

  public void setCurrentUser(final User user) {
    loggedInUser.setValue(user);
  }
}
