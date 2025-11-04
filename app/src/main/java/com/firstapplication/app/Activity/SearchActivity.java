package com.firstapplication.app.Activity;

import android.os.Bundle;
import android.view.View;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.firstapplication.app.Adapter.FlightAdapter;
import com.firstapplication.app.Model.Flight;
import com.firstapplication.app.R;
import com.firstapplication.app.databinding.ActivitySearchBinding;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class SearchActivity extends BaseActivity {

  private ActivitySearchBinding binding;
  private String from, to, date;
  private int numPassenger;

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    binding = ActivitySearchBinding.inflate(getLayoutInflater());
    setContentView(binding.getRoot());

    getIntentExtra();
    initRecyclerView();
    setVariable();
    fetchFlightsFromFirebase();
  }

  private void setVariable() {
    binding.backBtn.setOnClickListener(v -> finish());
  }

  private void getIntentExtra() {
    from = getIntent().getStringExtra("from");
    to = getIntent().getStringExtra("to");
    date = getIntent().getStringExtra("date");
  }

  private ArrayList<Flight> flightList;
  private FlightAdapter adapter;

  private void initRecyclerView() {
    flightList = new ArrayList<>();
    adapter = new FlightAdapter(flightList);
    binding.searchView.setLayoutManager(new LinearLayoutManager(this));
    binding.searchView.setAdapter(adapter);

    binding.progressBarSearch.setVisibility(View.VISIBLE);



  }

  private void fetchFlightsFromFirebase() {
    DatabaseReference myRef = FirebaseDatabase.getInstance().getReference("Flights");
    Query query = myRef.orderByChild("from").equalTo(from);

    query.addListenerForSingleValueEvent(new ValueEventListener() {
      @Override
      public void onDataChange(@NonNull DataSnapshot snapshot) {
        flightList.clear();

        if (snapshot.exists()) {
          for (DataSnapshot data : snapshot.getChildren()) {
            Flight flight = data.getValue(Flight.class);
            if (flight != null && flight.getTo().equals(to)) {
              flightList.add(flight);
            }

          }
        }

        adapter.notifyDataSetChanged();
        binding.progressBarSearch.setVisibility(View.GONE);


      }

      @Override
      public void onCancelled(@NonNull DatabaseError error) {
        Log.e("SearchActivity", "Firebase error: " + error.getMessage());
        binding.progressBarSearch.setVisibility(View.GONE);
      }
    });
  }
}
