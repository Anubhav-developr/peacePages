package com.peacepages.app.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.LocaleList;

import java.util.Locale;

public final class LocaleHelper {
    private static final String PREFS = "peacepages_settings";
    private static final String KEY_LANGUAGE = "language";

    private LocaleHelper() {
    }

    public static Context wrap(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String language = prefs.getString(KEY_LANGUAGE, "en");
        Locale locale = new Locale(language == null ? "en" : language);
        Locale.setDefault(locale);
        Configuration configuration = new Configuration(context.getResources().getConfiguration());
        configuration.setLocale(locale);
        configuration.setLocales(new LocaleList(locale));
        return context.createConfigurationContext(configuration);
    }
}
