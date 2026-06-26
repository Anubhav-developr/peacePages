package com.peacepages.app.ui.editor;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.peacepages.app.R;
import com.peacepages.app.data.model.GratitudePrompt;
import com.peacepages.app.data.model.Mood;
import com.peacepages.app.data.model.ReflectionQuestion;
import com.peacepages.app.util.Result;
import com.peacepages.app.util.RichTextUtils;

import java.util.HashMap;
import java.util.Map;

public class JournalEditorFragment extends Fragment {
    private final Map<Integer, Mood> chipMoods = new HashMap<>();
    private JournalEditorViewModel viewModel;
    private TextInputEditText titleInput;
    private TextInputEditText bodyInput;
    private TextInputEditText gratitudeInput;
    private TextInputEditText reflectionQuestionInput;
    private TextInputEditText reflectionAnswerInput;
    private MaterialCheckBox favoriteCheckBox;
    private ChipGroup moodChipGroup;
    private TextView gratitudePromptText;
    private MaterialButton saveButton;
    private int neutralMoodChipId = View.NO_ID;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_journal_editor, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(this).get(JournalEditorViewModel.class);
        titleInput = view.findViewById(R.id.titleInput);
        bodyInput = view.findViewById(R.id.bodyInput);
        gratitudeInput = view.findViewById(R.id.gratitudeInput);
        reflectionQuestionInput = view.findViewById(R.id.reflectionQuestionInput);
        reflectionAnswerInput = view.findViewById(R.id.reflectionAnswerInput);
        favoriteCheckBox = view.findViewById(R.id.favoriteCheckBox);
        moodChipGroup = view.findViewById(R.id.moodChipGroup);
        gratitudePromptText = view.findViewById(R.id.gratitudePromptText);
        saveButton = view.findViewById(R.id.saveButton);

        setupMoodChips();
        String prompt = GratitudePrompt.promptForDay(System.currentTimeMillis());
        gratitudePromptText.setText(prompt);
        reflectionQuestionInput.setText(ReflectionQuestion.questionForDay(System.currentTimeMillis()));

        view.findViewById(R.id.boldButton).setOnClickListener(v -> RichTextUtils.applyBold(bodyInput));
        view.findViewById(R.id.italicButton).setOnClickListener(v -> RichTextUtils.applyItalic(bodyInput));
        view.findViewById(R.id.bulletButton).setOnClickListener(v -> RichTextUtils.insertBullet(bodyInput));
        saveButton.setOnClickListener(v -> save());
        viewModel.saveResult().observe(getViewLifecycleOwner(), this::renderSaveResult);
    }

    private void setupMoodChips() {
        for (Mood mood : Mood.values()) {
            Chip chip = new Chip(requireContext());
            int id = View.generateViewId();
            chip.setId(id);
            chip.setText(mood.emoji() + " " + mood.label(requireContext()));
            chip.setCheckable(true);
            moodChipGroup.addView(chip);
            chipMoods.put(id, mood);
            if (mood == Mood.NEUTRAL) {
                neutralMoodChipId = id;
                moodChipGroup.check(id);
            }
        }
    }

    private void save() {
        if (TextUtils.isEmpty(textOf(bodyInput)) && TextUtils.isEmpty(textOf(gratitudeInput))) {
            Snackbar.make(requireView(), R.string.write_first, Snackbar.LENGTH_LONG).show();
            return;
        }
        Mood selectedMood = chipMoods.get(moodChipGroup.getCheckedChipId());
        if (selectedMood == null) {
            selectedMood = Mood.NEUTRAL;
        }
        viewModel.saveEntry(
                textOf(titleInput),
                RichTextUtils.toHtml(bodyInput),
                textOf(bodyInput),
                selectedMood,
                gratitudePromptText.getText().toString(),
                textOf(gratitudeInput),
                textOf(reflectionQuestionInput),
                textOf(reflectionAnswerInput),
                favoriteCheckBox.isChecked()
        );
    }

    private void renderSaveResult(Result<Void> result) {
        if (result == null) {
            return;
        }
        saveButton.setEnabled(!result.loading);
        if (result.error != null) {
            Snackbar.make(requireView(), result.error.getLocalizedMessage(), Snackbar.LENGTH_LONG).show();
        } else if (result.isSuccess()) {
            clearForm();
            Snackbar.make(requireView(), R.string.saved_entry, Snackbar.LENGTH_SHORT).show();
        }
    }

    private void clearForm() {
        titleInput.setText("");
        bodyInput.setText("");
        gratitudeInput.setText("");
        reflectionAnswerInput.setText("");
        favoriteCheckBox.setChecked(false);
        moodChipGroup.check(neutralMoodChipId);
    }

    private String textOf(TextInputEditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString().trim();
    }
}
