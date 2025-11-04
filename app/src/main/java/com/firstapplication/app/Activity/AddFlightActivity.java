package com.firstapplication.app.Activity;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import com.firstapplication.app.Model.Flight;
import com.firstapplication.app.R;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AddFlightActivity extends AppCompatActivity {

    private EditText airlineNameEdit, arriveTimeEdit, dateEdit, numberSeatEdit, priceEdit, logoUrlEdit;
    private Spinner fromSpinner, toSpinner, classSpinner;
    private AppCompatButton addBtn;

    private boolean isEditMode = false;
    private Flight flightToEdit;
    private DatabaseReference flightsRef;
    private String flightId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_flight2);

        // 🔹 Inicijalizacija polja
        airlineNameEdit = findViewById(R.id.airlineNameEdit);
        arriveTimeEdit = findViewById(R.id.arriveTimeEdit);
        dateEdit = findViewById(R.id.dateEdit);
        numberSeatEdit = findViewById(R.id.numberSeatEdit);
        priceEdit = findViewById(R.id.priceEdit);
        logoUrlEdit = findViewById(R.id.logoUrlEdit);
        fromSpinner = findViewById(R.id.fromSpinner);
        toSpinner = findViewById(R.id.toSpinner);
        classSpinner = findViewById(R.id.classSpinner);
        addBtn = findViewById(R.id.addBtn);

        flightsRef = FirebaseDatabase.getInstance().getReference("Flights");

        // 🔸 Provera da li je došao Intent za Edit
        if (getIntent() != null && getIntent().getBooleanExtra("edit_mode", false)) {
            isEditMode = true;
            flightToEdit = (Flight) getIntent().getSerializableExtra("flight");
            flightId = getIntent().getStringExtra("flight_id");

            if (flightToEdit != null && (flightToEdit.getId() == null || flightToEdit.getId().isEmpty())) {
                flightToEdit.setId(flightId);
            }

            if (flightToEdit != null) {
                populateFields(flightToEdit);
            }

            addBtn.setText("Update Flight");
        }

        // 🔹 Učitaj lokacije iz baze za spinner-e
        loadLocationsForSpinners();

        // 🔹 Učitaj klase sedišta
        setupClassSpinner();

        // 🔹 Listener za dugme (Add ili Update)
        addBtn.setOnClickListener(v -> {
            if (isEditMode) updateFlight();
            else saveNewFlight();
        });
    }


    private void populateFields(Flight flight) {
        if (flight == null) return;

        airlineNameEdit.setText(flight.getAirlineName());
        arriveTimeEdit.setText(flight.getArriveTime());
        dateEdit.setText(flight.getDate());
        logoUrlEdit.setText(flight.getAirlineLogo());

        if (flight.getNumberSeat() != null)
            numberSeatEdit.setText(String.valueOf(flight.getNumberSeat()));

        if (flight.getPrice() != null)
            priceEdit.setText(String.valueOf(flight.getPrice()));
    }

    /**
     * 🔹 Učitavanje lista lokacija iz Firebase baze
     */
    private void loadLocationsForSpinners() {
        DatabaseReference locationsRef = FirebaseDatabase.getInstance().getReference("Locations");
        List<String> locationNames = new ArrayList<>();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                locationNames
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        fromSpinner.setAdapter(adapter);
        toSpinner.setAdapter(adapter);

        locationsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                locationNames.clear();
                for (DataSnapshot item : snapshot.getChildren()) {
                    String name = item.child("Name").getValue(String.class);
                    if (name != null) locationNames.add(name);
                }
                adapter.notifyDataSetChanged();

                // 🔹 Ako je u edit modu, selektuj postojeće vrednosti
                if (isEditMode && flightToEdit != null) {
                    selectSpinnerValue(fromSpinner, flightToEdit.getFrom());
                    selectSpinnerValue(toSpinner, flightToEdit.getTo());
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(AddFlightActivity.this, "Failed to load locations", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * 🔹 Inicijalizuj class spinner (Economy, Business, First)
     */
    private void setupClassSpinner() {
        List<String> classes = new ArrayList<>();
        classes.add("Economy");
        classes.add("Business");
        classes.add("First");

        ArrayAdapter<String> classAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                classes
        );
        classAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        classSpinner.setAdapter(classAdapter);

        if (isEditMode && flightToEdit != null) {
            selectSpinnerValue(classSpinner, flightToEdit.getClassSeat());
        }
    }

    /**
     * 🔹 Selektuj postojeću vrednost u spinneru
     */
    private void selectSpinnerValue(Spinner spinner, String value) {
        if (value == null) return;
        for (int i = 0; i < spinner.getCount(); i++) {
            Object item = spinner.getItemAtPosition(i);
            if (item != null && item.toString().trim().equalsIgnoreCase(value.trim())) {
                spinner.setSelection(i);
                break;
            }
        }
    }

    /**
     * 🔹 Dodavanje novog leta
     */
    private void saveNewFlight() {
        String airlineName = airlineNameEdit.getText().toString().trim();
        String arriveTime = arriveTimeEdit.getText().toString().trim();
        String date = dateEdit.getText().toString().trim();
        String numberSeatStr = numberSeatEdit.getText().toString().trim();
        String priceStr = priceEdit.getText().toString().trim();
        String logoUrl = logoUrlEdit.getText().toString().trim();

        String from = fromSpinner.getSelectedItem() != null ? fromSpinner.getSelectedItem().toString() : "";
        String to = toSpinner.getSelectedItem() != null ? toSpinner.getSelectedItem().toString() : "";
        String seatClass = classSpinner.getSelectedItem() != null ? classSpinner.getSelectedItem().toString() : "";

        if (TextUtils.isEmpty(airlineName) || TextUtils.isEmpty(from) || TextUtils.isEmpty(to) || TextUtils.isEmpty(date)) {
            Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        int numberSeat = TextUtils.isEmpty(numberSeatStr) ? 0 : Integer.parseInt(numberSeatStr);
        double price = TextUtils.isEmpty(priceStr) ? 0 : Double.parseDouble(priceStr);

        if (price < 0) {
            Toast.makeText(this, "Price cannot be negative", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> data = new HashMap<>();
        data.put("airlineName", airlineName);
        data.put("arriveTime", arriveTime);
        data.put("date", date);
        data.put("numberSeat", numberSeat);
        data.put("airlineLogo", logoUrl);
        data.put("from", from);
        data.put("to", to);
        data.put("classSeat", seatClass);
        data.put("price", price);

        flightsRef.push().setValue(data)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Flight added successfully!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    /**
     * 🔹 Ažuriranje postojećeg leta
     */
    private void updateFlight() {
        if (flightToEdit == null || flightToEdit.getId() == null) {
            Toast.makeText(this, "Error: Missing flight ID", Toast.LENGTH_SHORT).show();
            return;
        }

        String airlineName = airlineNameEdit.getText().toString().trim();
        String arriveTime = arriveTimeEdit.getText().toString().trim();
        String date = dateEdit.getText().toString().trim();
        String numberSeatStr = numberSeatEdit.getText().toString().trim();
        String priceStr = priceEdit.getText().toString().trim();
        String logoUrl = logoUrlEdit.getText().toString().trim();

        String from = fromSpinner.getSelectedItem() != null ? fromSpinner.getSelectedItem().toString() : "";
        String to = toSpinner.getSelectedItem() != null ? toSpinner.getSelectedItem().toString() : "";
        String seatClass = classSpinner.getSelectedItem() != null ? classSpinner.getSelectedItem().toString() : "";

        if (TextUtils.isEmpty(from) || TextUtils.isEmpty(to) || TextUtils.isEmpty(seatClass)) {
            Toast.makeText(this, "Please select all spinner values.", Toast.LENGTH_SHORT).show();
            return;
        }

        int numberSeat = TextUtils.isEmpty(numberSeatStr) ? 0 : Integer.parseInt(numberSeatStr);
        double price = TextUtils.isEmpty(priceStr) ? 0 : Double.parseDouble(priceStr);

        if (price < 0) {
            Toast.makeText(this, "Price cannot be negative", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> updates = new HashMap<>();
        updates.put("airlineName", airlineName);
        updates.put("arriveTime", arriveTime);
        updates.put("date", date);
        updates.put("numberSeat", numberSeat);
        updates.put("airlineLogo", logoUrl);
        updates.put("from", from);
        updates.put("to", to);
        updates.put("classSeat", seatClass);
        updates.put("price", price);

        flightsRef.child(flightToEdit.getId())
                .updateChildren(updates)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Flight updated!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error updating: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}
