package com.blongho.shoppinglist.interfaces;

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
  void onSuccess(final Object t);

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
