package com.peacepages.app.util;

import android.graphics.Typeface;
import android.text.Html;
import android.text.Spannable;
import android.text.Spanned;
import android.text.style.StyleSpan;
import android.widget.EditText;

public final class RichTextUtils {
    private RichTextUtils() {
    }

    public static void applyBold(EditText editText) {
        applyStyle(editText, Typeface.BOLD);
    }

    public static void applyItalic(EditText editText) {
        applyStyle(editText, Typeface.ITALIC);
    }

    public static void insertBullet(EditText editText) {
        int position = Math.max(0, editText.getSelectionStart());
        editText.getText().insert(position, "\n• ");
    }

    public static String toHtml(EditText editText) {
        return Html.toHtml(editText.getText(), Html.TO_HTML_PARAGRAPH_LINES_CONSECUTIVE);
    }

    public static Spanned fromHtml(String html) {
        if (html == null || html.isEmpty()) {
            return Html.fromHtml("", Html.FROM_HTML_MODE_COMPACT);
        }
        return Html.fromHtml(html, Html.FROM_HTML_MODE_COMPACT);
    }

    private static void applyStyle(EditText editText, int typefaceStyle) {
        int start = editText.getSelectionStart();
        int end = editText.getSelectionEnd();
        if (start == end) {
            return;
        }
        int safeStart = Math.max(0, Math.min(start, end));
        int safeEnd = Math.max(0, Math.max(start, end));
        Spannable spannable = editText.getText();
        spannable.setSpan(new StyleSpan(typefaceStyle), safeStart, safeEnd, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
    }
}
