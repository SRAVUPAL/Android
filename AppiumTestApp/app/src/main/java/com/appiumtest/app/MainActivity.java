package com.appiumtest.app;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * MainActivity — Login Screen
 *
 * This is the launcher activity showing a login form.
 * Appium locators:
 *   - By.id("com.appiumtest.app:id/et_username")
 *   - By.id("com.appiumtest.app:id/et_password")
 *   - By.id("com.appiumtest.app:id/btn_login")
 *   - By.id("com.appiumtest.app:id/tv_error")
 *   - By.accessibilityId("Username field")
 *   - By.accessibilityId("Password field")
 *   - By.accessibilityId("Login button")
 *   - By.accessibilityId("Login error message")
 *
 * Test credentials: admin / password123
 */
public class MainActivity extends AppCompatActivity {

    // Valid test credentials
    private static final String VALID_USERNAME = "admin";
    private static final String VALID_PASSWORD = "password123";

    private TextInputLayout tilUsername;
    private TextInputLayout tilPassword;
    private TextInputEditText etUsername;
    private TextInputEditText etPassword;
    private TextView tvError;
    private MaterialButton btnLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bindViews();
        setupLoginButton();
    }

    private void bindViews() {
        tilUsername = findViewById(R.id.til_username);
        tilPassword = findViewById(R.id.til_password);
        etUsername  = findViewById(R.id.et_username);
        etPassword  = findViewById(R.id.et_password);
        tvError     = findViewById(R.id.tv_error);
        btnLogin    = findViewById(R.id.btn_login);
    }

    private void setupLoginButton() {
        btnLogin.setOnClickListener(v -> attemptLogin());
    }

    /**
     * Validates the login credentials.
     * On success → navigates to FormActivity.
     * On failure → shows an error message.
     */
    private void attemptLogin() {
        // Clear previous errors
        tilUsername.setError(null);
        tilPassword.setError(null);
        tvError.setVisibility(View.GONE);

        String username = getTextFrom(etUsername);
        String password = getTextFrom(etPassword);

        // Validate empty fields
        if (TextUtils.isEmpty(username)) {
            tilUsername.setError("Username is required");
            etUsername.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(password)) {
            tilPassword.setError("Password is required");
            etPassword.requestFocus();
            return;
        }

        // Check credentials
        if (VALID_USERNAME.equals(username) && VALID_PASSWORD.equals(password)) {
            onLoginSuccess(username);
        } else {
            onLoginFailure();
        }
    }

    private void onLoginSuccess(String username) {
        Intent intent = new Intent(this, FormActivity.class);
        intent.putExtra(FormActivity.EXTRA_USERNAME, username);
        startActivity(intent);
        // Do NOT finish() so the user can come back via logout
    }

    private void onLoginFailure() {
        tvError.setText(getString(R.string.error_invalid_credentials));
        tvError.setVisibility(View.VISIBLE);
        etPassword.setText("");
        etPassword.requestFocus();
    }

    /** Safely extracts trimmed text from a TextInputEditText. */
    private String getTextFrom(TextInputEditText field) {
        CharSequence text = field.getText();
        return text != null ? text.toString().trim() : "";
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Clear fields when returning from FormActivity (after logout)
        etUsername.setText("");
        etPassword.setText("");
        tvError.setVisibility(View.GONE);
        tilUsername.setError(null);
        tilPassword.setError(null);
    }
}
