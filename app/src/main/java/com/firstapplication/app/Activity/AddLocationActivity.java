package com.firstapplication.app.Activity;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import com.firstapplication.app.R;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

public class AddLocationActivity extends AppCompatActivity {

    private EditText locationNameEdit;
    private AppCompatButton saveLocationBtn;
    private DatabaseReference locationsRef;

    private boolean isEditMode = false;
    private long editId = -1; // ID ako je edit
    private String oldName = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_location);

        locationNameEdit = findViewById(R.id.locationNameEdit); //EditText polje gde korisnik upisuje ime lokacije
        saveLocationBtn = findViewById(R.id.saveLocationBtn);
        locationsRef = FirebaseDatabase.getInstance().getReference("Locations"); //referenca na čvor "Locations" u Firebase bazi podatak

        //  proveravamo da li je stigao "edit" intent
        if (getIntent() != null && getIntent().getBooleanExtra("edit_mode", false)) {
            isEditMode = true;
            editId = getIntent().getLongExtra("location_id", -1);
            oldName = getIntent().getStringExtra("location_name");

            locationNameEdit.setText(oldName);
            saveLocationBtn.setText("Update Location");
        }

        saveLocationBtn.setOnClickListener(v -> {
            if (isEditMode) {
                updateLocation();
            } else {
                saveNewLocation();
            }
        });
    }

    // 🔹 Dodavanje nove lokacije
    private void saveNewLocation() {
        String name = locationNameEdit.getText().toString().trim();
        if (TextUtils.isEmpty(name)) {
            locationNameEdit.setError("Enter a location name");
            return;
        }

        Map<String, Object> data = new HashMap<>();
        data.put("Name", name);
        data.put("Id", System.currentTimeMillis());

        locationsRef.push().setValue(data)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Location added!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    // 🔹 Ažuriranje postojeće lokacije
    private void updateLocation() {
        String newName = locationNameEdit.getText().toString().trim();
        if (TextUtils.isEmpty(newName)) {
            locationNameEdit.setError("Enter a location name");
            return;
        }

        locationsRef.orderByChild("Id").equalTo(editId)
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.exists()) {
                        for (DataSnapshot item : snapshot.getChildren()) {
                            item.getRef().child("Name").setValue(newName);
                        }
                        Toast.makeText(this, "Location updated!", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(this, "Location not found!", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}
