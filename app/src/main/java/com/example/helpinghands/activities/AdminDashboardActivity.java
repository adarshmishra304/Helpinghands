
package com.example.helpinghands.activities;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import com.example.helpinghands.database.DatabaseHelper;
import java.util.Locale;

import com.example.helpinghands.R;
import com.google.android.material.button.MaterialButton;

public class AdminDashboardActivity extends Activity {

    private TextView tvAdminGreeting;
    private MaterialButton btnManageRequests;
    private TextView tvTotalPlatformDonations;
    private TextView tvTotalDonationCount;
    private DatabaseHelper databaseHelper;
    private MaterialButton btnViewDonations;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        databaseHelper = new DatabaseHelper(this);

        tvTotalPlatformDonations = findViewById(R.id.tvTotalPlatformDonations);
        tvTotalDonationCount = findViewById(R.id.tvTotalDonationCount);

        loadDonationStats();

        tvAdminGreeting = findViewById(R.id.tvAdminGreeting);
        btnManageRequests = findViewById(R.id.btnManageRequests);

        btnViewDonations = findViewById(R.id.btnViewDonations);

        btnViewDonations.setOnClickListener(v -> {

            Intent intent = new Intent(
                    AdminDashboardActivity.this,
                    AdminDonationsActivity.class
            );

            startActivity(intent);
        });

        tvAdminGreeting.setText("Welcome, Administrator");

        btnManageRequests.setOnClickListener(v -> {
            Intent intent = new Intent(
                    AdminDashboardActivity.this,
                    ManageRequestsActivity.class
            );
            startActivity(intent);
        });
    }
    private void loadDonationStats() {

        double total = databaseHelper.getTotalPlatformDonations();

        int count = databaseHelper.getTotalDonationCount();

        tvTotalPlatformDonations.setText(
                String.format(Locale.getDefault(),
                        "Total Donations: ₹%.2f", total)
        );

        tvTotalDonationCount.setText(
                "Number of Donations: " + count
        );
    }
    @Override
    protected void onResume() {
        super.onResume();

        if (databaseHelper != null && tvTotalPlatformDonations != null) {
            loadDonationStats();
        }
    }
}
