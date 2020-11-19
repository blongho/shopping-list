package com.blongho.shoppinglist.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.blongho.shoppinglist.database.local.NotificationRepository;
import com.blongho.shoppinglist.model.AppNotification;

import java.util.List;

/**
 * The type Notification view model.
 */
public class NotificationViewModel extends AndroidViewModel {
    private final NotificationRepository repository;
    private final MutableLiveData<AppNotification> current = new MutableLiveData<>();
    private final LiveData<List<AppNotification>> all;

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
    public LiveData<List<AppNotification>> getAll() {
        return all;
    }

    /**
     * Sets current.
     *
     * @param appNotification the notification
     */
    public void setCurrent(final AppNotification appNotification) {
        current.setValue(appNotification);
    }

    /**
     * Gets current.
     *
     * @return the current
     */
    public LiveData<AppNotification> getCurrent() {
        return current;
    }

    /**
     * Insert a notification
     *
     * @param appNotification the notification
     */
    public void insert(final AppNotification appNotification){
        repository.insert(appNotification);
    }

    /**
     * Update a notification
     *
     * @param appNotification the notification
     */
    public  void update(final AppNotification appNotification){
        repository.update(appNotification);
    }

    /**
     * Delete a notification
     *
     * @param appNotification the notification
     */
    public void delete(final AppNotification appNotification){
        repository.delete(appNotification);
    }
}
