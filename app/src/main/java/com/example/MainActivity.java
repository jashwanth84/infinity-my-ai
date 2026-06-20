package com.example;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.databinding.ActivityMainBinding;
import com.example.databinding.BottomsheetModesBinding;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements VoiceRecognizerManager.VoiceListener {

    private ActivityMainBinding binding;
    
    private PermissionManager permissionManager;
    private PersonalityManager personalityManager;
    private VoiceRecognizerManager voiceRecognizerManager;
    private TTSManager ttsManager;
    private CommandProcessor commandProcessor;
    private ActionExecutor actionExecutor;
    private AIChatManager aiChatManager;

    private List<ChatAdapter.ChatItem> chatList;
    private ChatAdapter chatAdapter;

    private boolean isAILoading = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialize Managers and Controllers
        permissionManager = new PermissionManager(this);
        personalityManager = new PersonalityManager(this);
        voiceRecognizerManager = new VoiceRecognizerManager(this, this);
        ttsManager = new TTSManager(this);
        commandProcessor = new CommandProcessor();
        actionExecutor = new ActionExecutor(this);
        aiChatManager = new AIChatManager(personalityManager);

        // Setup Chat history list
        chatList = new ArrayList<>();
        chatAdapter = new ChatAdapter(chatList);
        binding.chatRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.chatRecyclerView.setAdapter(chatAdapter);

        // Direct standard greetings
        addChatItem(false, "Welcome, I am AstraVoice. Your Offline/Online Assistant is fully operational. How can I facilitate your device automation goals?");

        // Synchronize display UI states
        syncUIStates();

        // Check & request runtime permissions dynamically
        if (!permissionManager.hasAllPermissions()) {
            showPermissionExplanationDialog();
        }

        // Apply Click Listeners for settings, sliders, mic
        binding.btnSettings.setOnClickListener(v -> {
            Intent intent = new Intent(this, SettingsActivity.class);
            startActivity(intent);
        });

        binding.btnMic.setOnClickListener(v -> {
            if (!permissionManager.hasAllPermissions()) {
                permissionManager.requestPermissions(this);
                return;
            }
            toggleVoiceListening();
        });

        binding.btnTextToSpeechToggle.setOnClickListener(v -> {
            boolean autoSpeakState = !personalityManager.isAutoSpeakEnabled();
            personalityManager.setAutoSpeakEnabled(autoSpeakState);
            Toast.makeText(this, "Autospeak: " + (autoSpeakState ? "Enabled" : "Disabled"), Toast.LENGTH_SHORT).show();
            syncUIStates();
        });

        binding.btnModeSelectMenu.setOnClickListener(v -> {
            openVoiceCustomizationBS();
        });

        // Mode switches from main view
        binding.btnModeNormal.setOnClickListener(v -> selectPersonality(PersonalityManager.Mode.NORMAL));
        binding.btnModeGirlfriend.setOnClickListener(v -> selectPersonality(PersonalityManager.Mode.GIRLFRIEND));
        binding.btnModeBoyfriend.setOnClickListener(v -> selectPersonality(PersonalityManager.Mode.BOYFRIEND));

        // Click listeners on suggestions
        binding.suggest1.setOnClickListener(v -> executeSuggestion("Turn on Flashlight"));
        binding.suggest2.setOnClickListener(v -> executeSuggestion("Open YouTube"));
        binding.suggest3.setOnClickListener(v -> executeSuggestion("Turn on WiFi"));
        binding.suggest4.setOnClickListener(v -> executeSuggestion("Hello AstraVoice, how are you today?"));
    }

    private void toggleVoiceListening() {
        ttsManager.stop();
        if (binding.audioVisualizer.getVisibility() == View.VISIBLE) {
            voiceRecognizerManager.stopListening();
            setVisualState(AudioVisualizerView.State.IDLE, "Listening halted.");
        } else {
            voiceRecognizerManager.startListening();
            setVisualState(AudioVisualizerView.State.LISTENING, "Initiating speech listener...");
        }
    }

    private void executeSuggestion(String queryText) {
        addChatItem(true, queryText);
        processIncomingQuery(queryText);
    }

    private void selectPersonality(PersonalityManager.Mode mode) {
        personalityManager.setMode(mode);
        aiChatManager.clearHistory();
        syncUIStates();
        String name = personalityManager.getSenderName();
        addChatItem(false, "System Personality modified. Conversing as " + name + ". Memory initialized.");
        
        // Vocalize introduction safely in new personality
        if (personalityManager.isAutoSpeakEnabled()) {
            if (mode == PersonalityManager.Mode.GIRLFRIEND) {
                speakSafely("Hello darling! Aria at your service. Tell me, how can I make you smile today?");
            } else if (mode == PersonalityManager.Mode.BOYFRIEND) {
                speakSafely("Hey! It's Kael here. Tell me what's on your mind. I've got your back!");
            } else {
                speakSafely("AstraVoice professional voice core active.");
            }
        }
    }

    private void syncUIStates() {
        // Toggle online / offline status badge
        if (personalityManager.isOfflineForced()) {
            binding.statusBadge.setText("LOCAL OFFLINE");
            binding.statusBadge.setTextColor(getColor(R.color.neon_pink));
            binding.statusDot.setBackgroundResource(R.drawable.bg_mic_button);
        } else {
            binding.statusBadge.setText("GEMINI ONLINE");
            binding.statusBadge.setTextColor(getColor(R.color.neon_cyan));
            binding.statusDot.setBackgroundResource(R.drawable.bg_mic_listening);
        }

        // Configure active personality selections
        binding.btnModeNormal.setBackgroundResource(R.drawable.bg_mode_button_unselected);
        binding.btnModeGirlfriend.setBackgroundResource(R.drawable.bg_mode_button_unselected);
        binding.btnModeBoyfriend.setBackgroundResource(R.drawable.bg_mode_button_unselected);

        switch (personalityManager.getMode()) {
            case GIRLFRIEND:
                binding.btnModeGirlfriend.setBackgroundResource(R.drawable.bg_mode_button_selected);
                binding.txtVoiceMode.setText("[Sweet Girlfriend Mode Aria ❤]");
                binding.txtVoiceMode.setTextColor(getColor(R.color.neon_pink));
                binding.audioVisualizer.setColors(getColor(R.color.neon_pink), 0xFFD500F9);
                break;
            case BOYFRIEND:
                binding.btnModeBoyfriend.setBackgroundResource(R.drawable.bg_mode_button_selected);
                binding.txtVoiceMode.setText("[Friendly Boyfriend Mode Kael 💙]");
                binding.txtVoiceMode.setTextColor(getColor(R.color.neon_cyan));
                binding.audioVisualizer.setColors(getColor(R.color.neon_cyan), 0xFF2979FF);
                break;
            case NORMAL:
            default:
                binding.btnModeNormal.setBackgroundResource(R.drawable.bg_mode_button_selected);
                binding.txtVoiceMode.setText("[Professional Companion 🤖]");
                binding.txtVoiceMode.setTextColor(getColor(R.color.text_secondary));
                binding.audioVisualizer.setColors(getColor(R.color.neon_cyan), 0xFF9D00FF);
                break;
        }

        // Match TTS speed and pitch
        ttsManager.setVoiceParams(personalityManager.getPitch(), personalityManager.getSpeed());

        // Toggle tts mic selection indicator icon tint
        if (personalityManager.isAutoSpeakEnabled()) {
            binding.btnTextToSpeechToggle.setColorFilter(getColor(R.color.neon_purple));
        } else {
            binding.btnTextToSpeechToggle.setColorFilter(getColor(R.color.text_muted));
        }
    }

    private void setVisualState(AudioVisualizerView.State state, String statusText) {
        binding.txtStatus.setText(statusText);
        binding.audioVisualizer.setState(state);

        if (state == AudioVisualizerView.State.LISTENING) {
            binding.audioVisualizer.setVisibility(View.VISIBLE);
            binding.btnMic.setBackgroundResource(R.drawable.bg_mic_listening);
            binding.viewPulse1.setVisibility(View.VISIBLE);
        } else if (state == AudioVisualizerView.State.SPEAKING) {
            binding.audioVisualizer.setVisibility(View.VISIBLE);
            binding.btnMic.setBackgroundResource(R.drawable.bg_mic_button);
            binding.viewPulse1.setVisibility(View.GONE);
        } else {
            binding.audioVisualizer.setVisibility(View.GONE);
            binding.btnMic.setBackgroundResource(R.drawable.bg_mic_button);
            binding.viewPulse1.setVisibility(View.GONE);
        }
    }

    private void processIncomingQuery(String query) {
        if (query == null || query.trim().isEmpty()) return;

        // Route priorities:
        // Always attempt system control keyword parsers first to ensure lightning-fast local latency
        CommandProcessor.MatchResult matchResult = commandProcessor.parseTextCommand(query);

        if (matchResult.type != CommandProcessor.CommandType.UNKNOWN) {
            // Execution locally (Offline Capability Priority)
            String executionResult = actionExecutor.executeAction(matchResult);
            addChatItem(false, executionResult);
            
            // Record local query and output in AI history to preserve session context
            aiChatManager.addMessage("user", query);
            aiChatManager.addMessage("model", executionResult);
            
            speakSafely(executionResult);
            setVisualState(AudioVisualizerView.State.IDLE, "Command executed successfully.");
            return;
        }

        // If no local offline command matches, check if we are forced offline
        if (personalityManager.isOfflineForced()) {
            String fallbackText = "Sorry, that instruction matches no native local automation rules, and we are currently working in forced offline mode.";
            addChatItem(false, fallbackText);
            
            // Record fallback response to session history
            aiChatManager.addMessage("user", query);
            aiChatManager.addMessage("model", fallbackText);
            
            speakSafely(fallbackText);
            setVisualState(AudioVisualizerView.State.IDLE, "Forced offline fallback triggered.");
            return;
        }

        // Route to online intelligent conversation with Gemini AI!
        isAILoading = true;
        setVisualState(AudioVisualizerView.State.SPEAKING, "Contacting Astra Core...");
        
        aiChatManager.sendPrompt(query, new AIChatManager.ChatCallback() {
            @Override
            public void onSuccess(String responseText) {
                isAILoading = false;
                runOnUiThread(() -> {
                    addChatItem(false, responseText);
                    speakSafely(responseText);
                    setVisualState(AudioVisualizerView.State.IDLE, "AI response generated.");
                });
            }

            @Override
            public void onError(String errorMessage) {
                isAILoading = false;
                runOnUiThread(() -> {
                    addChatItem(false, "System Failure: " + errorMessage);
                    speakSafely("Connection to online intelligence failed.");
                    setVisualState(AudioVisualizerView.State.IDLE, "API Call Failed.");
                });
            }
        });
    }

    private void speakSafely(String text) {
        if (personalityManager.isAutoSpeakEnabled()) {
            setVisualState(AudioVisualizerView.State.SPEAKING, "Synthesizing answer...");
            ttsManager.speak(text, () -> runOnUiThread(() -> {
                setVisualState(AudioVisualizerView.State.IDLE, "Vocalization complete.");
            }));
        }
    }

    private void addChatItem(boolean isUser, String message) {
        String senderName = isUser ? "You" : personalityManager.getSenderName();
        chatList.add(new ChatAdapter.ChatItem(isUser, senderName, message));
        chatAdapter.notifyItemInserted(chatList.size() - 1);
        binding.chatRecyclerView.scrollToPosition(chatList.size() - 1);
    }

    private void showPermissionExplanationDialog() {
        BottomSheetDialog dialog = new BottomSheetDialog(this, R.style.CustomBottomSheetDialogTheme);
        View view = getLayoutInflater().inflate(R.layout.dialog_permission, null);
        dialog.setContentView(view);
        
        view.findViewById(R.id.btnPermissionCancel).setOnClickListener(v -> dialog.dismiss());
        view.findViewById(R.id.btnPermissionGrant).setOnClickListener(v -> {
            dialog.dismiss();
            permissionManager.requestPermissions(this);
        });
        
        dialog.show();
    }

    private void openVoiceCustomizationBS() {
        BottomSheetDialog bs = new BottomSheetDialog(this, R.style.CustomBottomSheetDialogTheme);
        BottomsheetModesBinding bsBinding = BottomsheetModesBinding.inflate(getLayoutInflater());
        bs.setContentView(bsBinding.getRoot());

        // Setup sliders values
        float savedPitch = personalityManager.getPitch();
        float savedSpeed = personalityManager.getSpeed();

        bsBinding.seekPitch.setProgress((int) (savedPitch * 10));
        bsBinding.lblPitch.setText(String.format("Voice Pitch: %.1fx", savedPitch));

        bsBinding.seekSpeed.setProgress((int) (savedSpeed * 10));
        bsBinding.lblSpeed.setText(String.format("Speech Rate: %.1fx", savedSpeed));

        bsBinding.seekPitch.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                float val = progress / 10.0f;
                bsBinding.lblPitch.setText(String.format("Voice Pitch: %.1fx", val));
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        bsBinding.seekSpeed.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                float val = progress / 10.0f;
                bsBinding.lblSpeed.setText(String.format("Speech Rate: %.1fx", val));
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        bsBinding.btnSaveVoiceConfig.setOnClickListener(v -> {
            float newPitch = bsBinding.seekPitch.getProgress() / 10.0f;
            float newSpeed = bsBinding.seekSpeed.getProgress() / 10.0f;
            
            personalityManager.setPitch(newPitch);
            personalityManager.setSpeed(newSpeed);
            
            syncUIStates();
            bs.dismiss();
            Toast.makeText(this, "Voice parameters applied successfully.", Toast.LENGTH_SHORT).show();
        });

        bs.show();
    }

    // --- VoiceRecognizerManager.VoiceListener Implementations ---

    @Override
    public void onReadyForSpeech() {
        runOnUiThread(() -> setVisualState(AudioVisualizerView.State.LISTENING, "Speak now, I'm listening..."));
    }

    @Override
    public void onBeginningOfSpeech() {
        runOnUiThread(() -> binding.viewPulse1.setScaleX(1.3f));
    }

    @Override
    public void onRmsChanged(float rmsdB) {
        // Advanced real-time visual feedback by breathing the pulse waves
        runOnUiThread(() -> {
            float scale = 1.0f + (rmsdB / 15.0f);
            if (scale < 1.0f) scale = 1.0f;
            binding.viewPulse1.setScaleX(scale);
            binding.viewPulse1.setScaleY(scale);
        });
    }

    @Override
    public void onResults(String text) {
        runOnUiThread(() -> {
            addChatItem(true, text);
            setVisualState(AudioVisualizerView.State.IDLE, "Prompt recognized.");
            processIncomingQuery(text);
        });
    }

    @Override
    public void onError(String errorMsg) {
        runOnUiThread(() -> {
            setVisualState(AudioVisualizerView.State.IDLE, "Recognition IDLE.");
            Toast.makeText(this, errorMsg, Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        syncUIStates();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        voiceRecognizerManager.destroy();
        ttsManager.shutdown();
    }
}
