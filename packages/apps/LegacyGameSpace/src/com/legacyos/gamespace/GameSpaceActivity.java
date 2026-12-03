package com.legacyos.gamespace;

import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.BatteryManager;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.RadioGroup;
import android.widget.Switch;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class GameSpaceActivity extends AppCompatActivity {

    private TextView txtTelemetry;

    private final BroadcastReceiver batteryReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            int level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            int tempTenths = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0);
            float tempC = tempTenths / 10.0f;
            txtTelemetry.setText(String.format(Locale.US, "BAT %d%% | %.1f°C", level, tempC));
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game_space);

        txtTelemetry = findViewById(R.id.txt_hud_telemetry);
        RecyclerView recyclerGames = findViewById(R.id.recycler_games);
        RadioGroup groupPerf = findViewById(R.id.group_perf_mode);
        Switch switchDnd = findViewById(R.id.switch_dnd_game);

        recyclerGames.setLayoutManager(
                new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        recyclerGames.setAdapter(new GameAdapter(this, loadInstalledGames()));

        // Simpan profil performa ke Settings.System agar bisa dibaca init/kernel trigger
        groupPerf.setOnCheckedChangeListener((group, checkedId) -> {
            int profile = 1; // 0: Hemat, 1: Seimbang, 2: Pro Gamer
            if (checkedId == R.id.mode_powersave) profile = 0;
            else if (checkedId == R.id.mode_pro) profile = 2;
            Settings.System.putInt(getContentResolver(), "legacy_game_perf_profile", profile);
        });

        // Aktifkan/matikan Do Not Disturb saat tombol digeser
        switchDnd.setOnCheckedChangeListener((buttonView, isChecked) -> {
            NotificationManager nm = getSystemService(NotificationManager.class);
            if (nm != null && nm.isNotificationPolicyAccessGranted()) {
                nm.setInterruptionFilter(isChecked
                        ? NotificationManager.INTERRUPTION_FILTER_PRIORITY
                        : NotificationManager.INTERRUPTION_FILTER_ALL);
            }
            Settings.System.putInt(getContentResolver(), "legacy_game_dnd", isChecked ? 1 : 0);
        });
    }

    private List<GameItem> loadInstalledGames() {
        List<GameItem> games = new ArrayList<>();
        PackageManager pm = getPackageManager();
        for (ApplicationInfo app : pm.getInstalledApplications(0)) {
            if ((app.flags & ApplicationInfo.FLAG_IS_GAME) != 0
                    || app.category == ApplicationInfo.CATEGORY_GAME) {
                games.add(new GameItem(
                        app.loadLabel(pm).toString(),
                        app.packageName,
                        app.loadIcon(pm)));
            }
        }
        return games;
    }

    @Override
    protected void onResume() {
        super.onResume();
        registerReceiver(batteryReceiver, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
    }

    @Override
    protected void onPause() {
        super.onPause();
        unregisterReceiver(batteryReceiver);
    }
}
