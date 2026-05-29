package com.appiumtest.app;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Calendar;
import java.util.Locale;

/**
 * FormActivity — Test Form Screen
 *
 * This activity provides a comprehensive form to exercise all Appium interaction methods.
 *
 * ══ Appium Locator Reference ══════════════════════════════════════════════
 *
 * TEXT FIELDS (By.id / By.accessibilityId):
 *   et_full_name   → "Full name field"
 *   et_email       → "Email address field"
 *   et_age         → "Age field"
 *   et_comments    → "Comments field"
 *
 * SPINNER (dropdown):
 *   spinner_gender → "Gender dropdown"
 *   Usage: driver.findElement(By.id("...spinner_gender")).click()
 *
 * CHECKBOX:
 *   cb_subscribe   → "Subscribe checkbox"
 *
 * RADIO BUTTONS:
 *   rb_email_notify → "Email notification radio"
 *   rb_sms_notify   → "SMS notification radio"
 *   rb_push_notify  → "Push notification radio"
 *   rb_none_notify  → "None notification radio"
 *   rg_notification → RadioGroup parent
 *
 * BUTTONS:
 *   btn_date_picker → "Date picker button"
 *   btn_submit      → "Submit button"
 *   btn_clear       → "Clear form button"
 *   btn_logout      → "Logout button"
 *
 * DISPLAY ELEMENTS:
 *   tv_selected_date → "Selected date display"
 *   tv_result        → "Form result text"
 *   card_result      → Result card (visible after submit)
 *
 * ══════════════════════════════════════════════════════════════════════════
 */
public class FormActivity extends AppCompatActivity {

    public static final String EXTRA_USERNAME = "extra_username";

    // Views
    private TextInputLayout tilFullName, tilEmail, tilAge, tilComments;
    private TextInputEditText etFullName, etEmail, etAge, etComments;
    private Spinner spinnerGender;
    private CheckBox cbSubscribe;
    private RadioGroup rgNotification;
    private MaterialButton btnDatePicker, btnSubmit, btnClear, btnLogout;
    private TextView tvSelectedDate, tvResult;
    private View cardResult;

