package com.blongho.shoppinglist.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.blongho.shoppinglist.database.remote.RemoteAuthRepository;
import com.blongho.shoppinglist.interfaces.AuthListener;
import com.blongho.shoppinglist.model.User;

/**
 * Created by Bernard Longho on 02,January,2021 blongho blongho02@gmail.com
 **/

public class RemoteUserViewModel extends AndroidViewModel {

  private final RemoteAuthRepository repository;
  private final MutableLiveData<User> currentUser = new MutableLiveData<>();

  public RemoteUserViewModel(@NonNull final Application application) {
    super(application);
    repository = new RemoteAuthRepository(application);

  }

  public void insert(final User user) {
    repository.insert(user);
  }

  public void updateEmail(final String email) {
    repository.updateEmail(email);
  }

  public void updatePassword(final String password) {
    repository.updatePassword(password);
  }

  public void setAuthListener(final AuthListener listener) {
    repository.setListener(listener);
  }

  public LiveData<User> getCurrentUser() {
    return repository.getCurrentUser();
  }

  public void setCurrentUser(final User user) {
    currentUser.setValue(user);
  }

  public void update(final User user){
    repository.update(user);
  }
}
