package com.blongho.shoppinglist.viewmodel;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;

/**
 * Created by Bernard Longho on 13,December,2020 blongho blongho02@gmail.com
 **/
public class AuthViewModel extends AndroidViewModel {

  public AuthViewModel(Application application) {
    super(application);
  }

  void signUpWithEmailAndPassword(final String email, final String password){
    // todo implenment
    throw  new IllegalStateException(getClass().getSimpleName() + " does not have an implementation of this");

  }


  void signInWithEmailAndPassword(final String email, final String password){
    // todo implement
    throw  new IllegalStateException(getClass().getSimpleName() + " does not have an implementation of this");
  }

  void signInWithGoogle(){

  }


  void signUpWithGoogle(){

  }

  void signInWithFacebook(){

  }

  void signInWithTwitter(){

  }



}
