package com.blongho.shoppinglist.util;

import android.util.Log;

public final class AppLogger {

    private static final boolean debug = false;

    public static void error(final String TAG, final String message) {
        if (debug) {
            Log.e(TAG, "SHL_BLONGHO-> " + message);
        }
    }

    public static void info(final String TAG, final String message) {
        if (debug) {
            Log.i(TAG, "SHL_BLONGHO-> " + message);
        }
    }

    public static void debug(final String TAG, final String message) {
        if (debug) {
            Log.d(TAG, "SHL_BLONGHO-> " + message);
        }
    }

    public static void warn(final String TAG, final String message) {
        if (debug) {
            Log.w(TAG, "SHL_BLONGHO-> " + message);
        }
    }
}