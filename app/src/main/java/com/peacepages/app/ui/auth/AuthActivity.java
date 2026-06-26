package com.peacepages.app.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ProgressBar;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.common.api.CommonStatusCodes;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.peacepages.app.MainActivity;
import com.peacepages.app.R;
import com.peacepages.app.util.Result;

public class AuthActivity extends AppCompatActivity {
    private AuthViewModel viewModel;
    private TextInputEditText emailInput;
    private TextInputEditText passwordInput;
    private ProgressBar progressBar;
    private boolean navigationStarted;

    private final ActivityResultLauncher<Intent> googleLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                try {
                    GoogleSignInAccount account = GoogleSignIn.getSignedInAccountFromIntent(result.getData())
                            .getResult(ApiException.class);
                    if (account != null && account.getIdToken() != null) {
                        viewModel.signInWithGoogleToken(account.getIdToken());
                    }
                } catch (ApiException exception) {
                    if (exception.getStatusCode() == CommonStatusCodes.DEVELOPER_ERROR) {
                        showMessage(getString(R.string.google_signin_config_error));
                    } else {
                        showMessage(exception.getLocalizedMessage());
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_auth);
        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        emailInput = findViewById(R.id.emailInput);
        passwordInput = findViewById(R.id.passwordInput);
        progressBar = findViewById(R.id.authProgress);
        MaterialButton loginButton = findViewById(R.id.loginButton);
        MaterialButton createAccountButton = findViewById(R.id.createAccountButton);
        MaterialButton googleButton = findViewById(R.id.googleButton);

        String webClientId = googleWebClientId();
        loginButton.setOnClickListener(view -> {
            if (validateForm()) {
                viewModel.signInWithEmail(textOf(emailInput), textOf(passwordInput));
            }
        });
        createAccountButton.setOnClickListener(view -> {
            startActivity(new Intent(this, CreateAccountActivity.class));
        });
        googleButton.setOnClickListener(view -> {
            if (isInvalidGoogleClientId(webClientId)) {
                showMessage(getString(R.string.google_signin_config_error));
                return;
            }
            googleLauncher.launch(createGoogleSignInClient(webClientId).getSignInIntent());
        });

        viewModel.currentUser().observe(this, user -> {
            if (user != null) {
                openMain();
            }
        });
        viewModel.authResult().observe(this, this::renderAuthResult);
    }

    private void renderAuthResult(Result<?> result) {
        if (result == null) {
            return;
        }
        progressBar.setVisibility(result.loading ? View.VISIBLE : View.GONE);
        if (result.error != null) {
            showMessage(result.error.getLocalizedMessage());
        }
        if (result.isSuccess()) {
            openMain();
        }
    }

    private boolean validateForm() {
        String email = textOf(emailInput);
        String password = textOf(passwordInput);
        if (TextUtils.isEmpty(email) || !email.contains("@")) {
            emailInput.setError(getString(R.string.invalid_email));
            return false;
        }
        if (password.length() < 6) {
            passwordInput.setError(getString(R.string.password_minimum));
            return false;
        }
        return true;
    }

    private String textOf(TextInputEditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString().trim();
    }

    private String googleWebClientId() {
        int generatedId = getResources().getIdentifier("default_web_client_id", "string", getPackageName());
        if (generatedId != 0) {
            String generatedValue = getString(generatedId);
            if (!isInvalidGoogleClientId(generatedValue)) {
                return generatedValue;
            }
        }
        return getString(R.string.google_web_client_id);
    }

    private boolean isInvalidGoogleClientId(String clientId) {
        return clientId == null
                || clientId.trim().isEmpty()
                || clientId.contains("replace-with")
                || !clientId.endsWith(".apps.googleusercontent.com");
    }

    private void showMessage(String message) {
        Snackbar.make(findViewById(android.R.id.content), message == null ? getString(R.string.generic_error) : message, Snackbar.LENGTH_LONG).show();
    }

    private void openMain() {
        if (navigationStarted) {
            return;
        }
        navigationStarted = true;
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }

    private GoogleSignInClient createGoogleSignInClient(String webClientId) {
        GoogleSignInOptions options = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(webClientId)
                .requestEmail()
                .build();
        return GoogleSignIn.getClient(this, options);
    }
}
