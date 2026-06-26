package com.peacepages.app.data.model;

import com.peacepages.app.data.local.JournalEntryEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class SampleDataFactory {
    private SampleDataFactory() {
    }

    public static List<JournalEntryEntity> createDemoEntries(String userId) {
        List<JournalEntryEntity> entries = new ArrayList<>();
        entries.add(sample(userId, "A quieter morning", Mood.CALM, "I started the day slowly and noticed my breathing before checking my phone.", 0));
        entries.add(sample(userId, "Tiny wins", Mood.HAPPY, "Finished a small task that had been sitting around and felt lighter afterward.", 1));
        entries.add(sample(userId, "Heavy but honest", Mood.SAD, "The evening felt tender. I wrote down what I needed instead of brushing it away.", 2));
        return entries;
    }

    private static JournalEntryEntity sample(String userId, String title, Mood mood, String body, int daysAgo) {
        long createdAt = System.currentTimeMillis() - daysAgo * 86_400_000L;
        JournalEntryEntity entry = new JournalEntryEntity();
        entry.id = UUID.randomUUID().toString();
        entry.userId = userId;
        entry.title = title;
        entry.mood = mood.name();
        entry.richTextHtml = body;
        entry.plainText = body;
        entry.gratitudePrompt = GratitudePrompt.promptForDay(createdAt);
        entry.gratitudeResponse = "A quiet pocket of time.";
        entry.reflectionQuestion = ReflectionQuestion.questionForDay(createdAt);
        entry.reflectionAnswer = "I can move gently and still make progress.";
        entry.tags = "sample,mindfulness";
        entry.favorite = daysAgo == 0;
        entry.createdAt = createdAt;
        entry.updatedAt = createdAt;
        entry.syncState = JournalEntryEntity.SYNC_PENDING;
        return entry;
    }
}
