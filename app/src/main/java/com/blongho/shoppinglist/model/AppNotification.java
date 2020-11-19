package com.blongho.shoppinglist.model;

import androidx.annotation.NonNull;
import androidx.databinding.BaseObservable;
import androidx.databinding.Bindable;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.io.Serializable;

import com.blongho.shoppinglist.BR;

import java.util.Date;

/**
 * The type Notification.
 */
@Entity(tableName = "notifications",
        indices = {
                @Index(value = "id", unique = true),
        })
public class AppNotification extends BaseObservable implements Serializable {
    @PrimaryKey(autoGenerate = true)
    private long id;
    private String topic;
    private String body;
    private boolean read;
    private Date deliveryDate;
    private Date readDate;

    /**
     * Instantiates a new Notification.
     *
     * @param topic the topic
     * @param body  the body
     * @param read  whether this notification is read or not
     */
    @Ignore
    public AppNotification(final String topic, final String body, final boolean read) {
        this.topic = topic;
        this.body = body;
        this.read = read;
        deliveryDate = new Date();
    }

    /**
     * Instantiates a new Notification.
     */
    public AppNotification() {
        this("", "", false);
    }

    /**
     * Instantiates a new Notification.
     *
     * @param topic the topic
     * @param body  the body
     */
    @Ignore
    public AppNotification(final String topic, final String body) {
        this(topic, body, false);
    }

    /**
     * Gets topic.
     *
     * @return the topic
     */
    @Bindable
    public String getTopic() {
        return topic;
    }

    /**
     * Sets topic.
     *
     * @param topic the topic
     */
    public void setTopic(final String topic) {
        this.topic = topic;
        notifyPropertyChanged(BR.topic);
    }

    /**
     * Gets body.
     *
     * @return the body
     */
    @Bindable
    public String getBody() {
        return body;
    }

    /**
     * Sets body.
     *
     * @param body the body
     */
    public void setBody(final String body) {
        this.body = body;
        notifyPropertyChanged(BR.body);
    }

    /**
     * Is read boolean.
     *
     * @return the boolean
     */
    @Bindable
    public boolean isRead() {
        return read;
    }

    /**
     * Sets read.
     *
     * @param read the read
     */
    public void setRead(final boolean read) {
        this.read = read;
        readDate = new Date();
        notifyPropertyChanged(BR.read);
        notifyPropertyChanged(BR.readDate);
    }

    /**
     * Gets id.
     *
     * @return the id
     */
    public long getId() {
        return id;
    }

    /**
     * Sets id.
     *
     * @param id the id
     */
    public void setId(final long id) {
        this.id = id;
    }

    /**
     * Gets delivery date.
     *
     * @return the delivery date
     */
    @Bindable
    public Date getDeliveryDate() {
        return deliveryDate;
    }

    /**
     * Gets read date.
     *
     * @return the read date
     */
    @Bindable
    public Date getReadDate() {
        return readDate;
    }

    /**
     * Sets read date.
     *
     * @param date the date
     */
    public void setReadDate(final Date date) {
        readDate = date;
        notifyPropertyChanged(BR.readDate);
    }

    /**
     * Sets delivery date.
     *
     * @param date the date
     */
    public void setDeliveryDate(final Date date) {
        deliveryDate = date;
        notifyPropertyChanged(BR.deliveryDate);
    }

    @NonNull
    @Override
    public String toString() {
        return "Notification{" +
                "id=" + id +
                ", topic='" + topic + '\'' +
                ", body='" + body + '\'' +
                ", read=" + read +
                ", deliveryDate=" + deliveryDate +
                ", readDate=" + readDate +
                '}';
    }
}
