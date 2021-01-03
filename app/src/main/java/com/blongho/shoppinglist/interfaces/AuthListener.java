package com.blongho.shoppinglist.interfaces;

import com.google.firebase.auth.FirebaseUser;

/**
 * Created by Bernard Longho on 02,January,2021 blongho blongho02@gmail.com
 **/
public interface AuthListener {

  /***
   * A failure occured
   * @param error What is the error message
   */
  void onAuthFailure(final String error);

  /**
   * An authentication operation succeeded
   *
   * @param firebaseUser The current firebase use
   */
  void onAuthSuccess(final FirebaseUser firebaseUser);

  /**
   * An Operation is completed. Use this to update the UI of the operation
   *
   * @param what What happened
   */
  void onAuthCompleted(final String what);
}