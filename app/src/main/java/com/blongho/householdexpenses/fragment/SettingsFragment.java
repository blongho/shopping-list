package com.blongho.householdexpenses.fragment;

import android.os.Bundle;
import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.Preference.OnPreferenceChangeListener;
import androidx.preference.PreferenceFragmentCompat;
import com.blongho.householdexpenses.R;
import com.blongho.householdexpenses.util.AppUtils;
import com.blongho.householdexpenses.util.AppUtils.AppLogger;

public class SettingsFragment extends PreferenceFragmentCompat implements
    OnPreferenceChangeListener {

  private static final String TAG = "SettingsFragment";
  private ListPreference languagePreference;

  @Override
  public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
    setPreferencesFromResource(R.xml.root_preferences, rootKey);
    languagePreference = findPreference("language");
    if (languagePreference != null) {
      languagePreference.setOnPreferenceChangeListener(this);
    }
  }

  @Override
  public boolean onPreferenceChange(final Preference preference, final Object newValue) {
    if (preference instanceof ListPreference) {
      final String language = (String) newValue.toString().toLowerCase();
      switch (language) {
        case "swedish":
          AppLogger.info(TAG, "onPreferenceChange: in swedish language " + language);
          AppUtils.setLocale(requireContext(), "sv");
          getActivity().runOnUiThread(() -> {
            requireActivity().recreate();
          });
          return true;
        case "english":
          AppLogger.info(TAG, "onPreferenceChange: in english language " + language);
          AppUtils.setLocale(requireContext(), "en");
          getActivity().runOnUiThread(() -> {
            requireActivity().recreate();
          });
          return true;
        case "french":
          AppUtils.setLocale(requireActivity(), "fr");
          getActivity().runOnUiThread(() -> {
            requireActivity().recreate();
          });
          return true;
        default:
          return false;
      }
    }
    return false;
  }

}
