package com.peacepages.app.data.remote;

public final class FirestorePaths {
    private FirestorePaths() {
    }

    public static String userDocument(String userId) {
        return "users/" + userId;
    }

    public static String journalCollection(String userId) {
        return userDocument(userId) + "/journalEntries";
    }

    public static String journalDocument(String userId, String entryId) {
        return journalCollection(userId) + "/" + entryId;
    }
}
