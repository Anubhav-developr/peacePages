package com.peacepages.app.data.local;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import com.google.firebase.firestore.DocumentSnapshot;
import com.peacepages.app.data.model.Mood;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Entity(
        tableName = "journal_entries",
        indices = {
                @Index("userId"),
                @Index("createdAt"),
                @Index("mood"),
                @Index("favorite")
        }
)
public class JournalEntryEntity {
    public static final String SYNC_PENDING = "pending";
    public static final String SYNC_SYNCED = "synced";
    public static final String SYNC_FAILED = "failed";

    @PrimaryKey
    @NonNull
    public String id = UUID.randomUUID().toString();

    @NonNull
    public String userId = "";

    public String title = "";
    public String richTextHtml = "";
    public String plainText = "";
    public String mood = Mood.NEUTRAL.name();
    public String gratitudePrompt = "";
    public String gratitudeResponse = "";
    public String reflectionQuestion = "";
    public String reflectionAnswer = "";
    public String tags = "";
    public boolean favorite = false;
    public long createdAt = System.currentTimeMillis();
    public long updatedAt = System.currentTimeMillis();
    public String syncState = SYNC_PENDING;

    public Mood moodType() {
        return Mood.fromName(mood);
    }

    public Map<String, Object> toFirestoreMap() {
        Map<String, Object> data = new HashMap<>();
        data.put("id", id);
        data.put("userId", userId);
        data.put("title", title);
        data.put("richTextHtml", richTextHtml);
        data.put("plainText", plainText);
        data.put("mood", mood);
        data.put("gratitudePrompt", gratitudePrompt);
        data.put("gratitudeResponse", gratitudeResponse);
        data.put("reflectionQuestion", reflectionQuestion);
        data.put("reflectionAnswer", reflectionAnswer);
        data.put("tags", tags);
        data.put("favorite", favorite);
        data.put("createdAt", createdAt);
        data.put("updatedAt", updatedAt);
        return data;
    }

    public static JournalEntryEntity fromFirestore(String userId, DocumentSnapshot snapshot) {
        JournalEntryEntity entry = new JournalEntryEntity();
        entry.id = snapshot.getId();
        entry.userId = userId;
        entry.title = stringValue(snapshot, "title");
        entry.richTextHtml = stringValue(snapshot, "richTextHtml");
        entry.plainText = stringValue(snapshot, "plainText");
        entry.mood = stringValue(snapshot, "mood");
        entry.gratitudePrompt = stringValue(snapshot, "gratitudePrompt");
        entry.gratitudeResponse = stringValue(snapshot, "gratitudeResponse");
        entry.reflectionQuestion = stringValue(snapshot, "reflectionQuestion");
        entry.reflectionAnswer = stringValue(snapshot, "reflectionAnswer");
        entry.tags = stringValue(snapshot, "tags");
        Boolean favoriteValue = snapshot.getBoolean("favorite");
        entry.favorite = favoriteValue != null && favoriteValue;
        Long createdAtValue = snapshot.getLong("createdAt");
        Long updatedAtValue = snapshot.getLong("updatedAt");
        entry.createdAt = createdAtValue == null ? System.currentTimeMillis() : createdAtValue;
        entry.updatedAt = updatedAtValue == null ? entry.createdAt : updatedAtValue;
        entry.syncState = SYNC_SYNCED;
        return entry;
    }

    private static String stringValue(DocumentSnapshot snapshot, String key) {
        String value = snapshot.getString(key);
        return value == null ? "" : value;
    }
}
