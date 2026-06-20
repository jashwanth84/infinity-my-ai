package com.example;

import android.content.Context;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraManager;
import android.os.Build;
import android.util.Log;

public class FlashlightController {
    private static final String TAG = "FlashlightController";
    private final Context context;
    private boolean isFlashOn = false;

    public FlashlightController(Context context) {
        this.context = context;
    }

    public void setFlashlight(boolean turnOn) {
        CameraManager cameraManager = (CameraManager) context.getSystemService(Context.CAMERA_SERVICE);
        if (cameraManager == null) {
            Log.e(TAG, "CameraManager not available on this device.");
            return;
        }
        try {
            String cameraId = cameraManager.getCameraIdList()[0];
            cameraManager.setTorchMode(cameraId, turnOn);
            isFlashOn = turnOn;
            Log.d(TAG, "Flashlight state configured to: " + turnOn);
        } catch (CameraAccessException | ArrayIndexOutOfBoundsException e) {
            Log.e(TAG, "Error changing flashlight state: " + e.getMessage());
        }
    }

    public void toggleFlashlight() {
        setFlashlight(!isFlashOn);
    }
}
