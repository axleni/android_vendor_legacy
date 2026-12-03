package com.legacyos.gamespace;

import android.app.ActivityManager;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.IBinder;
import android.provider.Settings;
import android.view.Choreographer;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ToggleButton;
import java.util.List;
import java.util.Locale;

public class GameOverlayService extends Service {

    private WindowManager windowManager;
    private View panelView;
    private View fpsBadgeView;
    private TextView txtFps;
    private ToggleButton btnDnd;
    private boolean fpsEnabled = false;

    private int frameCount = 0;
    private long lastFpsTimeNs = 0L;

    private final Choreographer.FrameCallback frameCallback = new Choreographer.FrameCallback() {
        @Override
        public void doFrame(long frameTimeNanos) {
            if (!fpsEnabled) return;

            if (lastFpsTimeNs == 0L) {
                lastFpsTimeNs = frameTimeNanos;
            }
            frameCount++;
            long elapsedNs = frameTimeNanos - lastFpsTimeNs;
            if (elapsedNs >= 1_000_000_000L) {
                float fps = (frameCount * 1_000_000_000f) / elapsedNs;
                if (txtFps != null) {
                    txtFps.setText(String.format(Locale.US, "%.0f FPS", fps));
                }
                frameCount = 0;
                lastFpsTimeNs = frameTimeNanos;
            }
            Choreographer.getInstance().postFrameCallback(this);
        }
    };

    @Override
    public void onCreate() {
        super.onCreate();
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        LayoutInflater inflater = LayoutInflater.from(this);

        panelView = inflater.inflate(R.layout.overlay_quick_panel, null);
        fpsBadgeView = inflater.inflate(R.layout.overlay_fps_badge, null);
        txtFps = fpsBadgeView.findViewById(R.id.txt_fps_value);

        final WindowManager.LayoutParams panelParams = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);
        panelParams.gravity = Gravity.TOP | Gravity.END;
        panelParams.x = 24;
        panelParams.y = 180;
        windowManager.addView(panelView, panelParams);

        panelView.setOnTouchListener(new View.OnTouchListener() {
            private int initialX;
            private int initialY;
            private float initialTouchX;
            private float initialTouchY;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        initialX = panelParams.x;
                        initialY = panelParams.y;
                        initialTouchX = event.getRawX();
                        initialTouchY = event.getRawY();
                        return false;

                    case MotionEvent.ACTION_MOVE:
                        float dx = event.getRawX() - initialTouchX;
                        float dy = event.getRawY() - initialTouchY;
                        if (Math.abs(dx) > 10 || Math.abs(dy) > 10) {
                            panelParams.x = Math.max(0, initialX - (int) dx);
                            panelParams.y = Math.max(0, initialY + (int) dy);
                            windowManager.updateViewLayout(panelView, panelParams);
                            return true;
                        }
                        return false;
                }
                return false;
            }
        });

        setupFpsButton();
        setupDndButton();
        setupCleanRamButton();
    }

    private void setupFpsButton() {
        ToggleButton btnFps = panelView.findViewById(R.id.btn_quick_fps);
        boolean initialFps = Settings.System.getInt(
                getContentResolver(), "legacy_game_fps_counter", 0) == 1;
        btnFps.setChecked(initialFps);
        setFpsCounterEnabled(initialFps);

        btnFps.setOnCheckedChangeListener((buttonView, isChecked) -> {
            Settings.System.putInt(
                    getContentResolver(), "legacy_game_fps_counter", isChecked ? 1 : 0);
            setFpsCounterEnabled(isChecked);
        });
    }

    private void setupDndButton() {
        btnDnd = panelView.findViewById(R.id.btn_quick_dnd);
        NotificationManager nm = getSystemService(NotificationManager.class);
        boolean isDndActive = false;

        if (nm != null) {
            int filter = nm.getCurrentInterruptionFilter();
            isDndActive = (filter != NotificationManager.INTERRUPTION_FILTER_ALL);
        }

        btnDnd.setChecked(isDndActive);
        btnDnd.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (nm == null) return;
            if (!nm.isNotificationPolicyAccessGranted()) {
                btnDnd.setChecked(false);
                Toast.makeText(
                        this,
                        "Izinkan akses Do Not Disturb terlebih dahulu",
                        Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                return;
            }

            nm.setInterruptionFilter(isChecked
                    ? NotificationManager.INTERRUPTION_FILTER_PRIORITY
                    : NotificationManager.INTERRUPTION_FILTER_ALL);
            Settings.System.putInt(
                    getContentResolver(), "legacy_game_dnd", isChecked ? 1 : 0);
        });
    }

    private void setupCleanRamButton() {
        Button btnCleanRam = panelView.findViewById(R.id.btn_quick_clean_ram);
        btnCleanRam.setOnClickListener(v -> {
            ActivityManager am = (ActivityManager) getSystemService(ACTIVITY_SERVICE);
            if (am == null) return;

            ActivityManager.MemoryInfo beforeMem = new ActivityManager.MemoryInfo();
            am.getMemoryInfo(beforeMem);
            long beforeAvailMb = beforeMem.availMem / (1024L * 1024L);

            List<ActivityManager.RunningAppProcessInfo> procs = am.getRunningAppProcesses();
            if (procs != null) {
                for (ActivityManager.RunningAppProcessInfo proc : procs) {
                    if (proc.importance > ActivityManager.RunningAppProcessInfo.IMPORTANCE_SERVICE
                            && proc.pkgList != null) {
                        for (String pkg : proc.pkgList) {
                            if (!getPackageName().equals(pkg)) {
                                am.killBackgroundProcesses(pkg);
                            }
                        }
                    }
                }
            }

            ActivityManager.MemoryInfo afterMem = new ActivityManager.MemoryInfo();
            am.getMemoryInfo(afterMem);
            long afterAvailMb = afterMem.availMem / (1024L * 1024L);
            long freedMb = Math.max(0L, afterAvailMb - beforeAvailMb);

            Toast.makeText(
                    this,
                    String.format(Locale.US, "RAM dibersihkan (+%d MB lega)", freedMb),
                    Toast.LENGTH_SHORT).show();
        });
    }

    private void setFpsCounterEnabled(boolean enabled) {
        fpsEnabled = enabled;
        if (enabled) {
            if (fpsBadgeView.getWindowToken() == null) {
                WindowManager.LayoutParams badgeParams = new WindowManager.LayoutParams(
                        WindowManager.LayoutParams.WRAP_CONTENT,
                        WindowManager.LayoutParams.WRAP_CONTENT,
                        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                                | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                        PixelFormat.TRANSLUCENT);
                badgeParams.gravity = Gravity.TOP | Gravity.START;
                badgeParams.x = 24;
                badgeParams.y = 80;
                windowManager.addView(fpsBadgeView, badgeParams);
            } else {
                fpsBadgeView.setVisibility(View.VISIBLE);
            }
            frameCount = 0;
            lastFpsTimeNs = 0L;
            Choreographer.getInstance().postFrameCallback(frameCallback);
        } else {
            Choreographer.getInstance().removeFrameCallback(frameCallback);
            if (fpsBadgeView.getWindowToken() != null) {
                fpsBadgeView.setVisibility(View.GONE);
            }
        }
    }

    @Override
    public void onDestroy() {
        Choreographer.getInstance().removeFrameCallback(frameCallback);
        if (windowManager != null) {
            if (fpsBadgeView != null && fpsBadgeView.getWindowToken() != null) {
                windowManager.removeView(fpsBadgeView);
            }
            if (panelView != null && panelView.getWindowToken() != null) {
                windowManager.removeView(panelView);
            }
        }
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
