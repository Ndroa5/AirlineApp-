package com.firstapplication.app.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.firstapplication.app.Adapter.LocationAdapter;
import com.firstapplication.app.Model.Location;
import com.firstapplication.app.R;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.android.material.button.MaterialButton;
import androidx.appcompat.widget.AppCompatButton;


import java.util.ArrayList;
import java.util.List;

public class ManageLocations extends AppCompatActivity implements LocationAdapter.OnLocationClickListener {

    private RecyclerView recyclerView;
    private AppCompatButton addButton;
    private List<Location> locationsList = new ArrayList<>();
    private DatabaseReference locationsRef;
    private LocationAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_locations);

        recyclerView = findViewById(R.id.locationsRecyclerView);
        addButton = findViewById(R.id.add_location_button);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new LocationAdapter(locationsList, this);
        recyclerView.setAdapter(adapter);

        locationsRef = FirebaseDatabase.getInstance().getReference("Locations");

        try {
            loadLocations();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error while loading locations: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }


        addButton.setOnClickListener(v -> {
            startActivity(new Intent(ManageLocations.this, AddLocationActivity.class));
        });
    }

    private void loadLocations() { //prikazuje listu letova iz baze
        locationsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                locationsList.clear();
                for (DataSnapshot item : snapshot.getChildren()) {
                    Location loc = item.getValue(Location.class);
                    if (loc != null) {
                        locationsList.add(loc);
                    }
                }
                adapter.updateList(locationsList);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ManageLocations.this, "Failed to load locations", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onEditClick(Location location) {
        Intent intent = new Intent(ManageLocations.this, AddLocationActivity.class);
        intent.putExtra("edit_mode", true);
        intent.putExtra("location_id", location.getId());
        intent.putExtra("location_name", location.getName());
        startActivity(intent);
    }


    @Override
    public void onDeleteClick(Location location) {
        locationsRef.orderByChild("Id").equalTo(location.getId())
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        for (DataSnapshot item : snapshot.getChildren()) {
                            item.getRef().removeValue();
                        }
                        Toast.makeText(ManageLocations.this, "Deleted: " + location.getName(), Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(ManageLocations.this, "Error deleting", Toast.LENGTH_SHORT).show();
                    }
                });
    }
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1 && resultCode == RESULT_OK) {
            loadLocations(); // ponovo učitaj listu odmah
        }
    }



}
