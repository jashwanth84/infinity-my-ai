package com.example;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface GeminiApiService {

    class GenerateContentRequest {
        public List<ContentPojo> contents;
        public GenerationConfigPojo generationConfig;
        public ContentPojo systemInstruction;

        public GenerateContentRequest(List<ContentPojo> contents, GenerationConfigPojo generationConfig, ContentPojo systemInstruction) {
            this.contents = contents;
            this.generationConfig = generationConfig;
            this.systemInstruction = systemInstruction;
        }
    }

    class ContentPojo {
        public String role;
        public List<PartPojo> parts;

        public ContentPojo(String role, List<PartPojo> parts) {
            this.role = role;
            this.parts = parts;
        }
    }

    class PartPojo {
        public String text;

        public PartPojo(String text) {
            this.text = text;
        }
    }

    class GenerationConfigPojo {
        public List<String> responseModalities;
        public Float temperature;

        public GenerationConfigPojo(List<String> responseModalities, Float temperature) {
            this.responseModalities = responseModalities;
            this.temperature = temperature;
        }
    }

    class GenerateContentResponse {
        public List<CandidatePojo> candidates;
    }

    class CandidatePojo {
        public ContentPojo content;
    }

    @POST("v1beta/models/gemini-2.5-flash-native-audio-preview-12-2025:generateContent")
    Call<GenerateContentResponse> generateContent(
        @Query("key") String apiKey,
        @Body GenerateContentRequest request
    );
}
