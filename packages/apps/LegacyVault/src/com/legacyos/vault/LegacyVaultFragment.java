package com.legacyos.vault;

import android.content.ContentResolver;
import android.os.Bundle;
import android.provider.Settings;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.SwitchPreferenceCompat;

public class LegacyVaultFragment extends PreferenceFragmentCompat
        implements Preference.OnPreferenceChangeListener {

    private static final String ARG_SECTION = "section";
    private static final String SECTION_MAIN = "main";
    private static final String SECTION_UI = "ui";
    private static final String SECTION_STATUSBAR = "statusbar";
    private static final String SECTION_QS_LS = "qs_ls";

    public static LegacyVaultFragment newInstance(String section) {
        LegacyVaultFragment fragment = new LegacyVaultFragment();
        Bundle args = new Bundle();
        args.putString(ARG_SECTION, section);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        String section = getArguments() != null
                ? getArguments().getString(ARG_SECTION, SECTION_MAIN)
                : SECTION_MAIN;

        switch (section) {
            case SECTION_UI:
                setPreferencesFromResource(R.xml.pref_neo_legacy_ui, rootKey);
                bindSwitch("legacy_brass_highlight_cards", 1);
                bindSwitch("legacy_tactile_haptics", 1);
                break;

            case SECTION_STATUSBAR:
                setPreferencesFromResource(R.xml.legacy_vault_preferences, rootKey);
                bindSwitch("status_bar_clock_seconds", 0);
                bindSwitch("status_bar_show_battery_percent", 1);
                bindSwitch("double_tap_sleep_gesture", 1);
                bindSwitch("torch_long_press_power_gesture", 0);
                break;

            case SECTION_QS_LS:
                setPreferencesFromResource(R.xml.pref_qs_lockscreen, rootKey);
                bindSwitch("qs_show_brightness_slider", 1);
                bindSwitch("lockscreen_show_battery_info", 1);
                break;

            case SECTION_MAIN:
            default:
                setPreferencesFromResource(R.xml.legacy_vault_main_menu, rootKey);
                bindNav("nav_neo_legacy_ui", SECTION_UI);
                bindNav("nav_statusbar", SECTION_STATUSBAR);
                bindNav("nav_qs", SECTION_QS_LS);
                bindNav("nav_lockscreen", SECTION_QS_LS);
                break;
        }
    }

    private void bindNav(String key, String targetSection) {
        Preference pref = findPreference(key);
        if (pref != null) {
            pref.setOnPreferenceClickListener(clicked -> {
                if (getActivity() != null) {
                    getActivity().getSupportFragmentManager()
                            .beginTransaction()
                            .replace(R.id.vault_fragment_container, newInstance(targetSection))
                            .addToBackStack(targetSection)
                            .commit();
                }
                return true;
            });
        }
    }

    private void bindSwitch(String key, int defaultValue) {
        SwitchPreferenceCompat pref = findPreference(key);
        if (pref != null) {
            ContentResolver resolver = requireContext().getContentResolver();
            int val = Settings.System.getInt(resolver, key, defaultValue);
            pref.setChecked(val == 1);
            pref.setOnPreferenceChangeListener(this);
        }
    }

    @Override
    public boolean onPreferenceChange(Preference preference, Object newValue) {
        ContentResolver resolver = requireContext().getContentResolver();
        boolean enabled = (Boolean) newValue;
        Settings.System.putInt(resolver, preference.getKey(), enabled ? 1 : 0);
        return true;
    }
}
q
