package com.peacepages.app.ui.dashboard;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.peacepages.app.R;
import com.peacepages.app.data.local.JournalEntryEntity;
import com.peacepages.app.ui.adapter.JournalEntryAdapter;
import com.peacepages.app.util.PeaceDateUtils;

import java.util.ArrayList;
import java.util.List;

public class DashboardFragment extends Fragment {
    private TextView greetingText;
    private TextView todayMoodText;
    private TextView streakText;
    private TextView emptyText;
    private JournalEntryAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_dashboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        DashboardViewModel viewModel = new ViewModelProvider(this).get(DashboardViewModel.class);
        greetingText = view.findViewById(R.id.greetingText);
        todayMoodText = view.findViewById(R.id.todayMoodText);
        streakText = view.findViewById(R.id.streakText);
        emptyText = view.findViewById(R.id.emptyDashboardText);
        RecyclerView recyclerView = view.findViewById(R.id.recentEntriesRecycler);
        adapter = new JournalEntryAdapter(new JournalEntryAdapter.Listener() {
            @Override
            public void onEntryClick(JournalEntryEntity entry) {
                showEntry(entry);
            }

            @Override
            public void onFavoriteClick(JournalEntryEntity entry) {
            }
        });
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);
        greetingText.setText(greeting());
        viewModel.entries().observe(getViewLifecycleOwner(), this::renderEntries);
    }

    private void renderEntries(List<JournalEntryEntity> entries) {
        List<JournalEntryEntity> safeEntries = entries == null ? new ArrayList<>() : entries;
        emptyText.setVisibility(safeEntries.isEmpty() ? View.VISIBLE : View.GONE);
        List<JournalEntryEntity> recent = safeEntries.subList(0, Math.min(5, safeEntries.size()));
        adapter.submitList(new ArrayList<>(recent));
        streakText.setText(getString(R.string.streak_count, PeaceDateUtils.calculateStreak(safeEntries)));
        JournalEntryEntity todayEntry = null;
        for (JournalEntryEntity entry : safeEntries) {
            if (PeaceDateUtils.isSameDay(entry.createdAt, System.currentTimeMillis())) {
                todayEntry = entry;
                break;
            }
        }
        todayMoodText.setText(todayEntry == null ? "—" : todayEntry.moodType().emoji());
    }

    private String greeting() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        String name = user != null && user.getDisplayName() != null && !user.getDisplayName().isEmpty()
                ? user.getDisplayName()
                : "there";
        return getString(R.string.welcome_user, name);
    }

    private void showEntry(JournalEntryEntity entry) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(entry.title)
                .setMessage(entry.plainText)
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }
}
