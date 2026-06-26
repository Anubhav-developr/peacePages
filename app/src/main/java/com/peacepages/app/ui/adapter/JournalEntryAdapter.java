package com.peacepages.app.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.peacepages.app.R;
import com.peacepages.app.data.local.JournalEntryEntity;
import com.peacepages.app.util.PeaceDateUtils;

public class JournalEntryAdapter extends ListAdapter<JournalEntryEntity, JournalEntryAdapter.EntryViewHolder> {
    public interface Listener {
        void onEntryClick(JournalEntryEntity entry);

        void onFavoriteClick(JournalEntryEntity entry);
    }

    private final Listener listener;

    public JournalEntryAdapter(Listener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    @NonNull
    @Override
    public EntryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_journal_entry, parent, false);
        return new EntryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EntryViewHolder holder, int position) {
        holder.bind(getItem(position), listener);
    }

    static class EntryViewHolder extends RecyclerView.ViewHolder {
        private final TextView moodEmojiText;
        private final TextView titleText;
        private final TextView snippetText;
        private final TextView dateText;
        private final TextView favoriteText;

        EntryViewHolder(@NonNull View itemView) {
            super(itemView);
            moodEmojiText = itemView.findViewById(R.id.moodEmojiText);
            titleText = itemView.findViewById(R.id.titleText);
            snippetText = itemView.findViewById(R.id.snippetText);
            dateText = itemView.findViewById(R.id.dateText);
            favoriteText = itemView.findViewById(R.id.favoriteText);
        }

        void bind(JournalEntryEntity entry, Listener listener) {
            moodEmojiText.setText(entry.moodType().emoji());
            titleText.setText(entry.title == null || entry.title.isEmpty()
                    ? itemView.getContext().getString(R.string.untitled_reflection)
                    : entry.title);
            snippetText.setText(entry.plainText == null || entry.plainText.isEmpty() ? entry.gratitudeResponse : entry.plainText);
            dateText.setText(PeaceDateUtils.formatDate(entry.createdAt));
            favoriteText.setText(entry.favorite ? "★" : "☆");
            itemView.setOnClickListener(view -> {
                if (listener != null) {
                    listener.onEntryClick(entry);
                }
            });
            favoriteText.setOnClickListener(view -> {
                if (listener != null) {
                    listener.onFavoriteClick(entry);
                }
            });
        }
    }

    private static final DiffUtil.ItemCallback<JournalEntryEntity> DIFF_CALLBACK = new DiffUtil.ItemCallback<JournalEntryEntity>() {
        @Override
        public boolean areItemsTheSame(@NonNull JournalEntryEntity oldItem, @NonNull JournalEntryEntity newItem) {
            return oldItem.id.equals(newItem.id);
        }

        @Override
        public boolean areContentsTheSame(@NonNull JournalEntryEntity oldItem, @NonNull JournalEntryEntity newItem) {
            return oldItem.updatedAt == newItem.updatedAt
                    && oldItem.favorite == newItem.favorite
                    && oldItem.title.equals(newItem.title)
                    && oldItem.plainText.equals(newItem.plainText)
                    && oldItem.mood.equals(newItem.mood);
        }
    };
}
