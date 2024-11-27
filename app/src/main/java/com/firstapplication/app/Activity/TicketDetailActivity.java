package com.firstapplication.app.Activity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.firstapplication.app.Model.Flight;
import com.firstapplication.app.R;
import com.firstapplication.app.databinding.ActivityTicketDetailBinding;

public class TicketDetailActivity extends AppCompatActivity {

    private ActivityTicketDetailBinding binding;
    private Flight flight;
    AppCompatButton download_btn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTicketDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        download_btn = findViewById(R.id.downloadTicketBtn);
        getIntentExtra();
        setVariable();

        download_btn.setOnClickListener(new View.OnClickListener() {
          @Override
          public void onClick(View v) {
            Intent intent = new Intent(TicketDetailActivity.this,IntroActivity.class);
            Toast.makeText(TicketDetailActivity.this, "Downloaded file!", Toast.LENGTH_SHORT).show();
            startActivity(intent);
          }
        });

    }


  private void setVariable() {
      binding.backBtn.setOnClickListener(v -> finish());

      binding.fromTxt.setText(flight.getFromShort());
      binding.fromSmallTxt.setText(flight.getFrom());
      binding.toTxt.setText(flight.getTo());
      binding.toShortTxt.setText(flight.getToShort());
      binding.toSmallTxt.setText(flight.getTo());
      binding.dateTxt.setText(flight.getDate());
      binding.timeTxt.setText(flight.getTime());
      binding.arrivalTxt.setText(flight.getArriveTime());
      binding.classTxt.setText(flight.getClassSeat());
      binding.priceTxt.setText("$"+flight.getPrice());
      binding.airlines.setText(flight.getAirlineName());
      binding.seatsTxt.setText(flight.getPassenger());

    Glide.with(TicketDetailActivity.this)
      .load(flight.getAirlineLogo())
      .into(binding.logo);

  }

  private void getIntentExtra() {

      flight = (Flight) getIntent().getSerializableExtra("flight");


  }


}
