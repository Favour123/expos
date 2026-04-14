package com.finance.mobile.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.finance.mobile.R;
import com.finance.mobile.data.repo.AuthRepository;
import com.finance.mobile.data.repo.MigrationRepository;
import com.finance.mobile.model.User;
import com.finance.mobile.ui.main.MainActivity;

public class AuthActivity extends AppCompatActivity {
    private boolean isLoginMode = true;
    private AuthRepository authRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_auth);

        authRepository = new AuthRepository(this);
        new MigrationRepository(this).migrateIfNeeded();
        authRepository.ensureDemoUser();

        User sessionUser = authRepository.getSessionUser();
        if (sessionUser != null) {
            openMain(sessionUser);
            return;
        }

        EditText nameInput = findViewById(R.id.nameInput);
        EditText emailInput = findViewById(R.id.emailInput);
        EditText passwordInput = findViewById(R.id.passwordInput);
        TextView errorText = findViewById(R.id.errorText);
        TextView modeSwitchText = findViewById(R.id.modeSwitchText);
        Button submitButton = findViewById(R.id.submitButton);
        TextView titleText = findViewById(R.id.authTitle);

        View.OnClickListener toggleMode = v -> {
            isLoginMode = !isLoginMode;
            nameInput.setVisibility(isLoginMode ? View.GONE : View.VISIBLE);
            titleText.setText(isLoginMode ? R.string.sign_in : R.string.create_account);
            submitButton.setText(isLoginMode ? R.string.login : R.string.register);
            modeSwitchText.setText(isLoginMode ? R.string.no_account : R.string.have_account);
            errorText.setVisibility(View.GONE);
        };
        modeSwitchText.setOnClickListener(toggleMode);

        submitButton.setOnClickListener(v -> {
            errorText.setVisibility(View.GONE);
            String name = nameInput.getText().toString().trim();
            String email = emailInput.getText().toString().trim();
            String password = passwordInput.getText().toString().trim();

            if (!isLoginMode && (TextUtils.isEmpty(name) || TextUtils.isEmpty(email) || TextUtils.isEmpty(password))) {
                errorText.setText(R.string.all_fields_required);
                errorText.setVisibility(View.VISIBLE);
                return;
            }

            User user = isLoginMode
                    ? authRepository.login(email, password)
                    : authRepository.register(name, email, password);
            if (user == null) {
                errorText.setText(isLoginMode ? R.string.invalid_credentials : R.string.email_exists);
                errorText.setVisibility(View.VISIBLE);
                return;
            }
            openMain(user);
        });
    }

    private void openMain(User user) {
        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra("user_id", user.getId());
        intent.putExtra("user_name", user.getName());
        startActivity(intent);
        finish();
    }
}
