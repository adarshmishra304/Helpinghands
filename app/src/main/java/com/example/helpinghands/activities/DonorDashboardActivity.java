
package com.example.helpinghands.activities;

import android.app.Activity;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;

import com.example.helpinghands.database.DatabaseHelper;
import java.util.Locale;

import com.example.helpinghands.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.bottomnavigation.BottomNavigationView;


public class DonorDashboardActivity extends Activity {

    private int userId;
    private String userEmail;

    private TextView tvGreeting;
    private MaterialButton btnExploreRequests;

    private BottomNavigationView bottomNavigation;

    private TextView tvTotalDonated;
    private TextView tvDonationCount;
    private DatabaseHelper databaseHelper;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_donor_dashboard);

        bottomNavigation = findViewById(R.id.bottomNavigation);
        bottomNavigation.setSelectedItemId(R.id.nav_home);


        bottomNavigation.setOnItemSelectedListener(item -> {

            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                return true;

            } else if (itemId == R.id.nav_requests) {

                Intent intent = new Intent(
                        DonorDashboardActivity.this,
                        BrowseRequestsActivity.class
                );

                intent.putExtra("USER_ID", userId);
                startActivity(intent);

                return true;

            } else if (itemId == R.id.nav_history) {

                Intent intent = new Intent(
                        DonorDashboardActivity.this,
                        DonationHistoryActivity.class
                );

                intent.putExtra("USER_ID", userId);

                startActivity(intent);

                return true;
            } else if (itemId == R.id.nav_profile) {


                Intent profileIntent = new Intent(
                        DonorDashboardActivity.this,
                        ProfileActivity.class
                );

                profileIntent.putExtra("USER_ID", userId);
                startActivity(profileIntent);

                return true;
            }

            return false;
        });





        userId = getIntent().getIntExtra("USER_ID", -1);

        databaseHelper = new DatabaseHelper(this);

        tvTotalDonated = findViewById(R.id.tvTotalDonated);
        tvDonationCount = findViewById(R.id.tvDonationCount);

        loadDonationStats();

        userEmail = getIntent().getStringExtra("USER_EMAIL");

        tvGreeting = findViewById(R.id.tvGreeting);
        btnExploreRequests = findViewById(R.id.btnExploreRequests);

        tvGreeting.setText("Welcome, " +
                (userEmail != null ? userEmail : "Donor"));


        btnExploreRequests.setOnClickListener(v -> {

            Intent intent = new Intent(
                    DonorDashboardActivity.this,
                    BrowseRequestsActivity.class
            );

            intent.putExtra("USER_ID", userId);
            startActivity(intent);
        });

    }
    private void loadDonationStats() {

        double total = databaseHelper.getTotalDonated(userId);

        int count = databaseHelper.getDonationCount(userId);

        tvTotalDonated.setText(
                String.format(Locale.getDefault(),
                        "Total Donated: ₹%.2f", total)
        );

        tvDonationCount.setText(
                "Donations Made: " + count
        );
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (databaseHelper != null && tvTotalDonated != null) {
            loadDonationStats();
        }
    }
}
