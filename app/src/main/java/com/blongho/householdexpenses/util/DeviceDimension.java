package com.blongho.householdexpenses.util;

import android.content.Context;
import android.content.res.Configuration;

public final class DeviceDimension {

  private final float width;
  private final float height;

  private DeviceDimension(Context context) {
    Configuration configuration = context.getResources().getConfiguration();
    width = configuration.screenWidthDp;
    height = configuration.screenHeightDp;
  }

  public float getWidth() {
    return width;
  }

  public float getHeight() {
    return height;
  }

  private static volatile DeviceDimension INSTANCE = null;

  public static DeviceDimension getInstance(Context context) {
    if (INSTANCE != null) {
      return INSTANCE;
    }
    synchronized (DeviceDimension.class) {
      if (INSTANCE == null) {
        INSTANCE = new DeviceDimension(context);
      }
    }
    return INSTANCE;
  }
}
