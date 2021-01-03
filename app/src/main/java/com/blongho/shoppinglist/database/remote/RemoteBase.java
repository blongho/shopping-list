package com.blongho.shoppinglist.database.remote;

import android.content.Context;
import android.os.Handler;
import android.os.HandlerThread;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.blongho.shoppinglist.interfaces.RemoteDatabaseListener;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.util.List;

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
    final HandlerThread thread = new HandlerThread(getClass().getName());
    thread.start();
    handlerThread = new Handler(thread.getLooper());
  }

  /**
   * Insert.
   *
   * @param t the {@link T}
   */
  public abstract void insert(final T t);

  /**
   * Update.
   *
   * @param t the {@link T}
   */
  public abstract void update(final T t);

  /**
   * Delete.
   *
   * @param t the {@link T}
   */
  public abstract void delete(final T t);

  /**
   * Get t.
   *
   * @param id the id
   * @return the {@link T}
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
    return liveData;
  }


  /**
   * Sets live data.
   *
   * @param data the data
   */
  public void updateLiveData(final List<T> data) {
    liveData.setValue(data);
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
