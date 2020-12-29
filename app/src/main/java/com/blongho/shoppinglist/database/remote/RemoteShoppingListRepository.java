package com.blongho.shoppinglist.database.remote;

import android.content.Context;
import android.util.Log;
import android.widget.Toast;
import androidx.annotation.NonNull;
import com.blongho.shoppinglist.model.ShoppingList;
import com.blongho.shoppinglist.util.AppLogger;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;


public class RemoteShoppingListRepository extends RemoteBase<ShoppingList> {

  private final List<ShoppingList> shoppingLists = new ArrayList<>();
  private static final String TAG = RemoteShoppingListRepository.class.getSimpleName()
      .toUpperCase();
  private final ChildEventListener childEventListener = new ChildEventListener() {
    // A new shoppinglist has been added, add it to the displayed list
    // ...
    // A shoppinglist has changed, use the key to determine if we are displaying this
    // shoppinglist and if so displayed the changed shoppinglist.
    // ...
    // A shoppinglist has changed, use the key to determine if we are displaying this
    // shoppinglist and if so remove it.
    // ...
    // A shoppinglist has changed position, use the key to determine if we are
    // displaying this shoppinglist and if so move it.
    // ...
    @Override
    public void onChildAdded(DataSnapshot dataSnapshot, String previousChildName) {
      AppLogger.debug(TAG, "onChildAdded:" + dataSnapshot.getKey());

      // A new shoppinglist has been added, add it to the displayed list
//      List<ShoppingList> shoppingLists = new ArrayList<>();
//      for (DataSnapshot valueRes : dataSnapshot.getChildren()) {
//        AppLogger.info(TAG, valueRes.toString());
//        ShoppingList l = valueRes.getValue(ShoppingList.class);
//        AppLogger.debug(TAG, l.getName());
//        shoppingLists.add(l);
//      }
      // ...
    }

    @Override
    public void onChildChanged(DataSnapshot dataSnapshot, String previousChildName) {
      //Log.d(TAG, "onChildChanged:" + dataSnapshot.getKey());

      AppLogger.info(TAG,"onChildChanged:" + dataSnapshot.getKey(), "previous child", previousChildName);
      // A shoppinglist has changed, use the key to determine if we are displaying this
      // shoppinglist and if so displayed the changed shoppinglist.
     /* ShoppingList shoppinglist = dataSnapshot.getValue(ShoppingList.class);
      String shoppinglistKey = shoppinglist.getName();
      Toasty.info(context, shoppinglist.getName() + " has changed").show();*/
      // ...
    }

    @Override
    public void onChildRemoved(DataSnapshot dataSnapshot) {
      // Log.d(TAG, "onChildRemoved:" + dataSnapshot.getKey());

      // A shoppinglist has changed, use the key to determine if we are displaying this
      // shoppinglist and if so remove it.
      // String shoppinglistKey = dataSnapshot.getKey();

      // ...
    }

    @Override
    public void onChildMoved(DataSnapshot dataSnapshot, String previousChildName) {
      Log.d(TAG, "onChildMoved:" + dataSnapshot.getKey());

      // A shoppinglist has changed position, use the key to determine if we are
      // displaying this shoppinglist and if so move it.
      ShoppingList movedshoppinglist = dataSnapshot.getValue(ShoppingList.class);
      String shoppinglistKey = dataSnapshot.getKey();
      AppLogger.info(TAG, movedshoppinglist.getName() + " moved");
    }

    @Override
    public void onCancelled(DatabaseError databaseError) {
      Log.w(TAG, "postshoppinglists:onCancelled", databaseError.toException());
      Toast.makeText(context, "Failed to load shoppinglists.",
          Toast.LENGTH_SHORT).show();
    }
  };

  public RemoteShoppingListRepository(final Context context) {
    super("shoppinglists", context);
    database.addChildEventListener(childEventListener);
    final ValueEventListener valueChangeListener = new ValueEventListener() {
      @Override
      public void onDataChange(@NonNull final DataSnapshot snapshot) {
        AppLogger.info(TAG, "count = " + String.valueOf(snapshot.getChildrenCount()) + " values " + snapshot.getKey());
        /*for (final DataSnapshot child : snapshot.getChildren()) {
          ShoppingList shoppingList = child.getValue(ShoppingList.class);
          shoppingLists.add(shoppingList);
        }*/
      }

      @Override
      public void onCancelled(@NonNull final DatabaseError error) {
        listener.onFailure(error.getMessage());
        AppLogger.error(TAG, error.getMessage());
      }
    };
    database.addValueEventListener(valueChangeListener);
    final ValueEventListener singleValueListener = new ValueEventListener() {
      @Override
      public void onDataChange(@NonNull final DataSnapshot snapshot) {
        AppLogger.info(TAG, "count = " + String.valueOf(snapshot.getChildrenCount()) + " values " + snapshot.getKey());
        /*for (final DataSnapshot child : snapshot.getChildren()) {
          ShoppingList shoppingList = child.getValue(ShoppingList.class);
          shoppingLists.add(shoppingList);
          Toasty.info(context, shoppingList.getName() + " added").show();
        }*/
      }

      @Override
      public void onCancelled(@NonNull final DatabaseError error) {

      }
    };
    database.addListenerForSingleValueEvent(singleValueListener);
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
      database.child(shoppingList.getName()).setValue(shoppingList)
          .addOnCompleteListener(
              task -> listener.onCompletion()).addOnFailureListener(
          e -> listener.onFailure(e.getMessage()));

    });

  }

  /**
   * Update.
   *
   * @param shoppingList the t
   */
  @Override
  public void update(ShoppingList shoppingList) {
    handlerThread.post(
        () -> database.child(shoppingList.getName()).setValue(shoppingList));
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
  public ShoppingList get(int id) {
    return null;
  }

  /**
   * Gets all data.
   *
   * @return the all data
   */
  @Override
  public List<ShoppingList> getAllData() {
    return shoppingLists;
  }


}
