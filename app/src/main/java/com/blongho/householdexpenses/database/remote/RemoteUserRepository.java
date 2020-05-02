package com.blongho.householdexpenses.database.remote;

import android.os.AsyncTask;
import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.blongho.householdexpenses.model.User;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.concurrent.ExecutionException;

public class RemoteUserRepository {

  private RemoteUserRepositoryListener listener;
  private final FirebaseAuth firebaseAuth;
  private static final String TAG = "UserRepository";
  private static volatile RemoteUserRepository instance;
  private DatabaseReference databaseReference;
  private final MutableLiveData<User> mutableLiveData = new MutableLiveData<>();

  private RemoteUserRepository() {
    firebaseAuth = FirebaseAuth.getInstance();
    databaseReference = FirebaseDatabase.getInstance().getReference("users");
    final ValueEventListener singleEventListener = new ValueEventListener() {
      @Override
      public void onDataChange(@NonNull final DataSnapshot dataSnapshot) {
        User user = dataSnapshot.getValue(User.class);
        mutableLiveData.setValue(user);
      }

      @Override
      public void onCancelled(@NonNull final DatabaseError databaseError) {

      }
    };
    databaseReference.addListenerForSingleValueEvent(singleEventListener);
  }

  public static RemoteUserRepository getInstance() {
    if (instance == null) {
      instance = new RemoteUserRepository();
    }
    return instance;
  }

  public void insert(final User user) {
    new AddUserAsyncTask(databaseReference, listener).execute(user);
  }


  public void setListener(
      final RemoteUserRepositoryListener listener) {
    this.listener = listener;
  }

  public void update(final User... users) {
    new UpdateUserAsyncTask(firebaseAuth).execute(users);
  }

  public LiveData<User> getCurrentUser() {

    final User user;
    try {
      user = new GetCurrentUser(firebaseAuth).execute().get();
      mutableLiveData.setValue(user);
    } catch (ExecutionException e) {
      e.printStackTrace();
    } catch (InterruptedException e) {
      e.printStackTrace();
    }
    return mutableLiveData;
  }


  public void logout() {
    firebaseAuth.signOut();
  }

/*
  public void delete(final User... users) {
    new DeleteUserAsyncTask(dao).execute(users);
  }

  public long getUserIdFromEmailOrUserName(final String usernameOrEmail) {
    long id = 0;
    try {
      id = new GetUserIdAsync(dao).execute(usernameOrEmail).get();
    } catch (ExecutionException e) {
      e.printStackTrace();
     AppLogger.error(TAG, "getUserId: not good");
    } catch (InterruptedException e) {
      e.printStackTrace();
     AppLogger.error(TAG, "getUserId: not good");
    }
    return id;
  }

  public User selectById(final int id) {
    User user = null;
    try {
      user = new SelectUserByIdAsyncTask(dao).execute(id).get();
    } catch (ExecutionException e) {
      e.printStackTrace();
     AppLogger.error(TAG, "selectItemById: not good");
    } catch (InterruptedException e) {
      e.printStackTrace();
     AppLogger.error(TAG, "selectItemById: not good");
    }
    return user;
  }

  public void deleteAll() {
    new DeleteAllUsersAsyncTask(dao).execute();
  }

  public User getItemsWithAttribute(final String attribute) {
    User user = null;
    try {
      user = new SelectUserByUserNameAsyncTask(dao).execute(attribute).get();
    } catch (ExecutionException e) {
      e.printStackTrace();
     AppLogger.error(TAG, "getItemsWithAttribute: not good");
    } catch (InterruptedException e) {
      e.printStackTrace();
     AppLogger.error(TAG, "getItemsWithAttribute: not good");
    }
    return user;
  }

  public LiveData<List<User>> getAll() {
    return dao.getAll();
  }

  public List<ShoppingList> getShoppingLists(final int id) {
    final long correct = Long.parseLong(id + "");
    List<ShoppingList> shoppingLists = null;
    try {
      shoppingLists = new GetShoppingListsAsync(dao).execute(correct).get();
    } catch (ExecutionException e) {
      e.printStackTrace();
     AppLogger.error(TAG, "getShoppingLists: not good");
    } catch (InterruptedException e) {
      e.printStackTrace();
     AppLogger.error(TAG, "getShoppingLists: not good");
    }
    return shoppingLists;
  }


  }*/

  // Async task for the User dao
  private static class AddUserAsyncTask extends AsyncTask<User, Void, Void> {

