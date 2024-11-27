package com.firstapplication.app.Activity;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.firstapplication.app.R;
import com.firstapplication.app.databinding.ActivityAdminPanelBinding;

public class AdminPanelActivity extends AppCompatActivity {

  private ActivityAdminPanelBinding binding;

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    binding = ActivityAdminPanelBinding.inflate(getLayoutInflater());
    setContentView(binding.getRoot());

     //Kada se klikne na dugme za upravljanje letovima (manage flights), vodi na ManageFlightsActivity
    binding.manageFlights.setOnClickListener(v -> {
      Intent intent = new Intent(AdminPanelActivity.this, ManageFlights.class);
      startActivity(intent);
    });

     //Kada se klikne na dugme za upravljanje lokacijama (manage locations), vodi na ManageLocationsActivity
    binding.manageLoc.setOnClickListener(v -> {
      Intent intent = new Intent(AdminPanelActivity.this, ManageLocations.class);
      startActivity(intent);
    });
  }


}
