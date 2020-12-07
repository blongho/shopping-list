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
   * @param t the t
   */
  void onSuccess(@Nullable final T t);

  /**
   * On failure.
   *
   * @param error the error
   */
  void onFailure(final String error);

  /**
   * On completion.
   */
  void onCompletion();
}