    // State
    private String selectedDate = "";
    private String loggedInUsername = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_form);

        // Get the username passed from login
        if (getIntent() != null) {
            loggedInUsername = getIntent().getStringExtra(EXTRA_USERNAME);
            if (loggedInUsername == null) loggedInUsername = "User";
        }

        setupToolbar();
        bindViews();
        setupGenderSpinner();
        setupButtons();
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(getString(R.string.form_title)
                    + " — " + loggedInUsername);
        }
    }

    private void bindViews() {
        tilFullName     = findViewById(R.id.til_full_name);
        tilEmail        = findViewById(R.id.til_email);
        tilAge          = findViewById(R.id.til_age);
        tilComments     = findViewById(R.id.til_comments);

        etFullName      = findViewById(R.id.et_full_name);
        etEmail         = findViewById(R.id.et_email);
        etAge           = findViewById(R.id.et_age);
        etComments      = findViewById(R.id.et_comments);

        spinnerGender   = findViewById(R.id.spinner_gender);
        cbSubscribe     = findViewById(R.id.cb_subscribe);
        rgNotification  = findViewById(R.id.rg_notification);

        btnDatePicker   = findViewById(R.id.btn_date_picker);
        btnSubmit       = findViewById(R.id.btn_submit);
        btnClear        = findViewById(R.id.btn_clear);
        btnLogout       = findViewById(R.id.btn_logout);

        tvSelectedDate  = findViewById(R.id.tv_selected_date);
        tvResult        = findViewById(R.id.tv_result);
        cardResult      = findViewById(R.id.card_result);
    }

    private void setupGenderSpinner() {
        String[] genderOptions = getResources().getStringArray(R.array.gender_options);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                genderOptions
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerGender.setAdapter(adapter);
    }

    private void setupButtons() {
        // Date picker button
        btnDatePicker.setOnClickListener(v -> showDatePickerDialog());

        // Submit button
        btnSubmit.setOnClickListener(v -> submitForm());

        // Clear button
        btnClear.setOnClickListener(v -> clearForm());

        // Logout button — goes back to login
        btnLogout.setOnClickListener(v -> logout());
    }

    /**
     * Opens a DatePickerDialog and updates tv_selected_date with the chosen date.
     */
    private void showDatePickerDialog() {
        Calendar cal = Calendar.getInstance();
        int year  = cal.get(Calendar.YEAR);
        int month = cal.get(Calendar.MONTH);
        int day   = cal.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    selectedDate = String.format(
                            Locale.US, "%02d/%02d/%04d",
                            selectedMonth + 1, selectedDay, selectedYear
                    );
                    tvSelectedDate.setText(selectedDate);
                    tvSelectedDate.setTextColor(getColor(R.color.on_background));
                },
                year, month, day
        );
        dialog.show();
    }

    /**
     * Validates required fields and displays a formatted result summary.
     */
    private void submitForm() {
        // Reset errors
        tilFullName.setError(null);
        tilEmail.setError(null);
        tilAge.setError(null);
        cardResult.setVisibility(View.GONE);

        String fullName = getTextFrom(etFullName);
        String email    = getTextFrom(etEmail);
        String age      = getTextFrom(etAge);
        String comments = getTextFrom(etComments);

        // Validation
        boolean hasError = false;
        if (TextUtils.isEmpty(fullName)) {
            tilFullName.setError("Full name is required");
            hasError = true;
        }
        if (TextUtils.isEmpty(email) || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Valid email is required");
            hasError = true;
        }
        if (TextUtils.isEmpty(age)) {
            tilAge.setError("Age is required");
            hasError = true;
        }
        if (hasError) return;

        // Get spinner selection
        String gender = spinnerGender.getSelectedItem() != null
                ? spinnerGender.getSelectedItem().toString()
                : "Not selected";

        // Get radio selection
        String notification = getSelectedNotification();

        // Get checkbox state
        String subscribe = cbSubscribe.isChecked() ? "Yes" : "No";

        // Build result string
        StringBuilder result = new StringBuilder();
        result.append("Name: ").append(fullName).append("\n");
        result.append("Email: ").append(email).append("\n");
        result.append("Age: ").append(age).append("\n");
        result.append("Gender: ").append(gender).append("\n");
        result.append("Date of Birth: ").append(
                TextUtils.isEmpty(selectedDate) ? "Not selected" : selectedDate).append("\n");
        result.append("Subscribe: ").append(subscribe).append("\n");
        result.append("Notification: ").append(notification).append("\n");
        if (!TextUtils.isEmpty(comments)) {
            result.append("Comments: ").append(comments);
        }

        tvResult.setText(result.toString());
        cardResult.setVisibility(View.VISIBLE);

        // Scroll to result — handled by the ScrollView naturally
    }

    /**
     * Returns the selected notification option as a human-readable string.
     */
    private String getSelectedNotification() {
        int selectedId = rgNotification.getCheckedRadioButtonId();
        if (selectedId == R.id.rb_email_notify) return "Email";
        if (selectedId == R.id.rb_sms_notify)   return "SMS";
        if (selectedId == R.id.rb_push_notify)  return "Push Notification";
        if (selectedId == R.id.rb_none_notify)  return "None";
        return "None";
    }

    /**
     * Resets all form fields to their default state.
     */
    private void clearForm() {
        etFullName.setText("");
        etEmail.setText("");
        etAge.setText("");
        etComments.setText("");

        spinnerGender.setSelection(0);
        cbSubscribe.setChecked(false);
        rgNotification.check(R.id.rb_none_notify);

        selectedDate = "";
        tvSelectedDate.setText("No date selected");
        tvSelectedDate.setTextColor(getColor(R.color.hint_text));

        tilFullName.setError(null);
        tilEmail.setError(null);
        tilAge.setError(null);

        cardResult.setVisibility(View.GONE);
    }

    /**
     * Logs out — clears back stack and returns to MainActivity.
     */
    private void logout() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }

    /** Safely extracts trimmed text from a TextInputEditText. */
    private String getTextFrom(TextInputEditText field) {
        CharSequence text = field.getText();
        return text != null ? text.toString().trim() : "";
    }
}
