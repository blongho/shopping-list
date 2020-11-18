package com.blongho.shoppinglist.database.local;

import android.app.Application;
import android.os.AsyncTask;

import androidx.lifecycle.LiveData;

import com.blongho.shoppinglist.model.Notification;

import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorCompletionService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

/**
 * The type Notification repository.
 */
public class NotificationRepository {
    private final NotificationDao dao;
    private final Executor executor;
    private final LiveData<List<Notification>> all;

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
    public LiveData<List<Notification>> getAll() {
        return all;
    }

    /**
     * Insert.
     *
     * @param notification the notification
     */
    public void insert(final Notification notification) {
        executor.execute(() -> dao.insert(notification));
    }

    /**
     * Update.
     *
     * @param notification the notification
     */
    public void update(final Notification notification) {
        executor.execute(() -> dao.update(notification));
    }

    /**
     * Delete.
     *
     * @param notification the notification
     */
    public void delete(final Notification notification) {
        executor.execute(() -> dao.delete(notification));
    }
}
