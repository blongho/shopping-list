package com.blongho.shoppinglist.database.remote;

import android.content.Context;
import com.blongho.shoppinglist.interfaces.RemoteDatabaseListener;
import com.blongho.shoppinglist.model.Item;
import java.util.List;

/**
 * Created by Bernard Longho on 07,December,2020 blongho blongho02@gmail.com
 **/
public class RemoteItemRepository extends RemoteBase<Item> {

  private RemoteDatabaseListener<Item> listener;

  /**
   * Instantiates a new Remote base.
   *
   * @param context
   */
  public RemoteItemRepository(final Context context) {
    super("shoppinglists", context);
  }

  /**
   * Insert.
   *
   * @param item the t
   */
  @Override
  public void insert(final Item item) {
    database.child(item.getOwner()).child("items").push()
        .setValue(item)
        .addOnFailureListener(e -> listener.onFailure(e.getMessage())).addOnCompleteListener(
        task -> {
          if (task != null && listener != null) {
            if (task.isSuccessful()) {
              listener.onSuccess(item);
            } else if (task.isComplete()) {
              listener.onCompletion();
            } else if (task.isCanceled()) {
              listener.onFailure("Error inserting an item to the " + item.getShoppingList());
            }
          }
        });
  }

  /**
   * Update.
   *
   * @param item the t
   */
  @Override
  public void update(final Item item) {
    // todo figure out how to add items under a list
    database.child(item.getOwner()).child("items").push()
        .setValue(item)
        .addOnFailureListener(e -> listener.onFailure(e.getMessage())).addOnCompleteListener(
        task -> {
          if (listener != null) {
            if (task.isSuccessful()) {
              listener.onSuccess(item);
            } else if (task.isComplete()) {
              listener.onCompletion();
            } else if (task.isCanceled()) {
              listener.onFailure("Error inserting an item to the " + item.getShoppingList());
            }
          }
        });
  }

  /**
   * Delete.
   *
   * @param item the t
   */
  @Override
  public void delete(final Item item) {

  }

  /**
   * Get t.
   *
   * @param id the id
   * @return the t
   */
  @Override
  public Item get(final int id) {
    return null;
  }

  /**
   * Gets all data.
   *
   * @return the all data
   */
  @Override
  public List<Item> getAllData() {
    return null;
  }
}
