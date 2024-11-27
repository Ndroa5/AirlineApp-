package com.firstapplication.app.Activity;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.firstapplication.app.Model.Location;
import com.firstapplication.app.R;
import com.firstapplication.app.databinding.ActivityMainBinding;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class GuestMainActivity extends BaseActivity {
  private ActivityMainBinding binding;
  private int adultPassenger = 1, childPassenger = 1;
  private SimpleDateFormat dateFormat = new SimpleDateFormat("d MMM, yyyy", Locale.ENGLISH);
  private Calendar calendar = Calendar.getInstance();
  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);

    binding = ActivityMainBinding.inflate(getLayoutInflater());
    setContentView(binding.getRoot());

    initLocations();
    initPassengers();
    initClassSeat();
    initDatePickup();
    setVariable();
  }

  private void setVariable() {
    binding.searchBtn.setOnClickListener(v -> {
      showRegistrationDialog();
    });
  }

  private void showRegistrationDialog() {
    AlertDialog.Builder builder = new AlertDialog.Builder(this);
    builder.setTitle("Registration Required");
    builder.setMessage("You need to register if you want to see all flights.");

    // Add Sign Up button
    builder.setPositiveButton("Sign Up", (dialog, which) -> {
      // Go to SignUpActivity
      Intent intent = new Intent(GuestMainActivity.this, SignUpActivity.class);
      startActivity(intent);
    });

    // Add Cancel button
    builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

    // Create and show the dialog
    AlertDialog dialog = builder.create();
    dialog.show();
  }

  // Ostatak koda ostaje isti kao u MainActivity
  private void initDatePickup() {
    Calendar calendarToday = Calendar.getInstance();
    String currentDate = dateFormat.format(calendarToday.getTime());
    binding.departureDateTxt.setText(currentDate);

    Calendar calendarTomorrow = Calendar.getInstance();
    calendarTomorrow.add(Calendar.DAY_OF_YEAR, 1);
    String tomorrowDate = dateFormat.format(calendarTomorrow.getTime());
    binding.returnDateTxt.setText(tomorrowDate);

    binding.departureDateTxt.setOnClickListener( v -> showDatePickerDialog(binding.departureDateTxt));
    binding.returnDateTxt.setOnClickListener(v -> showDatePickerDialog(binding.returnDateTxt));
  }

  private void initClassSeat() {
    binding.progressBarClass.setVisibility(View.VISIBLE);
    ArrayList<String> list = new ArrayList<>();
    list.add("Buisness Class");
    list.add("First Class");
    list.add("Economy Class");

    ArrayAdapter<String> adapter = new ArrayAdapter<>(GuestMainActivity.this, R.layout.sp_item,list);
    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

    binding.classSp.setAdapter(adapter);
    binding.progressBarClass.setVisibility(View.GONE);
  }

  private void initPassengers() {
    binding.plusAdultBtn.setOnClickListener(v -> {
      adultPassenger++;
      binding.AdultTxt.setText(adultPassenger + "Adult");
    });

    binding.minusAdultBtn.setOnClickListener(v -> {
      if (adultPassenger>1)
      {
        adultPassenger--;
        binding.AdultTxt.setText(adultPassenger + "Adult");
      }
    });

    binding.plusChildBtn.setOnClickListener(v -> {
      childPassenger++;
      binding.childTxt.setText(childPassenger + "Child");
    });

    binding.minusChildBtn.setOnClickListener(v -> {
      if(childPassenger>0)
      {
        childPassenger--;
        binding.childTxt.setText(childPassenger + "Text");
      }
    });
  }

  private void initLocations() {
    binding.progressBarFrom.setVisibility(View.VISIBLE);
    binding.progressBarTo.setVisibility(View.VISIBLE);

    DatabaseReference myRef = database.getReference("Locations");
    ArrayList<Location> list = new ArrayList<>();

    myRef.addListenerForSingleValueEvent(new ValueEventListener() {
      @Override
      public void onDataChange(@NonNull DataSnapshot snapshot) {
        if(snapshot.exists())
        {
          for(DataSnapshot issue: snapshot.getChildren())
          {
            list.add(issue.getValue(Location.class));
          }
          ArrayAdapter<Location> adapter = new ArrayAdapter<>(GuestMainActivity.this, R.layout.sp_item, list);
          adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
          binding.fromSp.setAdapter(adapter);
          binding.toSp.setAdapter(adapter);
          binding.fromSp.setSelection(1);
          binding.progressBarFrom.setVisibility(View.GONE);
          binding.progressBarTo.setVisibility(View.GONE);
        }
      }

      @Override
      public void onCancelled(@NonNull DatabaseError error) {

      }
    });
  }

  private void showDatePickerDialog(TextView textView)
  {
    int year = calendar.get(Calendar.YEAR);
    int month = calendar.get(Calendar.MONTH);
    int day = calendar.get(Calendar.DAY_OF_MONTH);

    DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, selectedYear, selectedMonth, selectedDay) -> {
      calendar.set(selectedYear, selectedMonth, selectedDay);
      String formattedDate = dateFormat.format(calendar.getTime());
      textView.setText(formattedDate);
    }, year, month, day);
    datePickerDialog.show();
  }
}
