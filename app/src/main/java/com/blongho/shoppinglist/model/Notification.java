package com.blongho.shoppinglist.model;

import androidx.databinding.BaseObservable;
import androidx.databinding.Bindable;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import com.blongho.shoppinglist.BR;

import java.util.Date;

@Entity(tableName = "notifications",
        indices = {
                @Index(value = "id", unique = true),
        })
public class Notification extends BaseObservable {
    @PrimaryKey(autoGenerate = true)
    private long id;
    private String topic;
    private String body;
    private boolean read;
    private final Date deliveryDate;
    private Date readDate;

    @Ignore
    public Notification(final String topic, final String body, final boolean read) {
        this.topic = topic;
        this.body = body;
        this.read = read;
        deliveryDate = new Date();
    }

    public Notification() {
        this("", "", false);
    }


    public String getTopic() {
        return topic;
    }

    public void setTopic(final String topic) {
        this.topic = topic;
    }

    public String getBody() {
        return body;
    }

    public void setBody(final String body) {
        this.body = body;
    }

    @Bindable
    public boolean isRead() {
        return read;
    }

    public void setRead(final boolean read) {
        this.read = read;
        readDate = new Date();
        notifyPropertyChanged(BR.read);
        notifyPropertyChanged(BR.readDate);
    }

    public long getId() {
        return id;
    }

    public Date getDeliveryDate() {
        return deliveryDate;
    }

    @Bindable
    public Date getReadDate() {
        return readDate;
    }


}
