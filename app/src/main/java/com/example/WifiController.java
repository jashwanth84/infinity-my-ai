package com.example;

import android.content.Context;
import android.content.Intent;
import android.net.wifi.WifiManager;
import android.provider.Settings;
import android.util.Log;

public class WifiController {
    private static final String TAG = "WifiController";
    private final Context context;

    public WifiController(Context context) {
        this.context = context;
    }

    public boolean setWifi(boolean turnOn) {
        WifiManager wifiManager = (WifiManager) context.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        if (wifiManager == null) {
            Log.e(TAG, "WifiManager not available.");
            return false;
        }

        try {
            if (turnOn) {
                if (!wifiManager.isWifiEnabled()) {
                    boolean success = wifiManager.setWifiEnabled(true);
                    if (!success) {
                        openWifiSettings();
                    }
                    return true;
                }
            } else {
                if (wifiManager.isWifiEnabled()) {
                    boolean success = wifiManager.setWifiEnabled(false);
                    if (!success) {
                        openWifiSettings();
                    }
                    return true;
                }
            }
        } catch (Exception e) {
            Log.w(TAG, "Failed to directly toggle WiFi, popping up Settings panel instead: " + e.getMessage());
            openWifiSettings();
            return true;
        }
        return false;
    }

    private void openWifiSettings() {
        Intent intent = new Intent(Settings.ACTION_WIFI_SETTINGS);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
    }
}
