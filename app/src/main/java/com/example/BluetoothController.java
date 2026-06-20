package com.example;

import android.bluetooth.BluetoothAdapter;
import android.content.Context;
import android.content.Intent;
import android.provider.Settings;
import android.util.Log;

public class BluetoothController {
    private static final String TAG = "BluetoothController";
    private final Context context;

    public BluetoothController(Context context) {
        this.context = context;
    }

    public boolean setBluetooth(boolean turnOn) {
        BluetoothAdapter bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        if (bluetoothAdapter == null) {
            Log.e(TAG, "Bluetooth not supported on this device.");
            return false;
        }

        try {
            if (turnOn) {
                if (!bluetoothAdapter.isEnabled()) {
                    // Pre-android 33 allowed direct enabling, fallback to intent safely
                    boolean success = bluetoothAdapter.enable();
                    if (!success) {
                        openBluetoothSettings();
                    }
                    return true;
                }
            } else {
                if (bluetoothAdapter.isEnabled()) {
                    boolean success = bluetoothAdapter.disable();
                    if (!success) {
                        openBluetoothSettings();
                    }
                    return true;
                }
            }
        } catch (SecurityException e) {
            Log.w(TAG, "Permission deficiency for direct bluetooth toggly, opening settings panel instead: " + e.getMessage());
            openBluetoothSettings();
            return true;
        }
        return false;
    }

    private void openBluetoothSettings() {
        Intent intent = new Intent(Settings.ACTION_BLUETOOTH_SETTINGS);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
    }
}
