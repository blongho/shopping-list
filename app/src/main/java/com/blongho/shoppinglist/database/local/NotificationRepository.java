package com.blongho.shoppinglist.database.local;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.blongho.shoppinglist.model.AppNotification;

import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/**
 * The type Notification repository.
 */
public class NotificationRepository {
    private final NotificationDao dao;
    private final Executor executor;
    private final LiveData<List<AppNotification>> all;

    /**
     * Instantiates a new Notification repository.
     *
     * @param app the app
     */
    public NotificationRepository(Application app) {
        this.dao = AppDatabase.getInstance(app).notificationDao();
        executor = Executors.newCachedThreadPool();
        all = dao.getAll();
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
     * Insert.
     *
     * @param appNotification the notification
     */
    public void insert(final AppNotification appNotification) {
        executor.execute(() -> dao.insert(appNotification));
    }

    /**
     * Update.
     *
     * @param appNotification the notification
     */
    public void update(final AppNotification appNotification) {
        executor.execute(() -> dao.update(appNotification));
    }

    /**
     * Delete.
     *
     * @param appNotification the notification
     */
    public void delete(final AppNotification appNotification) {
        executor.execute(() -> dao.delete(appNotification));
    }
}
