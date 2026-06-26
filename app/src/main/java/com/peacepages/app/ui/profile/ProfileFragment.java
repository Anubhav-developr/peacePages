package com.peacepages.app.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseUser;
import com.peacepages.app.R;
import com.peacepages.app.ui.auth.AuthActivity;
import com.peacepages.app.util.Result;

import java.io.File;

public class ProfileFragment extends Fragment {
    private ProfileViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(this).get(ProfileViewModel.class);
        TextView nameText = view.findViewById(R.id.nameText);
        TextView emailText = view.findViewById(R.id.emailText);
        MaterialButton exportButton = view.findViewById(R.id.exportButton);
        MaterialButton settingsButton = view.findViewById(R.id.settingsButton);
        MaterialButton signOutButton = view.findViewById(R.id.signOutButton);

        FirebaseUser user = viewModel.currentUser();
        nameText.setText(user != null && user.getDisplayName() != null && !user.getDisplayName().isEmpty()
                ? user.getDisplayName()
                : getString(R.string.app_name));
        emailText.setText(user == null ? "" : user.getEmail());

        exportButton.setOnClickListener(v -> viewModel.exportEntries());
        settingsButton.setOnClickListener(v -> NavHostFragment.findNavController(this).navigate(R.id.settingsFragment));
        signOutButton.setOnClickListener(v -> {
            viewModel.signOut();
            startActivity(new Intent(requireContext(), AuthActivity.class));
            requireActivity().finish();
        });
        viewModel.exportResult().observe(getViewLifecycleOwner(), this::renderExportResult);
    }

    private void renderExportResult(Result<File> result) {
        if (result == null) {
            return;
        }
        if (result.loading) {
            Snackbar.make(requireView(), R.string.preparing_pdf, Snackbar.LENGTH_SHORT).show();
        } else if (result.error != null) {
            Snackbar.make(requireView(), result.error.getLocalizedMessage(), Snackbar.LENGTH_LONG).show();
        } else if (result.data != null) {
            Snackbar.make(requireView(), getString(R.string.exported_path, result.data.getAbsolutePath()), Snackbar.LENGTH_LONG).show();
        }
    }
}
