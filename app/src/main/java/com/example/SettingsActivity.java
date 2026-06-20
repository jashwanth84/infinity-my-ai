package com.example;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.RadioGroup;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

public class SettingsActivity extends AppCompatActivity {

    private PersonalityManager personalityManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        personalityManager = new PersonalityManager(this);

        ImageButton btnBack = findViewById(R.id.btnBack);
        SwitchCompat switchOfflineMode = findViewById(R.id.switchOfflineMode);
        SwitchCompat switchAutoSpeak = findViewById(R.id.switchAutoSpeak);
        SwitchCompat switchWakeWord = findViewById(R.id.switchWakeWord);
        RadioGroup radioGroupPersonality = findViewById(R.id.radioGroupPersonality);

        // Bind initial values from PersonalityManager
        switchOfflineMode.setChecked(personalityManager.isOfflineForced());
        switchAutoSpeak.setChecked(personalityManager.isAutoSpeakEnabled());
        switchWakeWord.setChecked(personalityManager.isWakeWordEnabled());

        switch (personalityManager.getMode()) {
            case GIRLFRIEND:
                radioGroupPersonality.check(R.id.radioGirlfriend);
                break;
            case BOYFRIEND:
                radioGroupPersonality.check(R.id.radioBoyfriend);
                break;
            case NORMAL:
            default:
                radioGroupPersonality.check(R.id.radioNormal);
                break;
        }

        // Apply Listeners
        switchOfflineMode.setOnCheckedChangeListener((buttonView, isChecked) -> 
            personalityManager.setOfflineForced(isChecked)
        );

        switchAutoSpeak.setOnCheckedChangeListener((buttonView, isChecked) -> 
            personalityManager.setAutoSpeakEnabled(isChecked)
        );

        switchWakeWord.setOnCheckedChangeListener((buttonView, isChecked) -> 
            personalityManager.setWakeWordEnabled(isChecked)
        );

        radioGroupPersonality.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.radioGirlfriend) {
                personalityManager.setMode(PersonalityManager.Mode.GIRLFRIEND);
            } else if (checkedId == R.id.radioBoyfriend) {
                personalityManager.setMode(PersonalityManager.Mode.BOYFRIEND);
            } else {
                personalityManager.setMode(PersonalityManager.Mode.NORMAL);
            }
        });

        btnBack.setOnClickListener(v -> finish());
    }
}