    private final DatabaseReference databaseReference;
    private final RemoteUserRepositoryListener listener;

    private AddUserAsyncTask(final DatabaseReference databaseReference,
        RemoteUserRepositoryListener listener) {
      this.databaseReference = databaseReference;
      this.listener = listener;
    }

    @Override
    protected Void doInBackground(final User... users) {
      databaseReference.child(users[0].getUsername()).setValue(users[0])
          .addOnCompleteListener(
              new OnCompleteListener<Void>() {
                @Override
                public void onComplete(@NonNull final Task<Void> task) {
                  if (task.isSuccessful() || task.isComplete()) {
                    listener.onSuccess("Hello there");
                  }
                }
              })
          .addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull final Exception e) {
              listener.onFailure(e.getMessage());
            }
          });
      return null;
    }
  }

  private static class DeleteUserAsyncTask extends AsyncTask<User, Void, Void> {

    private final DatabaseReference databaseReference;

    private DeleteUserAsyncTask(final DatabaseReference databaseReference) {
      this.databaseReference = databaseReference;
    }

    @Override
    protected Void doInBackground(final User... users) {

      return null;
    }
  }

  private static class UpdateUserAsyncTask extends AsyncTask<User, Void, Void> {

    private final FirebaseAuth reference;

    private UpdateUserAsyncTask(final FirebaseAuth reference) {
      this.reference = reference;
    }

    @Override
    protected Void doInBackground(final User... users) {
      FirebaseUser user = reference.getCurrentUser();
      reference.updateCurrentUser(user);
      return null;
    }
  }

  private static class GetCurrentUser extends AsyncTask<Void, Void, User> {

    private final FirebaseAuth auth;

    private GetCurrentUser(final FirebaseAuth auth) {
      this.auth = auth;
    }


    @Override
    protected User doInBackground(final Void... voids) {
      return getUserFromFirebaseUser(auth.getCurrentUser());
    }
  }

  /*
  private static class DeleteAllUsersAsyncTask extends AsyncTask<Void, Void, Void> {

    private final UserDao dao;

    private DeleteAllUsersAsyncTask(final UserDao dao) {
      this.dao = dao;
    }

    @Override
    protected Void doInBackground(final Void... voids) {
      dao.deleteAll();
      return null;
    }
  }

  private static class SelectUserByIdAsyncTask extends AsyncTask<Integer, Void, User> {

    private final UserDao dao;

    private SelectUserByIdAsyncTask(final UserDao dao) {
      this.dao = dao;
    }

    @Override
    protected User doInBackground(final Integer... integers) {
      final long correct = Long.parseLong(integers[0] + "");
      return dao.selectById(correct);
    }
  }

  private static class SelectUserByUserNameAsyncTask extends AsyncTask<String, Void, User> {

    private final UserDao dao;

    private SelectUserByUserNameAsyncTask(final UserDao dao) {
      this.dao = dao;
    }

    @Override
    protected User doInBackground(final String... strings) {
      return dao.getUserByEmailOrEmail(strings[0].toLowerCase());
    }
  }

  private static class GetShoppingListsAsync extends AsyncTask<Long, Void, List<ShoppingList>> {

    private final UserDao dao;

    private GetShoppingListsAsync(final UserDao dao) {
      this.dao = dao;
    }

    @Override
    protected List<ShoppingList> doInBackground(final Long... longs) {
      return dao.getShoppingList(longs[0]);
    }
  }

  private static class GetUserIdAsync extends AsyncTask<String, Void, Long> {

    private final UserDao dao;

    private GetUserIdAsync(final UserDao dao) {
      this.dao = dao;
    }

    @Override
    protected Long doInBackground(final String... strings) {
      return dao.getUserId(strings[0].toLowerCase());
    }
  }


 */
  public interface RemoteUserRepositoryListener {

    void onSuccess(Object object);

    void onFailure(final String failure);
  }

  private static User getUserFromFirebaseUser(final FirebaseUser firebaseUser) {
    if (firebaseUser != null) {
      User user = new User(firebaseUser.getDisplayName(), firebaseUser.getEmail());
      if (firebaseUser.getPhoneNumber() != null) {
        user.setPhoneNumber(firebaseUser.getPhoneNumber());
      }
      if (firebaseUser.getPhotoUrl() != null) {
        user.setImageUrl(firebaseUser.getPhotoUrl().toString());
      }
      return user;
    }
    return null;
  }
}
