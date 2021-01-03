package com.blongho.shoppinglist.util;

import static com.blongho.shoppinglist.util.Constants.ERROR_PATH;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapFactory.Options;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Build.VERSION;
import android.os.Build.VERSION_CODES;
import android.os.Handler;
import android.os.LocaleList;
import android.os.Looper;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import com.blongho.shoppinglist.EntryPoint;
import com.blongho.shoppinglist.R;
import com.blongho.shoppinglist.model.User;
import com.bumptech.glide.Glide;
import com.google.android.material.snackbar.BaseTransientBottomBar.Duration;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.play.core.review.ReviewInfo;
import com.google.android.play.core.review.ReviewManager;
import com.google.android.play.core.review.ReviewManagerFactory;
import com.google.android.play.core.tasks.Task;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserInfo;
import com.google.firebase.database.FirebaseDatabase;
import es.dmoral.toasty.Toasty;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.text.DateFormat;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Currency;
import java.util.Date;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Utils {

  private final static String TAG = Utils.class.getSimpleName().toUpperCase();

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

  @SuppressLint("SimpleDateFormat")
  public static String currentDateTime() {
    return new SimpleDateFormat("yyyyMMdd_HHmmss")
        .format(Calendar.getInstance().getTime());
  }

  public static String dateTimeFormatter(final Date date) {
    final DateFormat formatter =
        DateFormat.getDateTimeInstance(DateFormat.SHORT,
            DateFormat.MEDIUM,
            new Locale(getCurrentLocaleLanguage()));
    return formatter.format(date);
  }

  public static String getCurrentLocaleLanguage() {
    if (VERSION.SDK_INT >= Build.VERSION_CODES.N) {
      return LocaleList.getDefault().get(0).getLanguage();
    } else {
      return Locale.getDefault().getLanguage();
    }
  }

  public static String currentYear() {
    return Calendar.getInstance().get(Calendar.YEAR) + "";
  }

  /*public static String formattedDouble(final double value) {
    final NumberFormat numberFormat = NumberFormat
        .getNumberInstance(new Locale(getCurrentLocaleLanguage()));
    numberFormat.setGroupingUsed(true);
    numberFormat.setMaximumFractionDigits(2);
    return numberFormat.format(value);
  }*/

  public static String formatCurrency(Context context, final double number) {
    if (number == 0) {
      return "";
    }
    boolean showCurrency = EntryPoint.PREFERENCE.getBoolean(PreferenceUtil.SHOW_CURRENCY, true);
    if (showCurrency) {
      String lang = EntryPoint.PREFERENCE.getString(PreferenceUtil.CURRENT_LANGUAGE, "en");
      if (!(lang.equalsIgnoreCase("en") || lang.equalsIgnoreCase("fr") || lang
          .equalsIgnoreCase("sv"))) {
        lang = "en";
      }
      final Locale current = new Locale(lang);
      Locale.setDefault(current);
      AppLogger.info(TAG, current.toLanguageTag());
      NumberFormat numberFormat = NumberFormat.getCurrencyInstance(current);
      final String currency = EntryPoint.PREFERENCE
          .getString(PreferenceUtil.DISPLAY_CURRENCY, "USD");
      numberFormat.setCurrency(Currency.getInstance(currency));
      numberFormat.setMaximumFractionDigits(2);
      return numberFormat.format(number);
    } else {
      final NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.getDefault());
      numberFormat.setMaximumFractionDigits(2);
      return numberFormat.format(number);
    }
  }


  /*public static void getLocale(Context context) {
    final String lang = EntryPoint.PREFERENCE.getString(PreferenceUtil.CURRENT_LANGUAGE, "en");

    Locale locale = new Locale(lang);
    final Resources resources = context.getResources();
    final Configuration configuration = resources.getConfiguration();
    configuration.setLocale(locale);
    resources.updateConfiguration(configuration, null);
  }
*/
  public static void setLocaleDefault(@NonNull final Context context) {
    String lang = EntryPoint.PREFERENCE.getString(PreferenceUtil.CURRENT_LANGUAGE, "en");
    if (!(lang.equalsIgnoreCase("en") || lang.equalsIgnoreCase("fr") || lang
        .equalsIgnoreCase("sv"))) {
      lang = "en";
    }
    final Locale locale = new Locale(lang);
    Locale.setDefault(locale);
    Resources resources = context.getResources();
    Configuration configuration = resources.getConfiguration();
    configuration.setLocale(locale);
    resources.updateConfiguration(configuration, context.getResources().getDisplayMetrics());
    EntryPoint.PREFERENCE
        .updateString(PreferenceUtil.CURRENT_LANGUAGE, lang);
    AppLogger.info(TAG, "setLocale: current language is " + locale.getDisplayName());

  }

  /**
   * Share content
   *
   * @param context     the application context
   * @param textToShare the text to share
   * @param title       the title of the intent
   */
  public static void shareTextToOtherApps(@NonNull final Context context, final String textToShare,
      final String title) {
    Intent sendIntent = new Intent();
    sendIntent.setAction(Intent.ACTION_SEND);
    sendIntent.putExtra(Intent.EXTRA_TEXT, textToShare);
    sendIntent.setType("text/plain");
    try {
      context.startActivity(Intent.createChooser(sendIntent, title));
    } catch (Exception e) {
      AppLogger.error(TAG, "Utils.shareTextToOtherApps failed");
      FirebaseDatabase.getInstance().getReference(ERROR_PATH).push()
          .setValue("Utils.shareTextToOtherApps failed with exception");
    }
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
    return activeNetworkInfo == null || !activeNetworkInfo.isConnected();
  }


  /**
   * Log an error
   * <p>This error message will be sent to the server</p>
   *
   * @param error The error message to log
   */
  public static void logError(final Context context, final String error) {
    if (isNetworkAvailable(context)) {
      FirebaseDatabase.getInstance().getReference(ERROR_PATH).push().setValue(error);
    }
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

  public static String makeGreeting(Context context) {
    final int timeOfDay = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
    if (timeOfDay < 12) {
      return context.getString(R.string.good_morning);
    } else if (timeOfDay > 12 && timeOfDay < 16) {
      return context.getString(R.string.good_afternoon);
    } else {
      return context.getString(R.string.good_evening);
    }
  }

  /**
   * Encodes a bitmap image to string and saves it to the shared preferences
   *
   * @param bitmap A bitmap object
   */
  public static void saveBitmap(final Bitmap bitmap) {
    EntryPoint.AppExecutor.submit(()->{
      ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
      bitmap.compress(Bitmap.CompressFormat.PNG, 100, byteArrayOutputStream);
      byte[] byteArray = byteArrayOutputStream.toByteArray();
      String encoded = Base64.encodeToString(byteArray, Base64.DEFAULT);
      EntryPoint.PREFERENCE.updateString(PreferenceUtil.CURRENT_USER_IMAGE, encoded);
    });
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

  /**
   * Write some content to file
   *
   * @param data     the data
   * @param filename the file name and extension
   * @param context  the context
   */
  public static void writeToFile(final String data, final String filename, Context context) {
    try {
      OutputStreamWriter outputStreamWriter = new OutputStreamWriter(
          context.openFileOutput(filename, Context.MODE_PRIVATE));
      outputStreamWriter.write(data);
      outputStreamWriter.close();
    } catch (IOException e) {
      Log.e("Exception", "File write failed: " + e.toString());
    }
  }

  public static void requestReview(Activity activity) {
    boolean userReview = EntryPoint.PREFERENCE.getBoolean(PreferenceUtil.REVIEW_APP, false);
    AppLogger.info(TAG, "Has user reviewed the app? " + userReview);
    if (!userReview) {
      int openings = EntryPoint.PREFERENCE.getInteger(PreferenceUtil.APP_OPENED, 0);
      if (openings > 1) {
        ReviewManager manager = ReviewManagerFactory.create(activity);
        Task<ReviewInfo> request = manager.requestReviewFlow();
        request.addOnCompleteListener(task -> {
          if (task.isSuccessful()) {
            // We can get the ReviewInfo object
            ReviewInfo reviewInfo = task.getResult();
            Task<Void> flow = manager.launchReviewFlow(activity, reviewInfo);
            flow.addOnCompleteListener(task1 -> AppLogger.info(TAG, "Review completed"));
            //EntryPoint.PREFERENCE.updateBoolean(PreferenceUtil.REVIEW_APP, true);
          } else {
            // There was some problem, continue regardless of the result.
            Toasty.error(activity, R.string.error_sign_in_unknown, Toast.LENGTH_SHORT).show();
          }
        });
      }
      AppLogger.info(TAG, "Number of openings " + openings);
    }
  }

  private Bitmap decode(final String base64encodedData) {
    if (!base64encodedData.isEmpty()) {
      byte[] decodedString = Base64.decode(base64encodedData, Base64.DEFAULT);
      return BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
    }
    return null;
  }


  /**
   * Load image asynchronously
   * @param imageView the image view to receive the image
   */
  public static void LoadImageFromBitmapAsync(final ImageView imageView) {
    EntryPoint.AppExecutor.submit(() -> {
      final Bitmap bitmap = Utils.getCurrentImage();
      if (bitmap != null) {
        new Handler(Looper.getMainLooper()).post(() -> {
          Glide.with(imageView)
              .load(bitmap)
              .into(imageView);
        });
      }
    });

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


  /**
   * Extract a user from a firebase user
   *
   * @param fbUser a Firebase user
   * @return com.blongho.shoppinglist.model.User
   */
  public static User userFromFirebaseUser(final FirebaseUser fbUser) {

    if (fbUser == null) {
      return null;
    }
    User user = new User();
    if (!fbUser.getEmail().isEmpty()) {
      user.setEmail(fbUser.getEmail());
    }
    if (!fbUser.getDisplayName().isEmpty()) {
      user.setName(fbUser.getDisplayName());
    }
    return user;
  }

  public static User getUserFromFirebaseUser(final FirebaseUser user) {
    User appUser = null;
    String name = "";
    String email = "";
    String photoUrl = "";
    ;
    String uid = "";
    String provider = "";
    String phone = "";
    boolean isVerifiedEmail = false;
    if (user != null) {

      for (UserInfo profile : user.getProviderData()) {
        // Id of the provider (ex: google.com)
        String providerId = profile.getProviderId();

        // UID specific to the provider
        uid = profile.getUid();

        // Name, email address, and profile photo Url
        name = profile.getDisplayName();
        email = profile.getEmail();
        final Uri uri = profile.getPhotoUrl();
        if (uri != null) {
          photoUrl = uri.getPath();
        }
        phone = profile.getPhoneNumber();
        isVerifiedEmail = profile.isEmailVerified();
      }
    }
    appUser = new User("", email, phone, photoUrl);
    appUser.setName(name);
    appUser.setUid(uid);
    appUser.setPhoneNumber(phone);
    return appUser;
  }


  /**
   * Make a snakebar with {@link Duration} set to {@link Snackbar#LENGTH_SHORT}
   *
   * @param view     a view in the context
   * @param message  the message to display
   * @param listener an action listener if any
   * @param action   the action string
   */
  public static void makeSnackBar(final View view, final String message,
      @Nullable View.OnClickListener listener, @StringRes int action) {
    if (listener == null) {
      Snackbar.make(view, message, Snackbar.LENGTH_SHORT).show();
    } else {
      Snackbar.make(view, message, Snackbar.LENGTH_LONG).setAction(action, listener)
          .show();
    }
  }

  /**
   * Make a snakebar with {@link Duration} set to {@link Snackbar#LENGTH_SHORT}
   *
   * @param view    a view in the context
   * @param message the message to display
   */
  public static void makeSnackBar(final View view, final String message) {

    Snackbar.make(view, message, Snackbar.LENGTH_SHORT).show();
  }

  /**
   * Make a snackbar with duration
   *
   * @param view     a view in the context
   * @param message  the message to display
   * @param duration the duration of the snackbar @see {@link Duration} for details
   */
  public static void makeSnackBar(final View view, final String message,
      @Duration int duration) {
    Snackbar.make(view, message, duration).show();
  }
}