package com.blongho.shoppinglist.database.remote;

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
  protected RemoteBase(final String database) {
    this.database = FirebaseDatabase.getInstance().getReference(database);
    current = new MutableLiveData<>();
    executor = Executors.newCachedThreadPool();
    handlerThread = new Handler(Looper.getMainLooper());
  }

  /**
   * Insert.
   *
   * @param t the t
   */
  protected abstract void insert(final T t);

  /**
   * Update.
   *
   * @param t the t
   */
  protected abstract void update(final T t);

  /**
   * Delete.
   *
   * @param t the t
   */
  protected abstract void delete(final T t);

  /**
   * Get t.
   *
   * @param id the id
   * @return the t
   */
  protected abstract T get(final int id);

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
  public MutableLiveData<List<T>> getAll() {
    List<T> data = getAllData();
    setLiveData(data);
    return liveData;
  }

  /**
   * Gets all data.
   *
   * @return the all data
   */
  protected abstract List<T> getAllData();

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
