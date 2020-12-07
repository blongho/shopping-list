package com.blongho.shoppinglist.database.remote;

import com.blongho.shoppinglist.model.User;
import com.google.firebase.auth.FirebaseAuth;
import java.util.List;

public class RemoteUserRepository extends RemoteBase<User> {

  /**
   * Instantiates a new Remote base.
   */
  private final FirebaseAuth firebaseAuth;

  public RemoteUserRepository() {
    super("users");
    firebaseAuth = FirebaseAuth.getInstance();
  }

  public void login(final User user) {
    handlerThread.post(() -> {
      final String id = database.push().getKey();
      if (!user.getEmail().isEmpty() && !user.getPassword().isEmpty()) {

        firebaseAuth.signInWithEmailAndPassword(user.getEmail(), user.getPassword())
            .addOnCanceledListener(executor, () -> {
              listener.onFailure("Adding user was not possible");
            })
            .addOnCompleteListener(task -> {
              if (task.isSuccessful()) {
                listener.onSuccess("Adding a new user was successful");
              } else if (task.isCanceled()) {
                listener.onFailure("Adding user was cancelled");
              }
            })
            .addOnFailureListener(executor, e -> {
              listener.onFailure(e.getMessage());
            })
            .addOnSuccessListener(executor, aVoid -> {
              listener.onSuccess(aVoid);
            });
      }
    });

  }

  /**
   * Insert.
   *
   * @param user the t
   */
  @Override
  protected void insert(User user) {

  }

  /**
   * Update.
   *
   * @param user the t
   */
  @Override
  protected void update(User user) {

  }

  /**
   * Delete.
   *
   * @param user the t
   */
  @Override
  protected void delete(User user) {

  }

  /**
   * Get t.
   *
   * @param id the id
   * @return the t
   */
  @Override
  protected User get(int id) {
    return null;
  }

  /**
   * Gets all data.
   *
   * @return the all data
   */
  @Override
  protected List<User> getAllData() {
    return null;
  }
}
