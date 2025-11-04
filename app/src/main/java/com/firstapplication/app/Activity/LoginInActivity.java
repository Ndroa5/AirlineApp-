package com.firstapplication.app.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.firstapplication.app.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class LoginInActivity extends AppCompatActivity {

  private EditText emailEditText, passwordEditText;
  private FirebaseAuth mAuth; //objekat za komunikaciju sa firebase serverima

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.activity_login_in);

    mAuth = FirebaseAuth.getInstance();

    emailEditText = findViewById(R.id.editTextTextPersonName);
    passwordEditText = findViewById(R.id.editTextTextPassword);

    findViewById(R.id.button_login).setOnClickListener(v -> loginUser());
    findViewById(R.id.button_signup).setOnClickListener(v ->
            startActivity(new Intent(LoginInActivity.this, SignUpActivity.class)));
  }

  private void loginUser() {
    String email = emailEditText.getText().toString().trim();
    String password = passwordEditText.getText().toString().trim();

    if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
      emailEditText.setError("Invalid email address");
      return;
    }

    if (TextUtils.isEmpty(password)) {
      passwordEditText.setError("Please enter your password");
      return;
    }

    mAuth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(this, task -> {
              if (task.isSuccessful()) {
                FirebaseUser user = mAuth.getCurrentUser();

                if (user != null && user.getEmail() != null) {
                  // 🔹 Provera za admin nalog (case-insensitive)
                  if (user.getEmail().equalsIgnoreCase("admin@skybird.com")) {
                    Toast.makeText(LoginInActivity.this, "Welcome, Admin!", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(LoginInActivity.this, AdminPanelActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                  } else {
                    Toast.makeText(LoginInActivity.this, "Welcome back!", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(LoginInActivity.this, MainActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                  }

                }
              } else {
                Toast.makeText(LoginInActivity.this, "Login failed. Check your credentials.", Toast.LENGTH_SHORT).show();
              }
            });
  }
}