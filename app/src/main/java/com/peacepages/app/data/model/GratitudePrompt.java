package com.peacepages.app.data.model;

import java.util.Arrays;
import java.util.List;

public final class GratitudePrompt {
    private GratitudePrompt() {
    }

    public static List<String> defaults() {
        return Arrays.asList(
                "What small moment brought you comfort today?",
                "Who made your day easier, and how?",
                "What part of your body or mind can you thank today?",
                "What ordinary thing felt quietly beautiful?",
                "What is one thing you have now that past-you hoped for?"
        );
    }

    public static String promptForDay(long timestampMillis) {
        List<String> prompts = defaults();
        int index = (int) Math.abs((timestampMillis / 86_400_000L) % prompts.size());
        return prompts.get(index);
    }
}
