package com.peacepages.app.ui.insights;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.peacepages.app.R;
import com.peacepages.app.data.local.JournalEntryEntity;
import com.peacepages.app.data.model.Mood;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class InsightsFragment extends Fragment {
    private TextView weeklySummaryText;
    private TextView monthlySummaryText;
    private PieChart pieChart;
    private BarChart barChart;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_insights, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        InsightsViewModel viewModel = new ViewModelProvider(this).get(InsightsViewModel.class);
        weeklySummaryText = view.findViewById(R.id.weeklySummaryText);
        monthlySummaryText = view.findViewById(R.id.monthlySummaryText);
        pieChart = view.findViewById(R.id.moodPieChart);
        barChart = view.findViewById(R.id.monthlyBarChart);
        configureCharts();
        viewModel.entries().observe(getViewLifecycleOwner(), this::renderInsights);
    }

    private void configureCharts() {
        pieChart.getDescription().setEnabled(false);
        pieChart.setUsePercentValues(false);
        pieChart.setEntryLabelColor(Color.DKGRAY);
        barChart.getDescription().setEnabled(false);
        barChart.getLegend().setEnabled(false);
        barChart.getAxisRight().setEnabled(false);
    }

    private void renderInsights(List<JournalEntryEntity> entries) {
        List<JournalEntryEntity> safeEntries = entries == null ? new ArrayList<>() : entries;
        long now = System.currentTimeMillis();
        int weeklyCount = 0;
        int monthlyCount = 0;
        long weekAgo = now - 7L * 86_400_000L;
        long monthAgo = now - 30L * 86_400_000L;
        for (JournalEntryEntity entry : safeEntries) {
            if (entry.createdAt >= weekAgo) {
                weeklyCount++;
            }
            if (entry.createdAt >= monthAgo) {
                monthlyCount++;
            }
        }
        weeklySummaryText.setText(getString(R.string.weekly_insight, weeklyCount));
        monthlySummaryText.setText(getString(R.string.monthly_insight, monthlyCount));
        renderMoodPie(safeEntries);
        renderMonthlyBars(safeEntries);
    }

    private void renderMoodPie(List<JournalEntryEntity> entries) {
        Map<Mood, Integer> counts = new EnumMap<>(Mood.class);
        for (Mood mood : Mood.values()) {
            counts.put(mood, 0);
        }
        for (JournalEntryEntity entry : entries) {
            Mood mood = entry.moodType();
            counts.put(mood, counts.get(mood) + 1);
        }
        List<PieEntry> pieEntries = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();
        for (Mood mood : Mood.values()) {
            int count = counts.get(mood);
            if (count > 0) {
                pieEntries.add(new PieEntry(count, mood.emoji() + " " + mood.label(requireContext())));
                colors.add(ContextCompat.getColor(requireContext(), mood.colorRes()));
            }
        }
        PieDataSet dataSet = new PieDataSet(pieEntries, "Mood mix");
        dataSet.setColors(colors);
        dataSet.setValueTextSize(12f);
        pieChart.setData(new PieData(dataSet));
        pieChart.invalidate();
    }

    private void renderMonthlyBars(List<JournalEntryEntity> entries) {
        int[] counts = new int[6];
        Calendar now = Calendar.getInstance();
        int nowIndex = now.get(Calendar.YEAR) * 12 + now.get(Calendar.MONTH);
        for (JournalEntryEntity entry : entries) {
            Calendar entryCalendar = Calendar.getInstance();
            entryCalendar.setTimeInMillis(entry.createdAt);
            int entryIndex = entryCalendar.get(Calendar.YEAR) * 12 + entryCalendar.get(Calendar.MONTH);
            int diff = nowIndex - entryIndex;
            if (diff >= 0 && diff < 6) {
                counts[5 - diff]++;
            }
        }
        List<BarEntry> barEntries = new ArrayList<>();
        for (int index = 0; index < counts.length; index++) {
            barEntries.add(new BarEntry(index + 1, counts[index]));
        }
        BarDataSet dataSet = new BarDataSet(barEntries, "Entries");
        dataSet.setColor(ContextCompat.getColor(requireContext(), R.color.peace_seed));
        dataSet.setValueTextSize(12f);
        barChart.setData(new BarData(dataSet));
        barChart.invalidate();
    }
}
