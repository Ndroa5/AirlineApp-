package com.firstapplication.app.Activity;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.FileProvider;

import android.os.Bundle;

import com.bumptech.glide.Glide;
import com.firstapplication.app.Model.Flight;
import com.firstapplication.app.R;
import com.firstapplication.app.databinding.ActivityTicketDetailBinding;

import java.io.File;

public class TicketDetailActivity extends AppCompatActivity {

    private ActivityTicketDetailBinding binding;
    private Flight flight;
    private AppCompatButton download_btn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTicketDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        download_btn = findViewById(R.id.downloadTicketBtn);
        getIntentExtra();
        setVariable();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }


        download_btn.setOnClickListener(v -> {
            new android.app.AlertDialog.Builder(TicketDetailActivity.this)
                    .setTitle("Payment Confirmation")
                    .setMessage("Proceed to pay $" + flight.getPrice() + " ?")
                    .setPositiveButton("Pay", (dialog, which) -> generateTicketPDF())
                    .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                    .show();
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
        binding.priceTxt.setText("$" + flight.getPrice());
        binding.airlines.setText(flight.getAirlineName());
        binding.seatsTxt.setText(flight.getPassenger());

        Glide.with(this)
                .load(flight.getAirlineLogo())
                .into(binding.logo);
    }

    private void getIntentExtra() {
        flight = (Flight) getIntent().getSerializableExtra("flight");
    }

    private void generateTicketPDF() {
        try {
            String fileName = "ticket_" + System.currentTimeMillis() + ".pdf";
            File pdfFile = new File(getExternalFilesDir(null), fileName);

            com.itextpdf.text.Document document = new com.itextpdf.text.Document();
            com.itextpdf.text.pdf.PdfWriter.getInstance(document, new java.io.FileOutputStream(pdfFile));
            document.open();

            document.add(new com.itextpdf.text.Paragraph("✈️ Flight Ticket"));
            document.add(new com.itextpdf.text.Paragraph("-------------------------"));
            document.add(new com.itextpdf.text.Paragraph("From: " + flight.getFrom()));
            document.add(new com.itextpdf.text.Paragraph("To: " + flight.getTo()));
            document.add(new com.itextpdf.text.Paragraph("Date: " + flight.getDate()));
            document.add(new com.itextpdf.text.Paragraph("Time: " + flight.getTime()));
            document.add(new com.itextpdf.text.Paragraph("Airline: " + flight.getAirlineName()));
            document.add(new com.itextpdf.text.Paragraph("Class: " + flight.getClassSeat()));
            document.add(new com.itextpdf.text.Paragraph("Seats: " + flight.getPassenger()));
            document.add(new com.itextpdf.text.Paragraph("Price: $" + flight.getPrice()));
            document.add(new com.itextpdf.text.Paragraph("-------------------------"));
            document.add(new com.itextpdf.text.Paragraph("Thank you for choosing our service!"));

            document.close();

            Toast.makeText(this, "Ticket downloaded!", Toast.LENGTH_SHORT).show();
            showDownloadNotification(pdfFile);

            // Povratak na glavnu
            Intent intent = new Intent(TicketDetailActivity.this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);

        } catch (Exception e) {
            Toast.makeText(this, "Error creating PDF: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void showDownloadNotification(File pdfFile) {
        String channelId = "download_channel";
        String channelName = "Ticket Downloads";

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    channelId,
                    channelName,
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) manager.createNotificationChannel(channel);
        }

        Uri fileUri = FileProvider.getUriForFile(
                this,
                getPackageName() + ".provider",
                pdfFile
        );

        Intent openIntent = new Intent(Intent.ACTION_VIEW);
        openIntent.setDataAndType(fileUri, "application/pdf");
        openIntent.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                this,
                0,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, channelId)
                .setSmallIcon(R.drawable.ic_download) // dodaj malu ikonu u res/drawable
                .setContentTitle("Ticket Downloaded")
                .setContentText("Tap to open your ticket")
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                return;
            }
        }

        NotificationManagerCompat.from(this).notify(1, builder.build());
    }
}
