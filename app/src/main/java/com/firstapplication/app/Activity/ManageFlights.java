package com.firstapplication.app.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.firstapplication.app.Adapter.FlightAdminAdapter;
import com.firstapplication.app.Model.Flight;
import com.firstapplication.app.R;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class ManageFlights extends AppCompatActivity implements FlightAdminAdapter.OnFlightClickListener {

    private RecyclerView recyclerView;
    private MaterialButton addFlightButton;
    private List<Flight> flightList = new ArrayList<>();
    private FlightAdminAdapter adapter;
    private DatabaseReference flightsRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_flights);

        recyclerView = findViewById(R.id.flightsRecyclerView);
        addFlightButton = findViewById(R.id.add_flight_button);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new FlightAdminAdapter(flightList, this);
        recyclerView.setAdapter(adapter);

        flightsRef = FirebaseDatabase.getInstance().getReference("Flights");

        loadFlights();

        addFlightButton.setOnClickListener(v -> {  //vodi na stranicu AddFlight
            startActivity(new Intent(ManageFlights.this, AddFlightActivity.class));
        });
    }

    private void loadFlights() {
        //Učitavanje svih letova iz Firebase baze
        flightsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                flightList.clear();
                for (DataSnapshot snap : snapshot.getChildren()) {
                    Flight flight = snap.getValue(Flight.class);
                    if (flight != null) {
                        // 🔹 Sačuvaj Firebase ključ
                        flight.setId(snap.getKey());
                        flightList.add(flight);
                    }
                }
                adapter.updateList(flightList);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ManageFlights.this, "Failed to load flights", Toast.LENGTH_SHORT).show();
            }
        });
    }


    @Override
    public void onEditClick(Flight flight) {
        Intent intent = new Intent(ManageFlights.this, AddFlightActivity.class);
        intent.putExtra("edit_mode", true); //popunjeni podaci leta
        intent.putExtra("flight", flight);
        intent.putExtra("flight_id", flight.getId());
        startActivity(intent);
    }

    @Override
    public void onDeleteClick(Flight flight) {
        if (flight.getId() == null || flight.getId().isEmpty()) {
            Toast.makeText(this, "Error: Flight ID missing", Toast.LENGTH_SHORT).show();
            return;
        }

        flightsRef.child(flight.getId()).removeValue() //uklanja samo taj let koji odaberemo
                .addOnSuccessListener(aVoid ->
                        Toast.makeText(ManageFlights.this, "Flight deleted successfully!", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e ->
                        Toast.makeText(ManageFlights.this, "Error deleting flight: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}
