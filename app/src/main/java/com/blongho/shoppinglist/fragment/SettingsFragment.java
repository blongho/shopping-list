package com.blongho.shoppinglist.fragment;

import android.os.Bundle;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.Nullable;
import androidx.navigation.fragment.NavHostFragment;
import androidx.preference.ListPreference;
import androidx.preference.PreferenceFragmentCompat;
import com.annimon.stream.Stream;
import com.blongho.shoppinglist.R;
import com.blongho.shoppinglist.util.AppLogger;
import com.blongho.shoppinglist.util.AppUtils;
import java.util.Arrays;
import java.util.List;

public class SettingsFragment extends PreferenceFragmentCompat {

  private final String TAG = "SettingsFragment";
  private final List<String> SV = Arrays.asList("Swedish", "Svenska", "Suédois");
  private final List<String> EN = Arrays.asList("English", "Engelska", "Anglais");
  private final List<String> FR = Arrays.asList("French", "Franska", "Français");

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
    final ListPreference languagePreference = findPreference("language");
    if (languagePreference != null) {
      languagePreference.setOnPreferenceChangeListener((preference, newValue) -> {
        final String language = newValue.toString();
        AppLogger.info(TAG, "Choosen value " + language);
        if (Stream.of(SV).anyMatch(s -> s.contentEquals(language))) {
          preference.setKey(language);
          AppLogger.info(TAG, "onPreferenceChange: in swedish language " + language);
          AppUtils.setLocale(requireContext(), "sv");
          requireActivity().runOnUiThread(() -> {
            requireActivity().recreate();
          });
          return true;
        } else if (Stream.of(EN).anyMatch(s -> s.contentEquals(language))) {
          preference.setKey(language);
          AppLogger.info(TAG, "onPreferenceChange: in english language " + language);
          AppUtils.setLocale(requireContext(), "en");
          requireActivity().runOnUiThread(() -> {
            requireActivity().recreate();
          });
          return true;
        } else if (Stream.of(FR).anyMatch(s -> s.contentEquals(language))) {
          preference.setKey(language);
          AppLogger.info(TAG, "onPreferenceChange: in french language " + language);
          AppUtils.setLocale(requireActivity(), "fr");
          requireActivity().runOnUiThread(() -> {
            requireActivity().recreate();
          });
          return true;
        }
        return false;
      });
    }
  }

  @Override
  public void onActivityCreated(@Nullable final Bundle savedInstanceState) {
    super.onActivityCreated(savedInstanceState);
    requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(), callback);
  }

}
