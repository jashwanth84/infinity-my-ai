package com.example;

import android.util.Log;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class AIChatManager {
    private static final String TAG = "AIChatManager";
    private static final String BASE_URL = "https://generativelanguage.googleapis.com/";
    
    private final GeminiApiService service;
    private final List<GeminiApiService.ContentPojo> conversationHistory = new ArrayList<>();
    private final PersonalityManager personalityManager;

    public interface ChatCallback {
        void onSuccess(String responseText);
        void onError(String errorMessage);
    }

    public AIChatManager(PersonalityManager personalityManager) {
        this.personalityManager = personalityManager;

        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.BODY);

        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(60, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .addInterceptor(logging)
                .build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        this.service = retrofit.create(GeminiApiService.class);
    }

    public List<GeminiApiService.ContentPojo> getHistory() {
        return conversationHistory;
    }

    public void clearHistory() {
        conversationHistory.clear();
    }

    public void addMessage(String role, String text) {
        GeminiApiService.PartPojo part = new GeminiApiService.PartPojo(text);
        List<GeminiApiService.PartPojo> parts = new ArrayList<>();
        parts.add(part);
        conversationHistory.add(new GeminiApiService.ContentPojo(role, parts));
        
        // Keep history size bounded (increased to 30 for deeper session memory)
        if (conversationHistory.size() > 30) {
            conversationHistory.remove(0);
        }
    }

    public void sendPrompt(String userText, ChatCallback callback) {
        addMessage("user", userText);

        // Retrieve API Key
        String apiKey = BuildConfig.GEMINI_API_KEY;
        if (apiKey == null || apiKey.trim().isEmpty() || apiKey.equals("MY_GEMINI_API_KEY")) {
            Log.e(TAG, "API Key is missing or default placeholder.");
            callback.onError("Missing API Key. Please add your key in the AI Studio Secrets panel.");
            return;
        }

        // Configure system instruction Pojo
        String systemInstructionText = personalityManager.getSystemInstruction();
        GeminiApiService.PartPojo sysPart = new GeminiApiService.PartPojo(systemInstructionText);
        GeminiApiService.ContentPojo sysInstructionPojo = new GeminiApiService.ContentPojo("system", Collections.singletonList(sysPart));

        // Configure generationConfig responseModalities
        List<String> modalities = new ArrayList<>();
        modalities.add("TEXT");
        GeminiApiService.GenerationConfigPojo config = new GeminiApiService.GenerationConfigPojo(modalities, 0.7f);

        GeminiApiService.GenerateContentRequest request = new GeminiApiService.GenerateContentRequest(
                conversationHistory,
                config,
                sysInstructionPojo
        );

        service.generateContent(apiKey, request).enqueue(new Callback<GeminiApiService.GenerateContentResponse>() {
            @Override
            public void onResponse(Call<GeminiApiService.GenerateContentResponse> call, Response<GeminiApiService.GenerateContentResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    GeminiApiService.GenerateContentResponse genResponse = response.body();
                    if (genResponse.candidates != null && !genResponse.candidates.isEmpty()) {
                        GeminiApiService.ContentPojo content = genResponse.candidates.get(0).content;
                        if (content != null && content.parts != null && !content.parts.isEmpty()) {
                            String responseText = content.parts.get(0).text;
                            addMessage("model", responseText);
                            callback.onSuccess(responseText);
                            return;
                        }
                    }
                }
                callback.onError("Empty response from Gemini. Code: " + response.code());
            }

            @Override
            public void onFailure(Call<GeminiApiService.GenerateContentResponse> call, Throwable t) {
                Log.e(TAG, "Retrofit API request failure: " + t.getMessage(), t);
                callback.onError("Failed to connect to Gemini API: " + t.getLocalizedMessage());
            }
        });
    }
}
