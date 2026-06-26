package com.peacepages.app.ui.entries;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.SearchView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.peacepages.app.R;
import com.peacepages.app.data.local.JournalEntryEntity;
import com.peacepages.app.data.model.Mood;
import com.peacepages.app.ui.adapter.JournalEntryAdapter;

import java.util.ArrayList;
import java.util.List;

public class EntriesFragment extends Fragment implements JournalEntryAdapter.Listener {
    private EntriesViewModel viewModel;
    private JournalEntryAdapter adapter;
    private TextView emptyText;
    private Spinner moodSpinner;
    private MaterialCheckBox favoritesOnlyCheckBox;
    private final List<JournalEntryEntity> allEntries = new ArrayList<>();
    private String searchQuery = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_entries, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(this).get(EntriesViewModel.class);
        emptyText = view.findViewById(R.id.emptyEntriesText);
        moodSpinner = view.findViewById(R.id.moodFilterSpinner);
        favoritesOnlyCheckBox = view.findViewById(R.id.favoritesOnlyCheckBox);
        SearchView searchView = view.findViewById(R.id.searchView);
        RecyclerView recyclerView = view.findViewById(R.id.entriesRecycler);
        adapter = new JournalEntryAdapter(this);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);
        setupMoodSpinner();
        moodSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                applyFilters();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        favoritesOnlyCheckBox.setOnCheckedChangeListener((buttonView, isChecked) -> applyFilters());
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                searchQuery = query == null ? "" : query;
                applyFilters();
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                searchQuery = newText == null ? "" : newText;
                applyFilters();
                return true;
            }
        });
        viewModel.entries().observe(getViewLifecycleOwner(), entries -> {
            allEntries.clear();
            if (entries != null) {
                allEntries.addAll(entries);
            }
            applyFilters();
        });
    }

    private void setupMoodSpinner() {
        List<String> labels = new ArrayList<>();
        labels.add(getString(R.string.all_moods));
        for (Mood mood : Mood.values()) {
            labels.add(mood.emoji() + " " + mood.label(requireContext()));
        }
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, labels);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        moodSpinner.setAdapter(spinnerAdapter);
    }

    private void applyFilters() {
        int moodPosition = moodSpinner.getSelectedItemPosition();
        Mood selectedMood = moodPosition <= 0 ? null : Mood.values()[moodPosition - 1];
        boolean favoritesOnly = favoritesOnlyCheckBox.isChecked();
        String query = searchQuery.toLowerCase();
        List<JournalEntryEntity> filtered = new ArrayList<>();
        for (JournalEntryEntity entry : allEntries) {
            boolean moodMatches = selectedMood == null || entry.moodType() == selectedMood;
            boolean favoriteMatches = !favoritesOnly || entry.favorite;
            boolean queryMatches = query.isEmpty()
                    || safe(entry.title).toLowerCase().contains(query)
                    || safe(entry.plainText).toLowerCase().contains(query)
                    || safe(entry.tags).toLowerCase().contains(query);
            if (moodMatches && favoriteMatches && queryMatches) {
                filtered.add(entry);
            }
        }
        emptyText.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
        adapter.submitList(filtered);
    }

    @Override
    public void onEntryClick(JournalEntryEntity entry) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(entry.moodType().emoji() + " " + entry.title)
                .setMessage(entry.plainText
                        + "\n\n" + getString(R.string.gratitude_label, safe(entry.gratitudeResponse))
                        + "\n" + getString(R.string.reflection_label, safe(entry.reflectionAnswer)))
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    @Override
    public void onFavoriteClick(JournalEntryEntity entry) {
        viewModel.toggleFavorite(entry);
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}
