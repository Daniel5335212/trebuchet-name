package io.github.daniel5335212.trebuchet;

import android.app.Activity;
import android.content.SharedPreferences;
import android.view.Window;

import com.android.launcher3.LauncherPrefs;

/** Desfoca o papel de parede atrás do launcher ao abrir a gaveta de apps. */
public final class WindowBlur {
    public static final String KEY_ENABLED = "pref_blur_enabled";
    public static final String KEY_STRENGTH = "pref_blur_strength";
    private static final int DEFAULT_STRENGTH = 50;

    private static int sLastRadius = -1;

    private WindowBlur() {}

    /** @param progress 0 = tela inicial, 1 = gaveta totalmente aberta */
    @SuppressWarnings("deprecation")
    public static void apply(Activity activity, float progress) {
        int radius = 0;
        SharedPreferences prefs = LauncherPrefs.getPrefs(activity);
        if (Capability.supportsBlur() && prefs.getBoolean(KEY_ENABLED, true)
                && activity.getWindowManager().isCrossWindowBlurEnabled()) {
            float density = activity.getResources().getDisplayMetrics().density;
            float strength = prefs.getInt(KEY_STRENGTH, DEFAULT_STRENGTH);
            radius = Math.round(Math.max(0f, Math.min(1f, progress)) * strength * density);
        }
        if (radius == sLastRadius) return;
        sLastRadius = radius;
        Window window = activity.getWindow();
        if (window != null) window.setBackgroundBlurRadius(radius);
    }
}
