package com.blongho.shoppinglist.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.blongho.shoppinglist.database.local.NotificationRepository;
import com.blongho.shoppinglist.model.Notification;

import java.util.List;

/**
 * The type Notification view model.
 */
public class NotificationViewModel extends AndroidViewModel {
    private final NotificationRepository repository;
    private final MutableLiveData<Notification> current = new MutableLiveData<>();
    private final LiveData<List<Notification>> all;

    /**
     * Instantiates a new Notification view model.
     *
     * @param application the application
     */
    public NotificationViewModel(@NonNull Application application) {
        super(application);
        repository = new NotificationRepository(application);
        all = repository.getAll();
    }


    /**
     * Gets all.
     *
     * @return the all
     */
    public LiveData<List<Notification>> getAll() {
        return all;
    }

    /**
     * Sets current.
     *
     * @param notification the notification
     */
    public void setCurrent(final Notification notification) {
        current.setValue(notification);
    }

    /**
     * Gets current.
     *
     * @return the current
     */
    public LiveData<Notification> getCurrent() {
        return current;
    }

    /**
     * Insert a notification
     *
     * @param notification the notification
     */
    public void insert(final Notification notification){
        repository.insert(notification);
    }

    /**
     * Update a notification
     *
     * @param notification the notification
     */
    public  void update(final Notification notification){
        repository.update(notification);
    }

    /**
     * Delete a notification
     *
     * @param notification the notification
     */
    public void delete(final Notification notification){
        repository.delete(notification);
    }
}
