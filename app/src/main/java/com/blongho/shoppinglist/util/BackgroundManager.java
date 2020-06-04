package com.blongho.shoppinglist.util;

import android.os.Handler;
import android.os.HandlerThread;

public class BackgroundManager {

  private static final BackgroundManager INSTANCE = new BackgroundManager();
  private final HandlerThread handlerThread = new HandlerThread("BackgroundManager");
  private final Handler handler;

  private BackgroundManager() {
    handlerThread.start();
    handler = new Handler(handlerThread.getLooper());
  }

  public static BackgroundManager getInstance() {
    return INSTANCE;
  }

  public Handler getHandler() {
    return handler;
  }

  public void cleanUp() {
    handlerThread.quitSafely();
  }
}
