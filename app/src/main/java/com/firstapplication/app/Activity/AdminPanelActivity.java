package com.firstapplication.app.Activity;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.firstapplication.app.R;
import com.firstapplication.app.databinding.ActivityAdminPanelBinding;
import android.content.Intent;
import android.widget.ImageView;
import com.google.firebase.auth.FirebaseAuth;


public class AdminPanelActivity extends AppCompatActivity {

  private ActivityAdminPanelBinding binding;

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    binding = ActivityAdminPanelBinding.inflate(getLayoutInflater());
    setContentView(binding.getRoot());

    ImageView logoutIcon = findViewById(R.id.imageView4);

    logoutIcon.setOnClickListener(v -> {
      new android.app.AlertDialog.Builder(AdminPanelActivity.this)
              .setTitle("Logout")
              .setMessage("Are you sure you want to logout?")
              .setPositiveButton("Yes", (dialog, which) -> {
                FirebaseAuth.getInstance().signOut();
                Intent intent = new Intent(AdminPanelActivity.this, IntroActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
              })
              .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
              .show();
    });



    binding.manageFlights.setOnClickListener(v -> {
      Intent intent = new Intent(AdminPanelActivity.this, ManageFlights.class);
      startActivity(intent);
    });


    binding.manageLoc.setOnClickListener(v -> {
      Intent intent = new Intent(AdminPanelActivity.this, ManageLocations.class);
      startActivity(intent);
    });
  }




}
