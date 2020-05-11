package com.blongho.householdexpenses.util;

import android.util.Log;
import com.blongho.householdexpenses.BuildConfig;

public final class AppLogger {

  public static void error(final String TAG, final String message) {
    if (BuildConfig.DEBUG) {
      Log.e(TAG, "SHL_BLONGHO " + message);
    }
  }

  public static void info(final String TAG, final String message) {
    if (BuildConfig.DEBUG) {
      Log.i(TAG, "SHL_BLONGHO " + message);
    }
  }

  public static void debug(final String TAG, final String message) {
    if (BuildConfig.DEBUG) {
      Log.d(TAG, "SHL_BLONGHO " + message);
    }
  }

  public static void warn(final String TAG, final String message) {
    if (BuildConfig.DEBUG) {
      Log.w(TAG, "SHL_BLONGHO " + message);
    }
  }
}