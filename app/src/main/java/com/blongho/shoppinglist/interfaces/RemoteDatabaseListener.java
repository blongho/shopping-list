package com.blongho.shoppinglist.interfaces;

import androidx.annotation.Nullable;

/**
 * The interface Remote database listener.
 *
 * @param <T> the type parameter
 */
public interface RemoteDatabaseListener<T> {

  /**
   * On success.
   *
   * @param message the success message
   */
  void onSuccess(@Nullable final String message);

  /**
   * On failure.
   *
   * @param error the error
   */
  void onFailure(final String error);

  /**
   * The operation completed
   *
   * @param actionCompleted the feedback message for the action
   */
  void onCompletion(final String actionCompleted);
}
