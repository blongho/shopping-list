package com.blongho.shoppinglist.ui.login;

import android.util.Patterns;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.blongho.shoppinglist.R;
import com.blongho.shoppinglist.data.RemoteAuthRepository;
import com.blongho.shoppinglist.model.User;

public class LoginViewModel extends ViewModel {

  private MutableLiveData<LoginFormState> loginFormState = new MutableLiveData<>();
  private MutableLiveData<User> loginResult = new MutableLiveData<>();
  private RemoteAuthRepository remoteAuthRepository;

  LoginViewModel(RemoteAuthRepository remoteAuthRepository) {
    this.remoteAuthRepository = remoteAuthRepository;
  }

  LiveData<LoginFormState> getLoginFormState() {
    return loginFormState;
  }

  LiveData<User> getLoginResult() {
    return loginResult;
  }

  public void loginWithEmailAndPassword(final String email, final String password){
    // can be launched in a separate asynchronous job
    User result = remoteAuthRepository.loginWithEmailAndPassword(email, password);
    loginResult.setValue(result);
  }
 /* public void login(String username, String password) {
    // can be launched in a separate asynchronous job
    Result<User> result = remoteAuthRepository.login(username, password);

    if (result instanceof Result.Success) {
      LoggedInUser data = ((Result.Success<LoggedInUser>) result).getData();
      loginResult.setValue(new LoginResult(new LoggedInUserView(data.getDisplayName())));
    } else {
      loginResult.setValue(new LoginResult(R.string.login_failed));
    }
  }*/

  public void loginDataChanged(String username, String password) {
    if (!isUserNameValid(username)) {
      loginFormState.setValue(new LoginFormState(R.string.invalid_email, null));
    } else if (!isPasswordValid(password)) {
      loginFormState.setValue(new LoginFormState(null, R.string.invalid_password));
    } else {
      loginFormState.setValue(new LoginFormState(true));
    }
  }

  // A placeholder username validation check
  private boolean isUserNameValid(String username) {
    if (username == null) {
      return false;
    }
    if (username.contains("@")) {
      return Patterns.EMAIL_ADDRESS.matcher(username).matches();
    } else {
      return !username.trim().isEmpty();
    }
  }

  // A placeholder password validation check
  private boolean isPasswordValid(String password) {
    return password != null && password.trim().length() > 5;
  }
}