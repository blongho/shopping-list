package com.blongho.shoppinglist.database.remote;

import android.content.Context;
import android.util.Log;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.blongho.shoppinglist.EntryPoint;
import com.blongho.shoppinglist.R;
import com.blongho.shoppinglist.model.ShoppingList;
import com.blongho.shoppinglist.util.AppLogger;
import com.blongho.shoppinglist.util.Constants;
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
import org.jetbrains.annotations.NotNull;


public class RemoteShoppingListRepository extends RemoteBase<ShoppingList> {

  private MutableLiveData<List<ShoppingList>> userlists = new MutableLiveData<>();
  private final List<ShoppingList> shoppingLists = new ArrayList<>();
  private static final String TAG = RemoteShoppingListRepository.class.getSimpleName()
      .toUpperCase();

  public RemoteShoppingListRepository(final Context context) {
    super(Constants.NODE_LIST, context);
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
    //A new shoppinglist has been added, add it to the displayed list
    // ...
    //Log.d(TAG, "onChildChanged:" + dataSnapshot.getKey());
    // A shoppinglist has changed, use the key to determine if we are displaying this
    // shoppinglist and if so displayed the changed shoppinglist.
    // ...
    // Log.d(TAG, "onChildRemoved:" + dataSnapshot.getKey());
    // A shoppinglist has changed, use the key to determine if we are displaying this
    // shoppinglist and if so remove it.
    // String shoppinglistKey = dataSnapshot.getKey();
    // ...
    // A shoppinglist has changed position, use the key to determine if we are
    // displaying this shoppinglist and if so move it.
    final ChildEventListener childEventListener = new ChildEventListener() {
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
        //A new shoppinglist has been added, add it to the displayed list
        ShoppingList shoppinglist = dataSnapshot.getValue(ShoppingList.class);
        shoppingLists.add(shoppinglist);
        AppLogger
            .debug(TAG, "onChildAdded:" + dataSnapshot.getKey(), "name is ",
                shoppinglist.getName());
        updateLiveData(shoppingLists);
        // ...
      }

      @Override
      public void onChildChanged(DataSnapshot dataSnapshot, String previousChildName) {
        //Log.d(TAG, "onChildChanged:" + dataSnapshot.getKey());

        AppLogger.info(TAG, "onChildChanged:" + dataSnapshot.getKey(), "previous child",
            previousChildName);
        // A shoppinglist has changed, use the key to determine if we are displaying this
        // shoppinglist and if so displayed the changed shoppinglist.
        ShoppingList shoppinglist = dataSnapshot.getValue(ShoppingList.class);
        updateList(shoppinglist);
        Toasty.info(context, shoppinglist.getName() + " has changed").show();
        // ...
      }

      @Override
      public void onChildRemoved(@NotNull DataSnapshot dataSnapshot) {
        // Log.d(TAG, "onChildRemoved:" + dataSnapshot.getKey());

        // A shoppinglist has changed, use the key to determine if we are displaying this
        // shoppinglist and if so remove it.
        // String shoppinglistKey = dataSnapshot.getKey();
        final ShoppingList shoppingList = dataSnapshot.getValue(ShoppingList.class);
        shoppingLists.remove(shoppingList);
        updateLiveData(shoppingLists);
        // ...
      }

      @Override
      public void onChildMoved(DataSnapshot dataSnapshot, String previousChildName) {
        AppLogger.debug(TAG, "onChildMoved:" + dataSnapshot.getKey());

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
    database.addChildEventListener(childEventListener);
    final ValueEventListener valueChangeListener = new ValueEventListener() {
      @Override
      public void onDataChange(@NonNull final DataSnapshot snapshot) {
        if (snapshot.exists() && snapshot.hasChildren()) {
          AppLogger.info(TAG,
              "count = " + String.valueOf(snapshot.getChildrenCount()) + " values " + snapshot
                  .getKey());
          shoppingLists.clear();
          for (final DataSnapshot child : snapshot.getChildren()) {
            ShoppingList shoppingList = child.getValue(ShoppingList.class);
            AppLogger.debug(TAG, "Shopping list retrived: " + shoppingList);
            shoppingLists.add(shoppingList);
          }
          updateLiveData(shoppingLists);
        }

      }

      @Override
      public void onCancelled(@NonNull final DatabaseError error) {
        if (listener != null) {
          listener.onFailure(error.getMessage());
        }
        AppLogger.error(TAG, error.getMessage());
      }
    };
    database.addValueEventListener(valueChangeListener);
    /*final ValueEventListener singleValueListener = new ValueEventListener() {
      @Override
      public void onDataChange(@NonNull final DataSnapshot snapshot) {
        AppLogger.info(TAG,
            "count = " + String.valueOf(snapshot.getChildrenCount()) + " values " + snapshot
                .getKey());
        for (final DataSnapshot child : snapshot.getChildren()) {
          ShoppingList shoppingList = child.getValue(ShoppingList.class);
          shoppingLists.add(shoppingList);
          Toasty.info(context, shoppingList.getName() + " added").show();
        }
        setLiveData(shoppingLists);
      }

      @Override
      public void onCancelled(@NonNull final DatabaseError error) {

      }
    };
    database.addListenerForSingleValueEvent(singleValueListener);*/
  }

  /**
   * Insert.
   *
   * @param shoppingList the t
   */
  @Override
  public void insert(ShoppingList shoppingList) {
    AppLogger.info(TAG, "Inserting into remote repository " + shoppingList.getName());
    EntryPoint.AppExecutor.submit(() -> {
      shoppingList.setFirebaseId(database.push().getKey());
      AppLogger.info(TAG, "Inside the handler thread");
      FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
      if (user != null) {
        database.child(user.getUid()).child(shoppingList.getName()).setValue(shoppingList)
            .addOnCompleteListener(
                task -> listener
                    .onCompletion(
                        shoppingList.getName() + context.getString(R.string.info_inserted)))
            .addOnFailureListener(
                e -> listener.onFailure(e.getMessage()));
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
   * @param shoppingList the {@link ShoppingList}
   */
  @Override
  public void update(final ShoppingList shoppingList) {
    EntryPoint.AppExecutor.submit(
        () -> {
          FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
          if (user != null) {
            database.child(user.getUid()).child(shoppingList.getName())
                .updateChildren(shoppingList.toHashMap()).addOnCompleteListener(
                task -> handlerThread
                    .post(() -> listener.onCompletion(
                        shoppingList.getName() + context.getString(R.string.info_updated))))
                .addOnFailureListener(
                    e -> handlerThread.post(() -> listener.onFailure(e.getMessage())))
                .addOnSuccessListener(aVoid -> handlerThread
                    .post(() -> listener.onSuccess(shoppingList.getName() + context.getString(
                        R.string.info_updated))));
          } else {
            handlerThread
                .post(() -> Toasty.warning(context, "This operation requires authenticated user")
                    .show());
          }
        });

  }


  /**
   * Delete.
   *
   * @param shoppingList the t
   */
  @Override
  public void delete(ShoppingList shoppingList) {
    // todo implement delete of all items in this list. Do this in the item viewmodel
    EntryPoint.AppExecutor.submit(() -> {
      FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
      if (user != null) {
        database.child(user.getUid()).child(shoppingList.getName()).removeValue((error, ref) -> {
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
      }else {
        handlerThread
            .post(() -> Toasty.warning(context, "This operation requires authenticated user").show());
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
  public ShoppingList get(int id) {
    return null;
  }


  private void updateList(final ShoppingList list) {
    shoppingLists.remove(list);
    shoppingLists.add(list);
    updateLiveData(shoppingLists);
  }

  private void shoppingListsByUser(final String uid) {
    handlerThread.post(() -> {
      final List<ShoppingList> shoppingLists = new ArrayList<>();
      Query query = database.orderByChild("firebaseId").equalTo(uid);
      query.addValueEventListener(new ValueEventListener() {
        @Override
        public void onDataChange(@NonNull final DataSnapshot snapshot) {
          if (snapshot.exists() && snapshot.hasChildren()) {
            for (final DataSnapshot child : snapshot.getChildren()) {
              final ShoppingList shoppingList = child.getValue(ShoppingList.class);
              shoppingLists.add(shoppingList);
            }
            userlists.setValue(shoppingLists);
          }
        }

        @Override
        public void onCancelled(@NonNull final DatabaseError error) {

        }
      });

      query.addChildEventListener(new ChildEventListener() {
        @Override
        public void onChildAdded(@NonNull final DataSnapshot snapshot,
            @Nullable final String previousChildName) {
          if (snapshot.exists()) {
            final ShoppingList list = snapshot.getValue(ShoppingList.class);
            shoppingLists.add(list);
            userlists.setValue(shoppingLists);
          }

        }

        @Override
        public void onChildChanged(@NonNull final DataSnapshot snapshot,
            @Nullable final String previousChildName) {
          if (snapshot.exists()) {
            final ShoppingList list = snapshot.getValue(ShoppingList.class);
            shoppingLists.remove(list);
            shoppingLists.add(list);
            userlists.setValue(shoppingLists);
          }
        }

        @Override
        public void onChildRemoved(@NonNull final DataSnapshot snapshot) {
          if (snapshot.exists()) {
            final ShoppingList list = snapshot.getValue(ShoppingList.class);
            shoppingLists.remove(list);
            userlists.setValue(shoppingLists);
          }
        }

        @Override
        public void onChildMoved(@NonNull final DataSnapshot snapshot,
            @Nullable final String previousChildName) {

        }

        @Override
        public void onCancelled(@NonNull final DatabaseError error) {
          if (listener != null) {
            listener.onFailure(error.getMessage());
          }
        }
      });
    });
  }

  /**
   * Get all {@link ShoppingList}s that belong to this username
   *
   * @param username the username of the current firebase user
   * @return a {@link LiveData<List<ShoppingList>>}
   */
  public LiveData<List<ShoppingList>> getShoppingListByUser(final String username) {
    shoppingListsByUser(username);
    return userlists;
  }
}
