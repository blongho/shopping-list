package com.blongho.householdexpenses.util;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Build;
import android.os.LocaleList;
import com.annimon.stream.Collectors;
import com.annimon.stream.Stream;
import com.blongho.householdexpenses.R;
import com.blongho.householdexpenses.model.ShoppingList;
import com.blongho.householdexpenses.viewmodel.ShoppingListViewModel;
import com.yarolegovich.lovelydialog.LovelyChoiceDialog;
import com.yarolegovich.lovelydialog.LovelyChoiceDialog.OnItemSelectedListener;
import es.dmoral.toasty.Toasty;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Currency;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AppUtils {

  private static final boolean debugging = true; // TODO change this to false before sharing the app
  private static final String tag = "com.blongho.household";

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

  public static String getCurrentLocaleLanguage() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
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

  public void chooseShoppingList(Context context, ShoppingListViewModel viewModel) {
    final List<ShoppingList> lists = viewModel.getAllShoppingLists().getValue();
    if (!lists.isEmpty()) {
      List<String> items = Stream.of(lists).map(ShoppingList::getName)
          .collect(Collectors.toList());
      new LovelyChoiceDialog(context)
          .setTopColor(context.getResources().getColor(R.color.colorGood))
          .setTitle(context.getResources().getString(R.string.action_choose_shopping_list))
          .setMessage(context.getString(R.string.info_select_shopping_list))
          .setIcon(R.mipmap.ic_launcher_round)
          .setItems(items, new OnItemSelectedListener<String>() {
            @Override
            public void onItemSelected(final int position, final String item) {
              Toasty.info(context, "Item selected is " + item);
            }
          })
          .setConfirmButtonText(context.getResources().getString(R.string.confirm))
          .show();
    }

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
}