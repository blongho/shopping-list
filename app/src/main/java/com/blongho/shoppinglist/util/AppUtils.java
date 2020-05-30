package com.blongho.shoppinglist.util;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapFactory.Options;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Build.VERSION;
import android.os.Build.VERSION_CODES;
import android.os.LocaleList;
import android.util.Base64;
import android.widget.ImageView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RawRes;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import com.blongho.shoppinglist.EntryPoint;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.text.DateFormat;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Currency;
import java.util.Date;
import java.util.Locale;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AppUtils {

  private static final String TAG = "com.blongho.shoppinglist.AppUtils";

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

  public static boolean isValidEmail(final String email) {
    Pattern pattern;
    Matcher matcher;
    final String EMAIL_PATTERN = "^[_A-Za-z0-9-]+(\\.[_A-Za-z0-9-]+)*@[A-Za-z0-9]+(\\.[A-Za-z0-9]+)*(\\.[A-Za-z]{2,})$";
    pattern = Pattern.compile(EMAIL_PATTERN);
    matcher = pattern.matcher(email);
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

  /*
  public static String dateTime(final Date date) {
    SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", new Locale(getCurrentLocaleLanguage()));
    return formatter.format(date.getTime());
  }
   */
  public static String dateTimeFormatter(final Date date) {
    final DateFormat formatter =
        DateFormat.getDateTimeInstance(DateFormat.SHORT,
            DateFormat.MEDIUM,
            new Locale(getCurrentLocaleLanguage()));
    return formatter.format(date);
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

  public static String getCurrentLocaleLanguage() {
    if (VERSION.SDK_INT >= Build.VERSION_CODES.N) {
      return LocaleList.getDefault().get(0).getLanguage();
    } else {
      return Locale.getDefault().getLanguage();
    }
  }

  public static String formattedDouble(final double value) {
    final NumberFormat numberFormat = NumberFormat
        .getNumberInstance(new Locale(getCurrentLocaleLanguage()));
    numberFormat.setGroupingUsed(true);
    numberFormat.setMaximumFractionDigits(2);
    return numberFormat.format(value);
  }

  public static String currencySymbol(Context context) {
    final Locale current = context.getResources().getConfiguration().locale;
    final Currency currency = Currency.getInstance(current);
    return currency.getSymbol();
  }

  public static String formatCurrency(Context context, final double number) {
    final Locale current = context.getResources().getConfiguration().locale;
    NumberFormat numberFormat = NumberFormat.getCurrencyInstance(current);
    numberFormat.setMaximumFractionDigits(2);
    return numberFormat.format(number);
  }


  public static void setLocale(Context context, @Nullable final String lang) {
    Locale locale = null;
    if (lang == null) {
      locale = new Locale(getCurrentLocaleLanguage());
    } else {
      locale = new Locale(lang.toLowerCase());
    }
    final Resources resources = context.getResources();
    final Configuration configuration = resources.getConfiguration();
    configuration.setLocale(locale);
    resources.updateConfiguration(configuration, null);
    AppLogger.info(TAG, "setLocale: current language is " + lang);
    EntryPoint.PREFERENCE.updateString(PreferenceUtil.CURRENT_LANGUAGE, lang);
  }

  public static void shareTextToOtherApps(@NonNull Context context, final String textToShare,
      final String title) {
    Intent sendIntent = new Intent();
    sendIntent.setAction(Intent.ACTION_SEND);
    sendIntent.putExtra(Intent.EXTRA_TEXT, textToShare);
    sendIntent.setType("text/plain");

    context.startActivity(Intent.createChooser(sendIntent, title));
  }

  /**
   * Check if there is network (internet) connection
   *
   * @param context The application context
   * @return true if there is network
   */
  public static boolean isNetworkAvailable(Context context) {
    ConnectivityManager connectivityManager
        = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
    NetworkInfo activeNetworkInfo = connectivityManager.getActiveNetworkInfo();
    return activeNetworkInfo != null && activeNetworkInfo.isConnected();
  }


  public static String getDeviceInfo() {
    final String manufacturer = Build.MANUFACTURER;
    final String brand = Build.BRAND;
    final String model = Build.MODEL;
    final String os = VERSION.SDK_INT + "";
    return "Manufacturer " + manufacturer
        + "\nBrand    " + brand
        + "\nModel    " + model
        + "\nAPI       " + os;
  }

  /**
   * Display a 'nice' duration pased
   *
   * @param date the time since event occurred
   * @return a string with the difference in time passed.
   */
  public static String timeAgo(final Date date) {
    final int SECOND_MILLIS = 1000;
    final int MINUTE_MILLIS = 60 * SECOND_MILLIS;
    final int HOUR_MILLIS = 60 * MINUTE_MILLIS;
    final int DAY_MILLIS = 24 * HOUR_MILLIS;

    final long time = date.getTime();

    long now = System.currentTimeMillis();
    if (time > now || time <= 0) {
      return null;
    }

    final long diff = now - time;

    if (diff < MINUTE_MILLIS) {
      return "just now";
    } else if (diff < 2 * MINUTE_MILLIS) {
      return "a minute ago";
    } else if (diff < 50 * MINUTE_MILLIS) {
      return diff / MINUTE_MILLIS + " minutes ago";
    } else if (diff < 90 * MINUTE_MILLIS) {
      return "an hour ago";
    } else if (diff < 24 * HOUR_MILLIS) {
      return diff / HOUR_MILLIS + " hours ago";
    } else if (diff < 48 * HOUR_MILLIS) {
      return "yesterday";
    } else {
      return diff / DAY_MILLIS + " days ago";
    }
  }

  /**
   * Encodes a bitmap image to string and saves it to the shared preferences
   *
   * @param bitmap A bitmap object
   */
  public static void saveBitmap(final Bitmap bitmap) {
    ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
    bitmap.compress(Bitmap.CompressFormat.PNG, 100, byteArrayOutputStream);
    byte[] byteArray = byteArrayOutputStream.toByteArray();
    String encoded = Base64.encodeToString(byteArray, Base64.DEFAULT);
    EntryPoint.PREFERENCE.updateString(PreferenceUtil.CURRENT_USER_IMAGE, encoded);
  }

  /*
    Get the current user image (String) from shared preferences and covert to Bitmap
   */
  private static Bitmap getCurrentImage() {
    final String base64encodedData = EntryPoint.PREFERENCE
        .getString(PreferenceUtil.CURRENT_USER_IMAGE,
            "");
    if (!base64encodedData.isEmpty()) {
      byte[] decodedString = Base64.decode(base64encodedData, Base64.DEFAULT);
      return BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
    }
    return null;
  }

  private Bitmap decode(final String base64encodedData) {
    if (!base64encodedData.isEmpty()) {
      byte[] decodedString = Base64.decode(base64encodedData, Base64.DEFAULT);
      return BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
    }
    return null;
  }

  /**
   * Load the user profile image asynchronously
   */
  public static class LoadImageFromBitmapAsync extends AsyncTask<ImageView, Bitmap, Bitmap> {

    private WeakReference<ImageView> imageView; // Use WeakReference to prevent context leak

    public LoadImageFromBitmapAsync() {
    }

    @Override
    protected Bitmap doInBackground(final ImageView... imageViews) {
      imageView = new WeakReference<>(imageViews[0]);
      final Bitmap bitmap = AppUtils.getCurrentImage();
      publishProgress(bitmap);
      return bitmap;
    }

    @Override
    protected void onPostExecute(final Bitmap bitmap) {
      if (bitmap != null) {
        imageView.get().setImageBitmap(bitmap);
      }
    }
  }

  public static class EncodeImage extends Worker {

    public static final String IMAGE_URL = "image_url";

    public EncodeImage(@NonNull final Context context,
        @NonNull final WorkerParameters workerParams) {
      super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
      AppLogger.info(getClass().getCanonicalName(),
          "Doing work for ");
      if (VERSION.SDK_INT >= VERSION_CODES.N) {
        getTags().forEach(System.out::println);
      }
      final String imageurl = getInputData().getString(IMAGE_URL);
      Options options = new Options();
      // downsizing image as it throws OutOfMemory Exception for larger
      // images
      options.inSampleSize = 8;
      final Bitmap bitmap = BitmapFactory.decodeFile(imageurl, options);
      saveBitmap(bitmap);
      return Result.success();
    }
  }


  public static class PersistImageAsync extends AsyncTask<Bitmap, Void, Void> {

    @Override
    protected Void doInBackground(final Bitmap... bitmaps) {
      if (bitmaps.length > 0) {
        AppUtils.saveBitmap(bitmaps[0]);
      }
      return null;
    }
  }


  /**
   * Read contents from a file in the raw directory
   *
   * @param context the application context
   * @param resourceID the file name. The file should should be saved inside the raw folder
   * @return a string the content as a string
   * <p>
   * NB: Call this method in a separate thread if calling from the main thread
   **/
  public final static String readFromAssets(@NonNull final Context context,
      @RawRes final int resourceID) {
    BufferedReader bufferedReader = null;
    try {
      final InputStream is = context.getResources().openRawResource(resourceID);
      bufferedReader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
      int read;

      final StringBuilder stringBuffer = new StringBuilder();

      final char[] charsRead = new char[1024];
      while ((read = bufferedReader.read(charsRead)) != -1) {
        stringBuffer.append(charsRead, 0, read);
      }
      return stringBuffer.toString();

    } catch (IOException ex) {
      AppLogger.error(TAG, ex.getMessage());
      return null;
    } finally {
      if (bufferedReader != null) {
        try {
          bufferedReader.close();
        } catch (IOException e) {
          e.printStackTrace();
        }
      }
    }
  }
}