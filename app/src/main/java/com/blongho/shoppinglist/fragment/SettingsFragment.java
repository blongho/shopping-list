package com.blongho.shoppinglist.fragment;

import android.app.Activity;
import android.content.SharedPreferences;
import android.content.SharedPreferences.OnSharedPreferenceChangeListener;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.Nullable;
import androidx.navigation.fragment.NavHostFragment;
import androidx.preference.ListPreference;
import androidx.preference.PreferenceFragmentCompat;
import com.blongho.shoppinglist.EntryPoint;
import com.blongho.shoppinglist.R;
import com.blongho.shoppinglist.util.AppLogger;
import com.blongho.shoppinglist.util.PreferenceUtil;
import java.util.Locale;

public class SettingsFragment extends PreferenceFragmentCompat  {

  private final String TAG = "SettingsFragment";

  private OnBackPressedCallback callback = new OnBackPressedCallback(true) {
    @Override
    public void handleOnBackPressed() {
      NavHostFragment.findNavController(requireParentFragment())
          .navigate(R.id.action_global_navigation_shoppinglist_gallery_details);
    }
  };

  @Override
  public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
    setPreferencesFromResource(R.xml.root_preferences, rootKey);

    final ListPreference languagePreference = getPreferenceScreen()
        .findPreference(getString(R.string.pref_key_language));

    if (languagePreference != null) {
      languagePreference.setOnPreferenceChangeListener((preference, newValue) -> {
        final String language = newValue.toString();
        // AppLogger.info(TAG, "Choosen value " + language);
        if (language.equalsIgnoreCase(getString(R.string.swedish))) {
          AppLogger.info(TAG, "onPreferenceChange: in swedish language " + language);
          update("sv");
          return true;
        } else if (language.equalsIgnoreCase(getString(R.string.english))) {
          AppLogger.info(TAG, "onPreferenceChange: in english language " + language);
          update("en");
          return true;
        } else if (language.equalsIgnoreCase(getString(R.string.french))) {
          AppLogger.info(TAG, "onPreferenceChange: in french language " + language);
          update("fr");
          return true;
        }
        requireActivity().recreate();
        return false;

      });
    } else {
      AppLogger.warn(TAG, "Language preferences is null");
    }
  }

  private void update(final String lang) {
    EntryPoint.PREFERENCE.updateString(PreferenceUtil.CURRENT_LANGUAGE, lang);

    Locale locale = new Locale(lang);
    final Resources resources = getResources();
    final Configuration configuration = resources.getConfiguration();
    configuration.setLocale(locale);
    resources.updateConfiguration(configuration, null);
    Activity activity = requireActivity();
    new Handler(Looper.getMainLooper()).post(activity::recreate);
  }

  @Override
  public void onActivityCreated(@Nullable final Bundle savedInstanceState) {
    super.onActivityCreated(savedInstanceState);
    requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(), callback);
  }

  @Override
  public void onCreate(@Nullable final Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
  }

  @Override
  public void onPause() {
    super.onPause();

  }

}
