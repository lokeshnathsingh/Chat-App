package com.company.chatapp.logins;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.company.chatapp.databinding.ActivityLoginBinding;
import com.company.chatapp.views.MainActivity;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        auth = FirebaseAuth.getInstance();

        FirebaseUser user = auth.getCurrentUser();
        if (user != null) {
            startActivity(new Intent(LoginActivity.this, MainActivity.class));
            finish();
        }

        binding.signupBtn.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, SignupActivity.class));
        });

        binding.forgotPassword.setOnClickListener(v -> {
            String email = binding.emailEdt.getText().toString().trim();

            if (email.isEmpty()) {
                Toast.makeText(this, "Enter your email first", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(this, "Enter valid email", Toast.LENGTH_SHORT).show();
                return;
            }

            binding.loginBtn.setEnabled(false);

            auth.sendPasswordResetEmail(email)
                    .addOnCompleteListener(task -> {
                        binding.loginBtn.setEnabled(true);

                        if (task.isSuccessful()) {
                            Toast.makeText(this, "Reset link sent to your email", Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(this,
                                    task.getException() != null ?
                                            task.getException().getMessage() :
                                            "Failed to send reset email",
                                    Toast.LENGTH_LONG).show();
                        }
                    });
        });

        binding.loginBtn.setOnClickListener(view -> {

            String email = binding.emailEdt.getText().toString().trim();
            String password = binding.passwordEdt.getText().toString().trim();

            if (!validateInput(email, password)) return;

            binding.loginBtn.setEnabled(false);

            auth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener(task -> {

                        binding.loginBtn.setEnabled(true);

                        if (task.isSuccessful()) {

                            Toast.makeText(this, "Login Successful", Toast.LENGTH_SHORT).show();

                            startActivity(new Intent(LoginActivity.this, MainActivity.class));
                            finish();

                        } else {
                            Toast.makeText(this,
                                    task.getException() != null ?
                                            task.getException().getMessage() :
                                            "Login failed",
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
        });
    }
    private boolean validateInput(String email, String password) {

        if (email.isEmpty()) {
            binding.emailEdt.setError("Email required");
            return false;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.emailEdt.setError("Invalid email");
            return false;
        }

        if (password.isEmpty()) {
            binding.passwordEdt.setError("Password required");
            return false;
        }

        if (password.length() < 6) {
            binding.passwordEdt.setError("Minimum 6 characters required");
            return false;
        }

        return true;
    }
}