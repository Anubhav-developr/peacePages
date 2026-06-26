package com.peacepages.app.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ProgressBar;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.peacepages.app.MainActivity;
import com.peacepages.app.R;
import com.peacepages.app.util.Result;

public class CreateAccountActivity extends AppCompatActivity {
    private AuthViewModel viewModel;
    private TextInputEditText nameInput;
    private TextInputEditText emailInput;
    private TextInputEditText passwordInput;
    private TextInputEditText confirmPasswordInput;
    private ProgressBar progressBar;
    private MaterialButton createAccountButton;
    private boolean navigationStarted;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_account);
        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        nameInput = findViewById(R.id.nameInput);
        emailInput = findViewById(R.id.emailInput);
        passwordInput = findViewById(R.id.passwordInput);
        confirmPasswordInput = findViewById(R.id.confirmPasswordInput);
        progressBar = findViewById(R.id.createAccountProgress);
        createAccountButton = findViewById(R.id.createAccountButton);
        MaterialButton loginButton = findViewById(R.id.loginButton);

        createAccountButton.setOnClickListener(view -> {
            if (validateForm()) {
                viewModel.createAccount(textOf(emailInput), textOf(passwordInput), textOf(nameInput));
            }
        });
        loginButton.setOnClickListener(view -> finish());
        viewModel.authResult().observe(this, this::renderAuthResult);
    }

    private void renderAuthResult(Result<?> result) {
        if (result == null) {
            return;
        }
        progressBar.setVisibility(result.loading ? View.VISIBLE : View.GONE);
        createAccountButton.setEnabled(!result.loading);
        if (result.error != null) {
            showMessage(result.error.getLocalizedMessage());
        }
        if (result.isSuccess()) {
            if (navigationStarted) {
                return;
            }
            navigationStarted = true;
            startActivity(new Intent(this, MainActivity.class));
            finishAffinity();
        }
    }

    private boolean validateForm() {
        String name = textOf(nameInput);
        String email = textOf(emailInput);
        String password = textOf(passwordInput);
        String confirmPassword = textOf(confirmPasswordInput);
        if (TextUtils.isEmpty(name)) {
            nameInput.setError(getString(R.string.name_required));
            return false;
        }
        if (TextUtils.isEmpty(email) || !email.contains("@")) {
            emailInput.setError(getString(R.string.invalid_email));
            return false;
        }
        if (password.length() < 6) {
            passwordInput.setError(getString(R.string.password_minimum));
            return false;
        }
        if (!password.equals(confirmPassword)) {
            confirmPasswordInput.setError(getString(R.string.passwords_do_not_match));
            return false;
        }
        return true;
    }

    private String textOf(TextInputEditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString().trim();
    }

    private void showMessage(String message) {
        Snackbar.make(findViewById(android.R.id.content), message == null ? getString(R.string.generic_error) : message, Snackbar.LENGTH_LONG).show();
    }
}
