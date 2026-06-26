package com.peacepages.app.data.model;

public class UserProfile {
    public String uid;
    public String displayName;
    public String email;
    public long createdAt;
    public long updatedAt;
    public String preferredLanguage;

    public UserProfile() {
    }

    public UserProfile(String uid, String displayName, String email) {
        this.uid = uid;
        this.displayName = displayName;
        this.email = email;
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = createdAt;
        this.preferredLanguage = "en";
    }
}
