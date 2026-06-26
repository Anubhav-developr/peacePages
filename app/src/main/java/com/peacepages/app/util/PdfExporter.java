package com.peacepages.app.util;

import android.content.Context;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import android.os.Environment;

import com.peacepages.app.data.local.JournalEntryEntity;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;

public class PdfExporter {
    private static final int PAGE_WIDTH = 595;
    private static final int PAGE_HEIGHT = 842;
    private static final int MARGIN = 40;
    private static final int LINE_HEIGHT = 18;

    public File export(Context context, List<JournalEntryEntity> entries) throws IOException {
        PdfDocument document = new PdfDocument();
        Paint titlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        titlePaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        titlePaint.setTextSize(18f);

        Paint bodyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        bodyPaint.setTextSize(12f);

        int pageNumber = 1;
        PdfDocument.Page page = newPage(document, pageNumber);
        int y = MARGIN;

        page.getCanvas().drawText("PeacePages Journal Export", MARGIN, y, titlePaint);
        y += 32;

        if (entries != null) {
            for (JournalEntryEntity entry : entries) {
                if (y > PAGE_HEIGHT - 120) {
                    document.finishPage(page);
                    page = newPage(document, ++pageNumber);
                    y = MARGIN;
                }
                String heading = entry.moodType().emoji() + " " + safe(entry.title) + " • " + PeaceDateUtils.formatDate(entry.createdAt);
                page.getCanvas().drawText(heading, MARGIN, y, titlePaint);
                y += 24;
                y = drawWrapped(page, bodyPaint, safe(entry.plainText), y);
                if (!entry.gratitudeResponse.isEmpty()) {
                    y = drawWrapped(page, bodyPaint, "Gratitude: " + entry.gratitudeResponse, y + 8);
                }
                if (!entry.reflectionAnswer.isEmpty()) {
                    y = drawWrapped(page, bodyPaint, "Reflection: " + entry.reflectionAnswer, y + 8);
                }
                y += 20;
            }
        }

        document.finishPage(page);
        File directory = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS);
        if (directory == null) {
            directory = context.getFilesDir();
        }
        File outFile = new File(directory, "peacepages-export-" + System.currentTimeMillis() + ".pdf");
        try (FileOutputStream outputStream = new FileOutputStream(outFile)) {
            document.writeTo(outputStream);
        } finally {
            document.close();
        }
        return outFile;
    }

    private PdfDocument.Page newPage(PdfDocument document, int pageNumber) {
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create();
        return document.startPage(pageInfo);
    }

    private int drawWrapped(PdfDocument.Page page, Paint paint, String text, int y) {
        String[] words = text.replace('\n', ' ').split("\\s+");
        StringBuilder line = new StringBuilder();
        for (String word : words) {
            String next = line.length() == 0 ? word : line + " " + word;
            if (paint.measureText(next) > PAGE_WIDTH - MARGIN * 2) {
                page.getCanvas().drawText(line.toString(), MARGIN, y, paint);
                y += LINE_HEIGHT;
                line = new StringBuilder(word);
            } else {
                line = new StringBuilder(next);
            }
            if (y > PAGE_HEIGHT - MARGIN) {
                page.getCanvas().drawText("Continued on next export page...", MARGIN, y, paint);
                return PAGE_HEIGHT;
            }
        }
        if (line.length() > 0 && y < PAGE_HEIGHT - MARGIN) {
            page.getCanvas().drawText(line.toString(), MARGIN, y, paint);
            y += LINE_HEIGHT;
        }
        return y;
    }

    private String safe(String value) {
        return value == null || value.trim().isEmpty() ? "Untitled" : value.trim();
    }
}
