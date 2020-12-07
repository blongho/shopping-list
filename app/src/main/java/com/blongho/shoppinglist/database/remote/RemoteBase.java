package com.blongho.shoppinglist.database.remote;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.blongho.shoppinglist.interfaces.RemoteDatabaseListener;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/**
 * The type Remote base.
 *
 * @param <T> the type parameter
 */
public abstract class RemoteBase<T> {

  protected final Context context;
  /**
   * The Database.
   */
  protected final DatabaseReference database;
  /**
   * The Executor.
   */
  protected final Executor executor;
  /**
   * The Handler thread.
   */
  protected final Handler handlerThread;
  private final MutableLiveData<T> current;
  private final MutableLiveData<List<T>> liveData = new MutableLiveData<>();
  /**
   * The Listener.
   */
  protected RemoteDatabaseListener<T> listener;

  /**
   * Instantiates a new Remote base.
   *
   * @param database the database
   */
  public RemoteBase(final String database, final Context context) {
    this.context = context;
    this.database = FirebaseDatabase.getInstance().getReference(database);
    this.database.keepSynced(true);
    current = new MutableLiveData<>();
    executor = Executors.newCachedThreadPool();
    handlerThread = new Handler(Looper.getMainLooper());
  }

  /**
   * Insert.
   *
   * @param t the t
   */
  public abstract void insert(final T t);

  /**
   * Update.
   *
   * @param t the t
   */
  public abstract void update(final T t);

  /**
   * Delete.
   *
   * @param t the t
   */
  public abstract void delete(final T t);

  /**
   * Get t.
   *
   * @param id the id
   * @return the t
   */
  public abstract T get(final int id);

  /**
   * Gets current.
   *
   * @return the current
   */
  public LiveData<T> getCurrent() {
    return current;
  }

  /**
   * Sets current.
   *
   * @param t the t
   */
  public void setCurrent(final T t) {
    current.postValue(t);
  }

  /**
   * Gets all.
   *
   * @return the all
   */
  public LiveData<List<T>> getAll() {
    List<T> data = getAllData();
    setLiveData(data);
    return liveData;
  }

  /**
   * Gets all data.
   *
   * @return the all data
   */
  public abstract List<T> getAllData();

  /**
   * Sets live data.
   *
   * @param data the data
   */
  public void setLiveData(final List<T> data) {
    liveData.postValue(data);
  }

  /**
   * Set listener.
   *
   * @param listener the listener
   */
  public void setListener(final RemoteDatabaseListener<T> listener) {
    this.listener = listener;
  }
}
