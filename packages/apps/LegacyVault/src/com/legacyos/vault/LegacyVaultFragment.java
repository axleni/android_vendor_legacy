package com.legacyos.vault;

import android.content.ContentResolver;
import android.os.Bundle;
import android.provider.Settings;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.SwitchPreferenceCompat;

public class LegacyVaultFragment extends PreferenceFragmentCompat
        implements Preference.OnPreferenceChangeListener {

    private static final String KEY_CLOCK_SECONDS = "status_bar_clock_seconds";
    private static final String KEY_BATTERY_PERCENT = "status_bar_show_battery_percent";
    private static final String KEY_DOUBLE_TAP_SLEEP = "double_tap_sleep_gesture";
    private static final String KEY_TORCH_POWER = "torch_long_press_power_gesture";

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.legacy_vault_preferences, rootKey);
        ContentResolver resolver = requireContext().getContentResolver();

        bindSystemSwitch(resolver, KEY_CLOCK_SECONDS, 0);
        bindSystemSwitch(resolver, KEY_BATTERY_PERCENT, 1);
        bindSystemSwitch(resolver, KEY_DOUBLE_TAP_SLEEP, 1);
        bindSystemSwitch(resolver, KEY_TORCH_POWER, 0);
    }

    private void bindSystemSwitch(ContentResolver resolver, String key, int defaultValue) {
        SwitchPreferenceCompat pref = findPreference(key);
        if (pref != null) {
            int current = Settings.System.getInt(resolver, key, defaultValue);
            pref.setChecked(current == 1);
            pref.setOnPreferenceChangeListener(this);
        }
    }

    @Override
    public boolean onPreferenceChange(Preference preference, Object newValue) {
        String key = preference.getKey();
        boolean enabled = (Boolean) newValue;
        ContentResolver resolver = requireContext().getContentResolver();

        Settings.System.putInt(resolver, key, enabled ? 1 : 0);
        return true;
    }
}
