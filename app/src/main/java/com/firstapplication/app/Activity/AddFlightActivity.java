package com.firstapplication.app.Activity;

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

import com.firstapplication.app.R;

public class AddFlightActivity extends AppCompatActivity {
AppCompatButton btn;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_flight2);
        btn = findViewById(R.id.addBtn);
        btn.setOnClickListener(new View.OnClickListener() {
          @Override
          public void onClick(View v) {
//            Intent intent = new Intent(AddFlightActivity.this,)
            Toast.makeText(AddFlightActivity.this, "Add to base!", Toast.LENGTH_SHORT).show();
          }
        });

    }
}
