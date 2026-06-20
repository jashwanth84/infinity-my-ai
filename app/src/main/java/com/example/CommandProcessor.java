package com.example;

public class CommandProcessor {

    public enum CommandType {
        OPEN_CAMERA,
        OPEN_GALLERY,
        OPEN_WHATSAPP,
        OPEN_YOUTUBE,
        OPEN_INSTAGRAM,
        FLASHLIGHT_ON,
        FLASHLIGHT_OFF,
        BLUETOOTH_ON,
        BLUETOOTH_OFF,
        WIFI_ON,
        WIFI_OFF,
        INCREASE_BRIGHTNESS,
        DECREASE_BRIGHTNESS,
        MUTE_PHONE,
        PLAY_MUSIC,
        STOP_MUSIC,
        CALL_NAME,
        MESSAGE_NAME,
        OPEN_CONTACTS,
        UNKNOWN
    }

    public static class MatchResult {
        public CommandType type;
        public String argument; // For names e.g. "Rahul", "Mom"

        public MatchResult(CommandType type, String argument) {
            this.type = type;
            this.argument = argument;
        }
    }

    public MatchResult parseTextCommand(String commandText) {
        if (commandText == null) {
            return new MatchResult(CommandType.UNKNOWN, null);
        }

        String query = commandText.toLowerCase().trim();

        // 1. App Launches
        if (query.contains("open camera") || query.startsWith("camera")) {
            return new MatchResult(CommandType.OPEN_CAMERA, null);
        }
        if (query.contains("open gallery") || query.contains("open phot") || query.startsWith("gallery")) {
            return new MatchResult(CommandType.OPEN_GALLERY, null);
        }
        if (query.contains("whatsapp")) {
            return new MatchResult(CommandType.OPEN_WHATSAPP, null);
        }
        if (query.contains("youtube")) {
            return new MatchResult(CommandType.OPEN_YOUTUBE, null);
        }
        if (query.contains("instagram")) {
            return new MatchResult(CommandType.OPEN_INSTAGRAM, null);
        }
        if (query.contains("open contacts") || query.contains("show contacts")) {
            return new MatchResult(CommandType.OPEN_CONTACTS, null);
        }

        // 2. System Hardware toggles
        if (query.contains("on flashlight") || query.contains("flashlight on") || query.contains("torch on") || query.contains("turn on torch")) {
            return new MatchResult(CommandType.FLASHLIGHT_ON, null);
        }
        if (query.contains("off flashlight") || query.contains("flashlight off") || query.contains("torch off") || query.contains("turn off torch")) {
            return new MatchResult(CommandType.FLASHLIGHT_OFF, null);
        }
        if (query.contains("on bluetooth") || query.contains("bluetooth on")) {
            return new MatchResult(CommandType.BLUETOOTH_ON, null);
        }
        if (query.contains("off bluetooth") || query.contains("bluetooth off")) {
            return new MatchResult(CommandType.BLUETOOTH_OFF, null);
        }
        if (query.contains("on wifi") || query.contains("on wi-fi") || query.contains("wifi on") || query.contains("wi-fi on")) {
            return new MatchResult(CommandType.WIFI_ON, null);
        }
        if (query.contains("off wifi") || query.contains("off wi-fi") || query.contains("wifi off") || query.contains("wi-fi off")) {
            return new MatchResult(CommandType.WIFI_OFF, null);
        }

        // 3. Audio / Screen controls
        if (query.contains("increase brightness") || query.contains("up brightness") || query.contains("brighter")) {
            return new MatchResult(CommandType.INCREASE_BRIGHTNESS, null);
        }
        if (query.contains("decrease brightness") || query.contains("down brightness") || query.contains("dimmer")) {
            return new MatchResult(CommandType.DECREASE_BRIGHTNESS, null);
        }
        if (query.contains("mute phone") || query.contains("mute volume") || query.contains("silence")) {
            return new MatchResult(CommandType.MUTE_PHONE, null);
        }
        if (query.contains("play music") || query.contains("start music") || query.contains("resume music")) {
            return new MatchResult(CommandType.PLAY_MUSIC, null);
        }
        if (query.contains("stop music") || query.contains("pause music") || query.contains("stop songs")) {
            return new MatchResult(CommandType.STOP_MUSIC, null);
        }

        // 4. Calls & Messages
        if (query.startsWith("call ") || query.startsWith("dial ")) {
            String target = query.replace("call ", "").replace("dial ", "").trim();
            return new MatchResult(CommandType.CALL_NAME, capitalizeFully(target));
        }
        if (query.startsWith("message ") || query.startsWith("sms ") || query.startsWith("text ")) {
            String target = query.replace("message ", "").replace("sms ", "").replace("text ", "").trim();
            return new MatchResult(CommandType.MESSAGE_NAME, capitalizeFully(target));
        }

        return new MatchResult(CommandType.UNKNOWN, null);
    }

    private String capitalizeFully(String source) {
        if (source == null || source.isEmpty()) return "";
        String[] words = source.split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String w : words) {
            if (w.length() > 0) {
                sb.append(Character.toUpperCase(w.charAt(0)))
                  .append(w.substring(1))
                  .append(" ");
            }
        }
        return sb.toString().trim();
    }
}
