package com.blongho.householdexpenses.fragment;

import android.os.Bundle;
import androidx.preference.PreferenceFragmentCompat;
import com.blongho.householdexpenses.R;

public class SettingsFragment extends PreferenceFragmentCompat {

  @Override
  public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
    setPreferencesFromResource(R.xml.root_preferences, rootKey);
  }
}
