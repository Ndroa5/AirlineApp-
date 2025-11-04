package com.firstapplication.app.Activity;

import android.content.Intent;
import android.os.Bundle;

import com.firstapplication.app.R;
import com.firstapplication.app.databinding.ActivityIntroBinding;

public class IntroActivity extends BaseActivity {
private ActivityIntroBinding binding;

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState); //pozivanje roditeljske klase BaseActivity
    binding = ActivityIntroBinding.inflate(getLayoutInflater());
    setContentView(binding.getRoot());


    binding.startBtn.setOnClickListener(v -> startActivity(new Intent(IntroActivity.this, LoginInActivity.class)));

    binding.guestBtn.setOnClickListener(v -> startActivity(new Intent(IntroActivity.this, GuestMainActivity.class)));

  }

}
