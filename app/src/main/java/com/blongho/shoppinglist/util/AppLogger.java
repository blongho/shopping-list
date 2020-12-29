package com.blongho.shoppinglist.util;

import android.util.Log;
import java.util.Arrays;

/**
 * The type App logger.
 */
public final class AppLogger {

  private static final boolean debug = true;

  /**
   * Error.
   *
   * @param TAG     the tag
   * @param message the message
   */
  public static void error(final String TAG, final String... message) {
    if (debug) {
      Log.e(TAG, "SHL_BLONGHO-> " + Arrays.toString(message));
    }
  }

  /**
   * Info.
   *
   * @param TAG     the tag
   * @param message the message
   */
  public static void info(final String TAG, final String... message) {
    if (debug) {
      Log.i(TAG, "SHL_BLONGHO-> " + Arrays.toString(message));
    }
  }

  /**
   * Debug.
   *
   * @param TAG     the tag
   * @param message the message
   */
  public static void debug(final String TAG, final String... message) {
    if (debug) {
      Log.d(TAG, "SHL_BLONGHO-> " + Arrays.toString(message));
    }
  }

  /**
   * Warn.
   *
   * @param TAG     the tag
   * @param message the message
   */
  public static void warn(final String TAG, final String... message) {
    if (debug) {
      Log.w(TAG, "SHL_BLONGHO-> " + Arrays.toString(message));
    }
  }
}