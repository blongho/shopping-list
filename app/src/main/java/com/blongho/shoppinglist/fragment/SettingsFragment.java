package com.blongho.shoppinglist.fragment;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.Nullable;
import androidx.navigation.fragment.NavHostFragment;
import androidx.preference.ListPreference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.SwitchPreference;

import com.blongho.shoppinglist.EntryPoint;
import com.blongho.shoppinglist.R;
import com.blongho.shoppinglist.util.AppLogger;
import com.blongho.shoppinglist.util.AppUtils;
import com.blongho.shoppinglist.util.PreferenceUtil;

public class SettingsFragment extends PreferenceFragmentCompat {

    private static final String TAG = SettingsFragment.class.getSimpleName().toUpperCase();
    private final OnBackPressedCallback callback = new OnBackPressedCallback(true) {
        @Override
        public void handleOnBackPressed() {
            NavHostFragment.findNavController(requireParentFragment())
                    .navigate(R.id.action_global_shoppingListGalleryFragment);
        }
    };

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.root_preferences, rootKey);

        final ListPreference languagePreference = getPreferenceScreen()
                .findPreference(getString(R.string.pref_key_language));
        final ListPreference currencyPreferences =
                getPreferenceScreen().findPreference(getString(R.string.pref_key_currency));

        if (currencyPreferences != null) {
            currencyPreferences.setSummary(EntryPoint.PREFERENCE.getString(PreferenceUtil.DISPLAY_CURRENCY, "USD"));
            currencyPreferences.setOnPreferenceChangeListener((preference, newValue) -> {
                AppLogger.info(TAG, "onPrefernche anchaged to " + newValue);
                final String choice = newValue.toString();
                final String curr = choice.split("-")[0].trim();
                AppLogger.info(TAG, "Current currency symbol " + curr);
                EntryPoint.PREFERENCE.updateString(PreferenceUtil.DISPLAY_CURRENCY, curr);
                Activity activity = requireActivity();
                new Handler(Looper.getMainLooper()).post(activity::recreate);
                return true;
            });
        }
        if (languagePreference != null) {
            final String l = EntryPoint.PREFERENCE.getString(PreferenceUtil.CURRENT_LANGUAGE, "en");
            if (l.equalsIgnoreCase("sv")) {
                languagePreference.setSummary(R.string.swedish);
            } else if (l.equalsIgnoreCase("fr")) {
                languagePreference.setSummary(R.string.french);
            } else {
                languagePreference.setSummary(R.string.english);
            }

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
        // Navigation.findNavController(requireView()).navigateUp();
        final SwitchPreference showCurrency =
                getPreferenceScreen().findPreference(getString(R.string.pref_key_show_currency));
        if (showCurrency != null) {
            boolean current = EntryPoint.PREFERENCE.getBoolean(PreferenceUtil.SHOW_CURRENCY, true);
            if (current) {
                showCurrency.setSummary(getString(R.string.pref_summary_currencies_shown));
            } else {
                showCurrency.setSummary(getString(R.string.pref_summary_currencies_not_shown));
            }
            showCurrency.setOnPreferenceChangeListener((preference, value) -> {
                final boolean checked = Boolean.parseBoolean(value.toString());
                if (checked) {
                    showCurrency.setSummary(getString(R.string.pref_summary_currencies_shown));
                } else {
                    showCurrency.setSummary(getString(R.string.pref_summary_currencies_not_shown));
                }
                EntryPoint.PREFERENCE.updateBoolean(PreferenceUtil.SHOW_CURRENCY, checked);
                return true;
            });

        }
    }

    private void update(final String lang) {
        EntryPoint.PREFERENCE.updateString(PreferenceUtil.CURRENT_LANGUAGE, lang);
        AppUtils.setLocaleDefault(requireContext());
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
