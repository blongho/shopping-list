package com.blongho.shoppinglist.service;

import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.media.RingtoneManager;
import android.net.Uri;
import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import com.blongho.shoppinglist.EntryPoint;
import com.blongho.shoppinglist.MainActivity;
import com.blongho.shoppinglist.R;
import com.blongho.shoppinglist.util.AppLogger;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

public class AppFirebaseMessagingService extends FirebaseMessagingService {

  private static final String TAG = "AppFirebaseMessagingSer";

  public AppFirebaseMessagingService() {
  }

  @Override
  public void onNewToken(@NonNull final String token) {
    AppLogger.info(TAG, "Refreshed token: " + token);

    sendRegistrationToken(token);
  }

  private void sendRegistrationToken(final String token) {
//Todo implement this
  }

  @Override
  public void onMessageReceived(RemoteMessage remoteMessage) {

    // TODO(developer): Handle FCM messages here.
    // Not getting messages here? See why this may be: https://goo.gl/39bRNJ
    AppLogger.debug(TAG, "From: " + remoteMessage.getFrom());
    // Check if message contains a notification payload.
    if (remoteMessage.getNotification() != null) {
      AppLogger.debug(TAG,
          "Message Notification Body: " + remoteMessage.getNotification().getBody());
      final String title = remoteMessage.getNotification().getTitle();
      final String message = remoteMessage.getNotification().getBody();
      sendNotification(title, message);
    }

    // Check if message contains a data payload.
    if (remoteMessage.getData().size() > 0) {
      AppLogger.debug(TAG, "Message data payload: " + remoteMessage.getData());

      if (/* Check if data needs to be processed by long running job */ true) {
        // For long-running tasks (10 seconds or more) use WorkManager.
        scheduleJob();
      } else {
        // Handle message within 10 seconds
        handleNow();
      }

    }

    // Also if you intend on generating your own notifications as a result of a received FCM
    // message, here is where that should be initiated. See sendNotification method below.
  }

  private void handleNow() {
    // todo implement me
  }

  private void scheduleJob() {
    // todo implement me
  }

  @Override
  public void onDeletedMessages() {
    super.onDeletedMessages();
  }

  @Override
  public void onMessageSent(@NonNull final String s) {
    super.onMessageSent(s);
  }

  @Override
  public void onSendError(@NonNull final String s, @NonNull final Exception e) {
    super.onSendError(s, e);
  }

  private void sendNotification(final String title, final String messageBody) {
    Intent intent = new Intent(this, MainActivity.class);
    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
    PendingIntent pendingIntent = PendingIntent.getActivity(this, 0 /* Request code */, intent,
        PendingIntent.FLAG_ONE_SHOT);

    Uri defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
    NotificationCompat.Builder notificationBuilder =
        new NotificationCompat.Builder(this, EntryPoint.NOTIFICATION_CHANNEL)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(messageBody)
            .setAutoCancel(true)
            .setSound(defaultSoundUri)
            .setContentIntent(pendingIntent);

    NotificationManager notificationManager =
        (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

    notificationManager.notify(0 /* ID of notification */, notificationBuilder.build());
  }
}
