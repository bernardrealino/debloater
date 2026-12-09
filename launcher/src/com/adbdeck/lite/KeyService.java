package com.adbdeck.lite;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.util.Log;
import android.view.KeyEvent;
import android.view.accessibility.AccessibilityEvent;

/**
 * Keeps the remote's YouTube and Netflix buttons working while Google TV Home is switched off.
 * The TV hands those two buttons to Google TV Home, so with it off nothing happens.
 * This only looks at those two keys; every other key, and the screen content, is left alone.
 */
public class KeyService extends AccessibilityService {
    private static final String TAG = "LiteKeys";
    private static final String GOOGLE_TV_HOME = "com.google.android.apps.tv.launcherx";
    private static final String YOUTUBE = "com.google.android.youtube.tv";
    private static final String NETFLIX = "com.netflix.ninja";

    @Override
    protected boolean onKeyEvent(KeyEvent event) {
        String target;
        if (event.getKeyCode() == KeyEvent.KEYCODE_BUTTON_3) target = YOUTUBE;
        else if (event.getKeyCode() == KeyEvent.KEYCODE_BUTTON_4) target = NETFLIX;
        else return false;
        if (stockHomeOn()) return false; // the TV handles the button itself

        Intent intent = launchIntent(target);
        if (intent == null) return false;
        if (event.getAction() == KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0) {
            try {
                startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            } catch (RuntimeException e) {
                Log.w(TAG, "Could not open " + target, e);
            }
        }
        return true;
    }

    private Intent launchIntent(String pkg) {
        PackageManager pm = getPackageManager();
        if (NETFLIX.equals(pkg)) {
            // The entry point Netflix offers for its remote button.
            Intent key = new Intent("com.netflix.action.NETFLIX_KEY_START").setPackage(pkg);
            if (key.resolveActivity(pm) != null) return key;
        }
        Intent intent = pm.getLeanbackLaunchIntentForPackage(pkg);
        return intent != null ? intent : pm.getLaunchIntentForPackage(pkg);
    }

    private boolean stockHomeOn() {
        try {
            return getPackageManager().getApplicationInfo(GOOGLE_TV_HOME, 0).enabled;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
    }

    @Override
    public void onInterrupt() {
    }
}
