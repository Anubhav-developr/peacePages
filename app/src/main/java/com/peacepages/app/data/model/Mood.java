package com.peacepages.app.data.model;

import android.content.Context;

import androidx.annotation.ColorRes;
import androidx.annotation.StringRes;

import com.peacepages.app.R;

public enum Mood {
    HAPPY("😊", R.string.mood_happy, R.color.mood_happy),
    CALM("😌", R.string.mood_calm, R.color.mood_calm),
    NEUTRAL("😐", R.string.mood_neutral, R.color.mood_neutral),
    SAD("😔", R.string.mood_sad, R.color.mood_sad),
    STRESSED("😣", R.string.mood_stressed, R.color.mood_stressed);

    private final String emoji;
    @StringRes
    private final int labelRes;
    @ColorRes
    private final int colorRes;

    Mood(String emoji, int labelRes, int colorRes) {
        this.emoji = emoji;
        this.labelRes = labelRes;
        this.colorRes = colorRes;
    }

    public String emoji() {
        return emoji;
    }

    public String label(Context context) {
        return context.getString(labelRes);
    }

    @ColorRes
    public int colorRes() {
        return colorRes;
    }

    public static Mood fromName(String value) {
        if (value == null) {
            return NEUTRAL;
        }
        for (Mood mood : values()) {
            if (mood.name().equalsIgnoreCase(value)) {
                return mood;
            }
        }
        return NEUTRAL;
    }
}
