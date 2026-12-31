package com.gradconnect.ai;

/** The only thing the rest of the app knows about AI. Swap the implementation to swap the provider. */
public interface AiClient {

    /** Sends a system + user prompt and returns the model's text reply. */
    String chat(String systemPrompt, String userPrompt);
}