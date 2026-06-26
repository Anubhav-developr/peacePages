package com.peacepages.app.data.model;

import java.util.Arrays;
import java.util.List;

public final class ReflectionQuestion {
    private ReflectionQuestion() {
    }

    public static List<String> defaults() {
        return Arrays.asList(
                "What did I learn about myself today?",
                "Where did I feel most at ease?",
                "What emotion needs a little more attention?",
                "What can I release before tomorrow?",
                "What is one gentle next step?"
        );
    }

    public static String questionForDay(long timestampMillis) {
        List<String> questions = defaults();
        int index = (int) Math.abs((timestampMillis / 86_400_000L) % questions.size());
        return questions.get(index);
    }
}
