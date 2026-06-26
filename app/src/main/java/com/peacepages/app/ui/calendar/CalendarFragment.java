package com.peacepages.app.ui.calendar;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CalendarView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.peacepages.app.R;
import com.peacepages.app.data.local.JournalEntryEntity;
import com.peacepages.app.ui.adapter.JournalEntryAdapter;
import com.peacepages.app.util.PeaceDateUtils;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class CalendarFragment extends Fragment {
    private JournalEntryAdapter adapter;
    private TextView selectedDateText;
    private final List<JournalEntryEntity> allEntries = new ArrayList<>();
    private long selectedDay = System.currentTimeMillis();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_calendar, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        CalendarViewModel viewModel = new ViewModelProvider(this).get(CalendarViewModel.class);
        CalendarView calendarView = view.findViewById(R.id.calendarView);
        selectedDateText = view.findViewById(R.id.selectedDateText);
        RecyclerView recyclerView = view.findViewById(R.id.calendarEntriesRecycler);
        adapter = new JournalEntryAdapter(new JournalEntryAdapter.Listener() {
            @Override
            public void onEntryClick(JournalEntryEntity entry) {
                new MaterialAlertDialogBuilder(requireContext())
                        .setTitle(entry.title)
                        .setMessage(entry.plainText)
                        .setPositiveButton(android.R.string.ok, null)
                        .show();
            }

            @Override
            public void onFavoriteClick(JournalEntryEntity entry) {
            }
        });
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);
        calendarView.setOnDateChangeListener((view1, year, month, dayOfMonth) -> {
            Calendar calendar = Calendar.getInstance();
            calendar.set(year, month, dayOfMonth);
            selectedDay = calendar.getTimeInMillis();
            renderSelectedDay();
        });
        viewModel.entries().observe(getViewLifecycleOwner(), entries -> {
            allEntries.clear();
            if (entries != null) {
                allEntries.addAll(entries);
            }
            renderSelectedDay();
        });
        renderSelectedDay();
    }

    private void renderSelectedDay() {
        selectedDateText.setText(PeaceDateUtils.formatDate(selectedDay));
        adapter.submitList(PeaceDateUtils.entriesForDay(allEntries, selectedDay));
    }
}
