package com.firstapplication.app.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.firstapplication.app.R;

public class LoginInActivity extends AppCompatActivity {

  private EditText emailEditText, passwordEditText;
  private FirebaseAuth mAuth;

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.activity_login_in);

    // Initialize FirebaseAuth
    mAuth = FirebaseAuth.getInstance();

    emailEditText = findViewById(R.id.editTextTextPersonName);
    passwordEditText = findViewById(R.id.editTextTextPassword);

    // Login button click
    findViewById(R.id.button_login).setOnClickListener(v -> loginUser());

    // Sign-up button click
    findViewById(R.id.button_signup).setOnClickListener(v -> {
      // Navigate to SignUpActivity
      startActivity(new Intent(LoginInActivity.this, SignUpActivity.class));
    });
  }

  private void loginUser() {
    String email = emailEditText.getText().toString().trim();
    String password = passwordEditText.getText().toString().trim();

    if (TextUtils.isEmpty(email)) {
      emailEditText.setError("Please enter a valid email address");
      return;
    }

    if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
      emailEditText.setError("Invalid email address");
      return;
    }

    if (TextUtils.isEmpty(password)) {
      passwordEditText.setError("Please enter your password");
      return;
    }

    // User login
    mAuth.signInWithEmailAndPassword(email, password)
      .addOnCompleteListener(this, task -> {
        if (task.isSuccessful()) {
          FirebaseUser user = mAuth.getCurrentUser();
          if (user != null) {
            if (email.equals("admin@skybird.com")) {
              // Redirect to AdminPanelActivity for admin
              startActivity(new Intent(LoginInActivity.this, AdminPanelActivity.class));
            } else {
              // Redirect to MainActivity for regular users
              startActivity(new Intent(LoginInActivity.this, MainActivity.class));
            }
            finish();
          }
        } else {
          // If login fails, show error
          Toast.makeText(LoginInActivity.this, "Login failed.", Toast.LENGTH_SHORT).show();
        }
      });
  }
}
