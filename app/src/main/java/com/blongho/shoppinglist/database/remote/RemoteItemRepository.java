package com.blongho.shoppinglist.database.remote;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.annimon.stream.Stream;
import com.blongho.shoppinglist.EntryPoint;
import com.blongho.shoppinglist.R;
import com.blongho.shoppinglist.interfaces.RemoteDatabaseListener;
import com.blongho.shoppinglist.model.Item;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import es.dmoral.toasty.Toasty;
import java.util.ArrayList;
import java.util.List;

/**
 * Created by Bernard Longho on 07,December,2020 blongho blongho02@gmail.com
 **/
public class RemoteItemRepository extends RemoteBase<Item> {

  private MutableLiveData<List<Item>> itemsInList = new MutableLiveData<>();
  private RemoteDatabaseListener<Item> listener;

  /**
   * Instantiates a new Remote base.
   *
   * @param context the application context
   */
  public RemoteItemRepository(final Context context) {
    super("items", context);
  }



  /**
   * Insert.
   *
   * @param item the t
   */
  @Override
  public void insert(final Item item) {
    EntryPoint.AppExecutor.submit(() -> {
      item.setFirebaseId(database.push().getKey());
      FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
      if (user != null) {
        database.child(user.getUid()).child(item.getName()).setValue(item)
            .addOnFailureListener(e -> listener.onFailure(e.getMessage())).addOnCompleteListener(
            task -> {
              if (task != null && listener != null) {
                if (task.isSuccessful()) {
                  listener.onSuccess(item.getName() + context.getString(R.string.info_inserted));
                } else if (task.isComplete()) {
                  listener.onCompletion(item.getName() + context.getString(R.string.info_inserted));
                } else if (task.isCanceled()) {
                  listener.onFailure("Error inserting an item to the " + item.getShoppingList());
                }
              }
            });
      } else {
        handlerThread
            .post(
                () -> Toasty.warning(context, "This operation requires authenticated user").show());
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
    EntryPoint.AppExecutor.submit(() -> {
      FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
      if (user != null) {
        database.child(item.getFirebaseId()).setValue(item)
            .addOnFailureListener(e -> listener.onFailure(e.getMessage())).addOnCompleteListener(
            task -> {
              if (listener != null) {
                if (task.isSuccessful()) {
                  handlerThread.post(() -> listener
                      .onSuccess(item.getName() + context.getString(R.string.info_updated)));
                } else if (task.isComplete()) {
                  handlerThread.post(() -> listener
                      .onCompletion(item.getName() + context.getString(R.string.info_updated)));
                } else if (task.isCanceled()) {
                  handlerThread.post(() -> listener
                      .onFailure("Error inserting an item to the " + item.getShoppingList()));
                }
              }
            });
      } else {
        handlerThread
            .post(
                () -> Toasty.warning(context, "This operation requires authenticated user").show());
      }
    });
  }

  private void fetchItemsInList(final String shoppingListName) {
    EntryPoint.AppExecutor.submit(() -> {
      final List<Item> items = new ArrayList<>();
      FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
      if (user != null) {
        Query query = database.orderByChild("owner").equalTo(shoppingListName);
        query.addValueEventListener(new ValueEventListener() {
          @Override
          public void onDataChange(@NonNull final DataSnapshot snapshot) {
            if (snapshot.exists() && snapshot.hasChildren()) {
              for (final DataSnapshot child : snapshot.getChildren()) {
                final Item item = child.getValue(Item.class);
                items.add(item);
              }
              itemsInList.setValue(Stream.of(items).distinct().toList());
            }
          }


          @Override
          public void onCancelled(@NonNull final DatabaseError error) {
            listener.onFailure(error.getMessage());
          }
        });

        query.addChildEventListener(new ChildEventListener() {
          @Override
          public void onChildAdded(@NonNull final DataSnapshot snapshot,
              @Nullable final String previousChildName) {
            if (snapshot.exists()) {
              final Item item = snapshot.getValue(Item.class);
              items.add(item);
              itemsInList.setValue(Stream.of(items).distinct().toList());
              listener.onCompletion(item.getName() + context.getString(R.string.info_inserted));
            }

          }

          @Override
          public void onChildChanged(@NonNull final DataSnapshot snapshot,
              @Nullable final String previousChildName) {
            if (snapshot.exists()) {
              final Item item = snapshot.getValue(Item.class);
              items.remove(item);
              items.add(item);
              itemsInList.setValue(Stream.of(items).distinct().toList());
            }
          }

          @Override
          public void onChildRemoved(@NonNull final DataSnapshot snapshot) {
            if (snapshot.exists()) {
              final Item item = snapshot.getValue(Item.class);
              items.remove(item);
              itemsInList.setValue(Stream.of(items).distinct().toList());
              Toasty.info(context, item.getName() + " removed").show();
            }
          }

          @Override
          public void onChildMoved(@NonNull final DataSnapshot snapshot,
              @Nullable final String previousChildName) {

          }

          @Override
          public void onCancelled(@NonNull final DatabaseError error) {
            listener.onFailure(error.getMessage());
          }
        });
      } else {
        handlerThread
            .post(
                () -> Toasty.warning(context, "This operation requires authenticated user").show());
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
    EntryPoint.AppExecutor.submit(() -> {
      FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
      if (user != null) {
        database.child(user.getUid())
            .child(item.getName())
            .removeValue()
            .addOnFailureListener(e -> listener.onFailure(e.getMessage()))
            .addOnSuccessListener(aVoid -> listener.onSuccess(item.getName() + context.getString(R.string.deleted)));
      } else {
        handlerThread
            .post(
                () -> Toasty.warning(context, "This operation requires authenticated user").show());
      }
    });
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

  public LiveData<List<Item>> getItemsInList(final String itemsOwner) {
    fetchItemsInList(itemsOwner);
    return itemsInList;
  }
}
