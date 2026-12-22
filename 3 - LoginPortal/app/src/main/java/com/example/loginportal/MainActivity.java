package com.example.loginportal;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private EditText etUsername, etPassword, etConfirmPassword;
    private TextView tvConfirmPasswordLabel, tvToggleMode, tvCardTitle;
    private CheckBox cbShowPassword;
    private Button btnLogin;
    private View loginCard;
    private TextView headerLogo, headerTitle, headerSubtitle;

    private boolean isSignUpMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Connect XML components with Java
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        tvConfirmPasswordLabel = findViewById(R.id.tvConfirmPasswordLabel);
        tvToggleMode = findViewById(R.id.tvToggleMode);
        tvCardTitle = findViewById(R.id.tvCardTitle);
        cbShowPassword = findViewById(R.id.cbShowPassword);
        btnLogin = findViewById(R.id.btnLogin);
        loginCard = findViewById(R.id.loginCard);
        headerLogo = findViewById(R.id.headerLogo);
        headerTitle = findViewById(R.id.headerTitle);
        headerSubtitle = findViewById(R.id.headerSubtitle);

        // Start entrance animations
        playEntranceAnimations();

        // Clear error messages on user typing
        setupInputValidationWatchers();

        // Show or hide password with cursor position preservation
        setupPasswordVisibilityToggle();

        // Mode switching (Login <-> Sign Up)
        setupModeToggle();

        // Button press visual animation feedback
        setupButtonTouchEffects();

        // Login / Sign Up button click event
        btnLogin.setOnClickListener(v -> {
            if (isSignUpMode) {
                performSignUp();
            } else {
                performLogin();
            }
        });
    }

    private void playEntranceAnimations() {
        Animation fadeInDown = AnimationUtils.loadAnimation(this, R.anim.fade_in_down);
        Animation cardEntrance = AnimationUtils.loadAnimation(this, R.anim.card_entrance);

        if (headerLogo != null) headerLogo.startAnimation(fadeInDown);
        if (headerTitle != null) headerTitle.startAnimation(fadeInDown);
        if (headerSubtitle != null) headerSubtitle.startAnimation(fadeInDown);
        if (loginCard != null) loginCard.startAnimation(cardEntrance);
    }

    private void setupInputValidationWatchers() {
        TextWatcher clearErrorWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (etUsername.getError() != null) etUsername.setError(null);
                if (etPassword.getError() != null) etPassword.setError(null);
                if (etConfirmPassword.getError() != null) etConfirmPassword.setError(null);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        };

        etUsername.addTextChangedListener(clearErrorWatcher);
        etPassword.addTextChangedListener(clearErrorWatcher);
        etConfirmPassword.addTextChangedListener(clearErrorWatcher);
    }

    private void setupPasswordVisibilityToggle() {
        cbShowPassword.setOnCheckedChangeListener((buttonView, isChecked) -> {
            int cursorPass = etPassword.getSelectionStart();
            int cursorConfirm = etConfirmPassword.getSelectionStart();

            if (isChecked) {
                etPassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                etConfirmPassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
            } else {
                etPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
                etConfirmPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
            }

            if (cursorPass >= 0) {
                etPassword.setSelection(Math.min(cursorPass, etPassword.getText().length()));
            }
            if (cursorConfirm >= 0) {
                etConfirmPassword.setSelection(Math.min(cursorConfirm, etConfirmPassword.getText().length()));
            }
        });
    }

    private void setupModeToggle() {
        tvToggleMode.setOnClickListener(v -> {
            isSignUpMode = !isSignUpMode;
            updateUiMode(true);
        });
    }

    private void updateUiMode(boolean animate) {
        if (animate && loginCard != null) {
            loginCard.animate().alpha(0.4f).scaleX(0.97f).scaleY(0.97f).setDuration(120).withEndAction(() -> {
                applyModeState();
                loginCard.animate().alpha(1.0f).scaleX(1.0f).scaleY(1.0f).setDuration(120).start();
            }).start();
        } else {
            applyModeState();
        }
    }

    private void applyModeState() {
        if (isSignUpMode) {
            tvCardTitle.setText("Create Account");
            btnLogin.setText("SIGN UP");
            tvToggleMode.setText("Already have an account? Sign In");
            tvConfirmPasswordLabel.setVisibility(View.VISIBLE);
            etConfirmPassword.setVisibility(View.VISIBLE);
        } else {
            tvCardTitle.setText("Sign In");
            btnLogin.setText("LOGIN");
            tvToggleMode.setText("Don't have an account? Sign Up");
            tvConfirmPasswordLabel.setVisibility(View.GONE);
            etConfirmPassword.setVisibility(View.GONE);
        }
        etPassword.setText("");
        etConfirmPassword.setText("");
    }

    @SuppressLint("ClickableViewAccessibility")
    private void setupButtonTouchEffects() {
        btnLogin.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    v.animate().scaleX(0.96f).scaleY(0.96f).setDuration(80).start();
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(80).start();
                    break;
            }
            return false;
        });
    }

    private void performSignUp() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString();
        String confirmPassword = etConfirmPassword.getText().toString();
        Animation shake = AnimationUtils.loadAnimation(this, R.anim.shake);

        // Validation
        if (username.isEmpty()) {
            etUsername.setError("Please enter a username");
            etUsername.startAnimation(shake);
            etUsername.requestFocus();
            return;
        }

        if (username.length() < 3) {
            etUsername.setError("Username must be at least 3 characters");
            etUsername.startAnimation(shake);
            etUsername.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            etPassword.setError("Please enter a password");
            etPassword.startAnimation(shake);
            etPassword.requestFocus();
            return;
        }

        if (password.length() < 4) {
            etPassword.setError("Password must be at least 4 characters");
            etPassword.startAnimation(shake);
            etPassword.requestFocus();
            return;
        }

        if (confirmPassword.isEmpty()) {
            etConfirmPassword.setError("Please confirm password");
            etConfirmPassword.startAnimation(shake);
            etConfirmPassword.requestFocus();
            return;
        }

        if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError("Passwords do not match");
            etConfirmPassword.startAnimation(shake);
            etConfirmPassword.requestFocus();
            return;
        }

        // Register user
        boolean success = UserAuthManager.registerUser(this, username, password);
        if (success) {
            btnLogin.animate().scaleX(1.05f).scaleY(1.05f).setDuration(120).withEndAction(() ->
                    btnLogin.animate().scaleX(1.0f).scaleY(1.0f).setDuration(120).start()
            ).start();

            Toast.makeText(
                    MainActivity.this,
                    "🎉 Account created successfully! Please log in.",
                    Toast.LENGTH_LONG
            ).show();

            // Switch to Login mode automatically
            isSignUpMode = false;
            updateUiMode(true);
            etPassword.requestFocus();
        } else {
            etUsername.setError("Username already exists! Pick another.");
            etUsername.startAnimation(shake);
            etUsername.requestFocus();
            Toast.makeText(
                    MainActivity.this,
                    "❌ Username already taken",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void performLogin() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString();
        Animation shake = AnimationUtils.loadAnimation(this, R.anim.shake);

        // Validate empty fields
        if (username.isEmpty()) {
            etUsername.setError("Please enter username");
            etUsername.startAnimation(shake);
            etUsername.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            etPassword.setError("Please enter password");
            etPassword.startAnimation(shake);
            etPassword.requestFocus();
            return;
        }

        // Validate credentials
        boolean isValid = UserAuthManager.validateUser(this, username, password);
        if (isValid) {
            btnLogin.animate().scaleX(1.05f).scaleY(1.05f).setDuration(120).withEndAction(() ->
                    btnLogin.animate().scaleX(1.0f).scaleY(1.0f).setDuration(120).start()
            ).start();

            Toast.makeText(
                    MainActivity.this,
                    "🎉 Welcome back, " + username + "! Login Successful.",
                    Toast.LENGTH_LONG
            ).show();
        } else {
            loginCard.startAnimation(shake);
            etUsername.setError("Invalid username or password");
            etPassword.setError("Invalid username or password");

            Toast.makeText(
                    MainActivity.this,
                    "❌ Invalid Username or Password. Don't have an account? Sign Up!",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
}
