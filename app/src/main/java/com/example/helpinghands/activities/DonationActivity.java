
package com.example.helpinghands.activities;

import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;


import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Calendar;


import androidx.appcompat.app.AppCompatActivity;

import com.example.helpinghands.R;
import com.example.helpinghands.database.DatabaseHelper;

public class DonationActivity extends AppCompatActivity {

    private EditText etDonationAmount;
    private Button btnDonate;
    private DatabaseHelper databaseHelper;

    private int donorId;
    private int requestId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_donation);

        TextView tvDonationDate = findViewById(R.id.tvDonationDate);

        String currentDate = new SimpleDateFormat(
                "dd MMMM yyyy",
                Locale.getDefault()
        ).format(new Date());

        tvDonationDate.setText("Donation Date: " + currentDate);

        databaseHelper = new DatabaseHelper(this);

        etDonationAmount = findViewById(R.id.etDonationAmount);
        btnDonate = findViewById(R.id.btnDonate);

        donorId = getIntent().getIntExtra("USER_ID", -1);
        requestId = getIntent().getIntExtra("REQUEST_ID", -1);

        if (donorId == -1 || requestId == -1) {
            Toast.makeText(this, "Invalid donation details", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        btnDonate.setOnClickListener(v -> makeDonation());
    }

    private void makeDonation() {
        String amountText = etDonationAmount.getText().toString().trim();

        if (amountText.isEmpty()) {
            etDonationAmount.setError("Enter donation amount");
            return;
        }

        double amount;

        try {
            amount = Double.parseDouble(amountText);
        } catch (NumberFormatException e) {
            etDonationAmount.setError("Enter a valid amount");
            return;
        }

        if (amount <= 0 || Double.isInfinite(amount) || Double.isNaN(amount)) {
            etDonationAmount.setError("Enter an amount greater than zero");
            return;
        }

        boolean success = databaseHelper.recordDonation(
                donorId,
                requestId,
                amount
        );

        if (success) {
            Toast.makeText(
                    this,
                    "Donation recorded successfully!",
                    Toast.LENGTH_LONG
            ).show();

            finish();
        } else {
            showDonationError(amount);
        }
    }

    private void showDonationError(double amount) {

        double target = databaseHelper.getRequestTargetAmount(requestId);
        double collected = databaseHelper.getCollectedAmount(requestId);

        double remaining = target - collected;

        if (remaining <= 0) {
            Toast.makeText(
                    this,
                    "This request is already fully funded.",
                    Toast.LENGTH_LONG
            ).show();

        } else if (amount > remaining) {
            Toast.makeText(
                    this,
                    String.format(
                            Locale.getDefault(),
                            "Only ₹%.2f remaining for this request.",
                            remaining
                    ),
                    Toast.LENGTH_LONG
            ).show();

        } else {
            Toast.makeText(
                    this,
                    "Unable to record donation. Please try again.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }
}
