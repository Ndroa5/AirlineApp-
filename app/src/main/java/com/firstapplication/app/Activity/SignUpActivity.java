package com.firstapplication.app.Activity;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.firstapplication.app.R;
import com.google.firebase.auth.FirebaseAuth;

import java.util.Calendar;

public class SignUpActivity extends AppCompatActivity {

  private EditText nameEditText, emailEditText, passwordEditText, repeatPasswordEditText, birthDateEditText;
  private RadioGroup genderRadioGroup;
  private FirebaseAuth mAuth;

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.activity_sign_up);

    // Inicijalizacija Firebase autentifikacije
    mAuth = FirebaseAuth.getInstance();

    // Inicijalizacija polja iz XML-a
    nameEditText = findViewById(R.id.editTextTextName);
    emailEditText = findViewById(R.id.editTextTextEmail);
    passwordEditText = findViewById(R.id.editTextTextPassword);
    repeatPasswordEditText = findViewById(R.id.editTextTextRepeatPassword);
    birthDateEditText = findViewById(R.id.editTextBirthDate);
    genderRadioGroup = findViewById(R.id.radioGroupGender);

    // Klik na EditText za datum rođenja otvara DatePicker
    birthDateEditText.setOnClickListener(v -> showDatePickerDialog());

    // Klik na dugme za registraciju
    findViewById(R.id.button2).setOnClickListener(v -> registerUser());
  }

  private void showDatePickerDialog() {
    // Dobijanje trenutnog datuma
    final Calendar calendar = Calendar.getInstance();
    int year = calendar.get(Calendar.YEAR);
    int month = calendar.get(Calendar.MONTH);
    int day = calendar.get(Calendar.DAY_OF_MONTH);

    // Kreiranje DatePickerDialog-a
    DatePickerDialog datePickerDialog = new DatePickerDialog(
      SignUpActivity.this,
      (view, yearSelected, monthSelected, daySelected) -> {
        // Postavljanje odabranog datuma u EditText
        String selectedDate = daySelected + "/" + (monthSelected + 1) + "/" + yearSelected;
        birthDateEditText.setText(selectedDate);
      },
      year, month, day
    );
    datePickerDialog.show();
  }

  private void registerUser() {
    String name = nameEditText.getText().toString().trim();
    String email = emailEditText.getText().toString().trim();
    String password = passwordEditText.getText().toString().trim();
    String repeatPassword = repeatPasswordEditText.getText().toString().trim();
    String birthDate = birthDateEditText.getText().toString().trim();
    int selectedGenderId = genderRadioGroup.getCheckedRadioButtonId();

    // Validacija unosa
    if (TextUtils.isEmpty(name)) {
      nameEditText.setError("Enter your name");
      return;
    }

    if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
      emailEditText.setError("Please enter a correct email address");
      return;
    }

    if (TextUtils.isEmpty(password) || password.length() < 6) {
      passwordEditText.setError("Password must have at least 6 characters");
      return;
    }

    if (!password.equals(repeatPassword)) {
      repeatPasswordEditText.setError("Passwords do not match");
      return;
    }

    if (TextUtils.isEmpty(birthDate)) {
      birthDateEditText.setError("Enter your birthdate");
      return;
    }

    if (selectedGenderId == -1) {
      Toast.makeText(this, "Select your gender", Toast.LENGTH_SHORT).show();
      return;
    }

    RadioButton selectedGenderButton = findViewById(selectedGenderId);
    String gender = selectedGenderButton.getText().toString();

    // Firebase logika za kreiranje novog korisnika
    mAuth.createUserWithEmailAndPassword(email, password)
      .addOnCompleteListener(this, task -> {
        if (task.isSuccessful()) {
          Toast.makeText(SignUpActivity.this, "Registration successful", Toast.LENGTH_SHORT).show();
          // Prebacujemo korisnika na MainActivity nakon uspešne registracije
          startActivity(new Intent(SignUpActivity.this, MainActivity.class));
          finish();
        } else {
          Toast.makeText(SignUpActivity.this, "Try later again", Toast.LENGTH_SHORT).show();
          startActivity(new Intent(SignUpActivity.this, IntroActivity.class));
          finish();
        }
      });
  }
}
