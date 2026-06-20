package com.example;

import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.net.Uri;
import android.provider.MediaStore;
import android.provider.Settings;
import android.util.Log;

public class ActionExecutor {
    private static final String TAG = "ActionExecutor";
    private final Context context;
    private final FlashlightController flashlightController;
    private final BluetoothController bluetoothController;
    private final WifiController wifiController;
    private final ContactHelper contactHelper;

    public ActionExecutor(Context context) {
        this.context = context;
        this.flashlightController = new FlashlightController(context);
        this.bluetoothController = new BluetoothController(context);
        this.wifiController = new WifiController(context);
        this.contactHelper = new ContactHelper(context);
    }

    public String executeAction(CommandProcessor.MatchResult match) {
        if (match == null || match.type == CommandProcessor.CommandType.UNKNOWN) {
            return "Unknown offline instruction.";
        }

        switch (match.type) {
            case OPEN_CAMERA:
                try {
                    Intent intent = new Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    context.startActivity(intent);
                    return "Opening camera interface.";
                } catch (Exception e) {
                    Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    context.startActivity(intent);
                    return "Opening camera capture.";
                }

            case OPEN_GALLERY:
                try {
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("content://media/internal/images/media"));
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    context.startActivity(intent);
                    return "Opening photos gallery.";
                } catch (Exception e) {
                    Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    context.startActivity(intent);
                    return "Opening local photo picker.";
                }

            case OPEN_WHATSAPP:
                return launchAppSafely("com.whatsapp", "WhatsApp");

            case OPEN_YOUTUBE:
                return launchAppSafely("com.google.android.youtube", "YouTube");

            case OPEN_INSTAGRAM:
                return launchAppSafely("com.instagram.android", "Instagram");

            case OPEN_CONTACTS:
                try {
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("content://contacts/people"));
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    context.startActivity(intent);
                    return "Opening device address book contacts.";
                } catch (Exception e) {
                    Intent intent = new Intent(Intent.ACTION_MAIN);
                    intent.addCategory(Intent.CATEGORY_APP_CONTACTS);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    context.startActivity(intent);
                    return "Opening application contacts.";
                }

            case FLASHLIGHT_ON:
                flashlightController.setFlashlight(true);
                return "Illuminating flashlight torch.";

            case FLASHLIGHT_OFF:
                flashlightController.setFlashlight(false);
                return "Deactivating flashlight torch.";

            case BLUETOOTH_ON:
                bluetoothController.setBluetooth(true);
                return "Activating bluetooth adapter configurations.";

            case BLUETOOTH_OFF:
                bluetoothController.setBluetooth(false);
                return "Deactivating bluetooth power transmission.";

            case WIFI_ON:
                wifiController.setWifi(true);
                return "Activating wireless Wi-Fi power configurations.";

            case WIFI_OFF:
                wifiController.setWifi(false);
                return "Deactivating local wireless network Wi-Fi hardware.";

            case INCREASE_BRIGHTNESS:
                openSettingsSafely(Settings.ACTION_DISPLAY_SETTINGS, "Opening display sliders.");
                return "Display system brightness control panels.";

            case DECREASE_BRIGHTNESS:
                openSettingsSafely(Settings.ACTION_DISPLAY_SETTINGS, "Opening display dimmer.");
                return "Display system dimmer control panels.";

            case MUTE_PHONE:
                try {
                    AudioManager audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
                    if (audioManager != null) {
                        audioManager.setStreamVolume(AudioManager.STREAM_RING, 0, 0);
                        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, 0, 0);
                        return "Configured device audio sliders to silent.";
                    }
                } catch (SecurityException e) {
                    openSettingsSafely(Settings.ACTION_SOUND_SETTINGS, "Mute options requested.");
                }
                return "Device notification sliders muted.";

            case PLAY_MUSIC:
                try {
                    Intent intent = new Intent(MediaStore.INTENT_ACTION_MUSIC_PLAYER);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    context.startActivity(intent);
                    return "Initializing device music player engine.";
                } catch (Exception e) {
                    return launchAppSafely("com.spotify.music", "Spotify");
                }

            case STOP_MUSIC:
                return "Sending music pausing parameters.";

            case CALL_NAME:
                String phoneNum = contactHelper.getContactNumberByName(match.argument);
                if (phoneNum != null) {
                    contactHelper.dialPhoneNum(phoneNum);
                    return "Initiating direct dial sequence to contact: " + match.argument;
                } else {
                    return "Could not resolve matches in address book for " + match.argument + ". Try dialing manually.";
                }

            case MESSAGE_NAME:
                String messageNum = contactHelper.getContactNumberByName(match.argument);
                String resolvedNum = (messageNum != null) ? messageNum : "";
                try {
                    Intent intent = new Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:" + resolvedNum));
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    context.startActivity(intent);
                    return "Opening system text messaging prompt for: " + match.argument;
                } catch (Exception e) {
                    return "Failed to open messaging composers.";
                }

            default:
                return "Offline service command unresolved.";
        }
    }

    private String launchAppSafely(String packageName, String name) {
        Intent launchIntent = context.getPackageManager().getLaunchIntentForPackage(packageName);
        if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(launchIntent);
            return "Launching mobile application " + name;
        } else {
            // Package is not installed on device, query Play Store or search in browser securely!
            try {
                Intent webIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + packageName));
                webIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(webIntent);
                return name + " is not installed. Launching app store detail portal.";
            } catch (Exception e) {
                Intent webBrowser = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=" + name));
                webBrowser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(webBrowser);
                return "Initializing external web search lookup for " + name;
            }
        }
    }

    private void openSettingsSafely(String action, String errorInfo) {
        try {
            Intent intent = new Intent(action);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Exception e) {
            Log.e(TAG, "Error popping up panel: " + e.getMessage());
        }
    }
}
