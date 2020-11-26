package com.blongho.shoppinglist.database.remote;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.blongho.shoppinglist.model.ShoppingList;
import com.blongho.shoppinglist.util.AppLogger;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import java.util.List;


public class RemoteShoppingListRepository extends RemoteBase<ShoppingList> {

  private static final String TAG = RemoteShoppingListRepository.class.getSimpleName()
      .toUpperCase();

  public RemoteShoppingListRepository() {
    super("shoppinglists");
  }

  /**
   * Insert.
   *
   * @param shoppingList the t
   */
  @Override
  public void insert(ShoppingList shoppingList) {
    AppLogger.info(TAG, "Inserting into remote repository " + shoppingList.getName());
    handlerThread.post(() -> {
      AppLogger.info(TAG, "Inside the handler thread");
      database.push().child(shoppingList.getName())
          .addChildEventListener(
              new ChildEventListener() {
                @Override
                public void onChildAdded(@NonNull DataSnapshot snapshot,
                    @Nullable String previousChildName) {
                  AppLogger.info(TAG, "A child added, previous child is " + previousChildName);
                  listener.onSuccess(snapshot.getValue(ShoppingList.class));
                }

                @Override
                public void onChildChanged(@NonNull DataSnapshot snapshot,
                    @Nullable String previousChildName) {
                  AppLogger.info(TAG, "onChildChanged " + previousChildName);

                }

                @Override
                public void onChildRemoved(@NonNull DataSnapshot snapshot) {
                  AppLogger.info(TAG, "onChildRemoved ");

                }

                @Override
                public void onChildMoved(@NonNull DataSnapshot snapshot,
                    @Nullable String previousChildName) {
                  AppLogger.info(TAG, "A  onChildMoved, previous child is " + previousChildName);

                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                  AppLogger.info(TAG, "onCancelled " + error.getMessage());
                  listener.onFailure(error.getMessage());

                }
              }
          );
    });

  }

  /**
   * Update.
   *
   * @param shoppingList the t
   */
  @Override
  public void update(ShoppingList shoppingList) {

  }

  /**
   * Delete.
   *
   * @param shoppingList the t
   */
  @Override
  public void delete(ShoppingList shoppingList) {
    handlerThread.post(() -> {
      database.child(shoppingList.getName()).removeValue((error, ref) -> {
        switch (error.getCode()) {
          case DatabaseError.NETWORK_ERROR:
            listener.onFailure("Network error");
            break;
          case DatabaseError.UNKNOWN_ERROR:
            listener.onFailure("Unknown error");
            break;
          case DatabaseError.WRITE_CANCELED:
            listener.onFailure("You cannot write from this repository");
            break;
          default:
            listener.onFailure(error.getMessage());
            break;

        }
      });
    });
  }

  /**
   * Get t.
   *
   * @param id the id
   * @return the t
   */
  @Override
  protected ShoppingList get(int id) {
    return null;
  }

  /**
   * Gets all data.
   *
   * @return the all data
   */
  @Override
  protected List<ShoppingList> getAllData() {
    return null;
  }
}
