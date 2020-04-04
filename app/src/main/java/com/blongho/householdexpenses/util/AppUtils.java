package com.blongho.householdexpenses.util;

import android.annotation.SuppressLint;
import android.util.Log;
import android.util.Patterns;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AppUtils {

  private static final boolean debugging = true; // TODO change this to false before sharing the app
  private static final String tag = "com.blongho.household";

  /**
   * Log some info
   *
   * @param TAG the tag identifying the instance
   * @param message the message to log
   */
  public static void info(final String TAG, final String message) {
    if (debugging) {
      Log.i(tag, TAG + ":" + message);
    }
  }

  /**
   * For debugging
   *
   * @param TAG the tag identifying the instance
   * @param message The message to log
   */
  public static void debug(final String TAG, final String message) {
    if (debugging) {
      Log.d(tag, TAG + ":" + message);
    }
  }

  /**
   * For displaying error messages
   *
   * @param TAG The tag identifying the instance
   * @param message The error message
   */
  public static void error(final String TAG, final String message) {
    if (debugging) {
      Log.e(tag, TAG + ":" + message);
    }
  }

  /**
   * For displaying warning messages
   *
   * @param TAG The tag identifying the instance
   * @param message the warning message
   */
  public static void warn(final String TAG, final String message) {
    if (debugging) {
      Log.w(tag, TAG + ":" + message);
    }
  }

  /**
   * Validate an email before passing processing
   *
   * @param email The email address entered
   * @return true if it matches, false otherwise
   */
  public static boolean isValidEmail(final String email) {
    return Patterns.EMAIL_ADDRESS.matcher(email).matches();
  }

  public static void info(final String message) {
    if (debugging) {
      Log.i("BCL", message);
    }
  }

  /**
   * Validate a password. Conditions for valid password <br>
   * <ul>
   * <li>Be atleast 8 characters long</li>
   * <li>Contain at least one digit.</li>
   * <li>Contain at least one lower case character.</li>
   * <li>Contain at least one upper case character.</li>
   * <li>Contain at least on special character from [ @#$%^&+=!].</li>
   * </ul>
   *
   * @param password The entered password
   * @return true if the conditions above are met
   */
  public static boolean isValidPassword(final String password) {
    final String PASSWORD_PATTERN = "((?=.*[a-z])(?=.*\\d)(?=.*[A-Z])(?=.*[@#$%^&+=!]).{8,40})";
    Pattern pattern;
    Matcher matcher;
    //final String PASSWORD_PATTERN = "^(?=.*[0-9])(?=.*[A-Z])(?=.*[@#$%^&+=!])(?=\\S+$).{8,}$";
    pattern = Pattern.compile(PASSWORD_PATTERN);
    matcher = pattern.matcher(password);

    return matcher.matches();
  }

  public static String generateKey(final String key, final int length) {
    final String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ1234567890";
    StringBuilder salt = new StringBuilder();
    Random rnd = new Random();
    while (salt.length() < length) { // length of the random string.
      int index = (int) (rnd.nextFloat() * chars.length());
      salt.append(chars.charAt(index));
    }
    return key + salt.toString();
  }

  public static String generateItemId(final String prefix, final String owner) {
    StringBuilder salt = new StringBuilder();
    Random rnd = new Random();
    final String ownerWithoutSpace = owner.replaceAll(" ", "");
    final int length = 3;
    while (salt.length() < length) { // length of the random string.
      int index = (int) (rnd.nextFloat() * ownerWithoutSpace.length());
      salt.append(ownerWithoutSpace.charAt(index));
    }
    return (prefix + salt.toString()).toUpperCase();
  }

  @SuppressLint("SimpleDateFormat")
  public static String currentDateTime() {
    return new SimpleDateFormat("yyyyMMdd_HHmmss")
        .format(Calendar.getInstance().getTime());
  }

  public static String currentYear() {
    return Calendar.getInstance().get(Calendar.YEAR) + "";
  }

  public static String toSentenceCase(final String input) {
    StringBuffer stringBuffer = new StringBuffer(input.replace("_", " "));
    Pattern pattern = Pattern.compile("(^|\\.)\\s*(\\w)");
    Matcher matcher = pattern.matcher(stringBuffer);
    while (matcher.find()) {
      stringBuffer.replace(matcher.end() - 1, matcher.end(), matcher.group(2).toUpperCase());
    }

    return stringBuffer.toString();
  }
}