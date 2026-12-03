
package com.example.helpinghands.activities;

import android.app.Activity;
import android.database.Cursor;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import android.content.Intent;
import android.app.AlertDialog;
import android.widget.Button;


import com.example.helpinghands.R;
import com.example.helpinghands.database.DatabaseHelper;
import com.google.android.material.card.MaterialCardView;

import java.util.Locale;

public class DonationHistoryActivity extends Activity {

    private DatabaseHelper databaseHelper;
    private LinearLayout donationsContainer;
    private TextView tvEmpty;
    private int donorId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_donation_history);

        databaseHelper = new DatabaseHelper(this);

        donationsContainer = findViewById(R.id.donationsContainer);
        tvEmpty = findViewById(R.id.tvEmpty);

        donorId = getIntent().getIntExtra("USER_ID", -1);

        if (donorId == -1) {
            finish();
            return;
        }

        loadDonationHistory();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (donationsContainer != null && donorId != -1) {
            loadDonationHistory();
        }
    }

    private void loadDonationHistory() {

        donationsContainer.removeAllViews();

        Cursor cursor = databaseHelper.getDonorDonationHistory(donorId);

        if (cursor == null || cursor.getCount() == 0) {
            tvEmpty.setVisibility(TextView.VISIBLE);
            tvEmpty.setText("No donations recorded yet.");

            if (cursor != null) {
                cursor.close();
            }
            return;
        }

        tvEmpty.setVisibility(TextView.GONE);

        try {
            while (cursor.moveToNext()) {

                int donationId = cursor.getInt(
                        cursor.getColumnIndexOrThrow("donation_id"));

                String title = cursor.getString(
                        cursor.getColumnIndexOrThrow("title"));

                String beneficiary = cursor.getString(
                        cursor.getColumnIndexOrThrow("name"));

                double amount = cursor.getDouble(
                        cursor.getColumnIndexOrThrow("amount"));

                String date = cursor.getString(
                        cursor.getColumnIndexOrThrow("donation_date"));

                String status = cursor.getString(
                        cursor.getColumnIndexOrThrow("payment_status"));

                addDonationCard(
                        donationId,
                        title,
                        beneficiary,
                        amount,
                        date,
                        status
                );
            }
        } finally {
            cursor.close();
        }
    }

    private void addDonationCard(
            int donationId,
            String title,
            String beneficiary,
            double amount,
            String date,
            String status) {

        MaterialCardView card = new MaterialCardView(this);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(0, 0, 0, dp(16));

        card.setLayoutParams(cardParams);
        card.setRadius(dp(14));
        card.setCardElevation(dp(3));
        card.setCardBackgroundColor(getColor(R.color.white));

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(18), dp(18), dp(18), dp(18));

        addText(content, title, 20, R.color.primary, true);

        addText(content,
                "Beneficiary: " + beneficiary,
                14, R.color.text_secondary, false);

        addText(content,
                String.format(Locale.getDefault(),
                        "Donated: ₹%.2f", amount),
                17, R.color.primary, true);

        addText(content,
                "Date: " + date,
                14, R.color.text_primary, false);

        addText(content,
                "Status: " + status,
                14, R.color.success, true);

        addText(
                content,
                "Receipt No: HH-" + donationId,
                14,
                R.color.primary,
                true
        );

        Button btnViewReceipt = new Button(this);
        btnViewReceipt.setText("View Receipt");

        btnViewReceipt.setOnClickListener(v -> {
            String receipt =
                    "Helping Hands - Donation Receipt\n\n" +
                            "Receipt No: HH-" + donationId + "\n" +
                            "Beneficiary: " + beneficiary + "\n" +
                            "Request: " + title + "\n" +
                            String.format(Locale.getDefault(),
                                    "Amount: ₹%.2f\n", amount) +
                            "Date: " + date + "\n" +
                            "Status: " + status;

            new AlertDialog.Builder(this)
                    .setTitle("Donation Receipt")
                    .setMessage(receipt)
                    .setPositiveButton("Close", null)
                    .show();
        });

        content.addView(btnViewReceipt);

        Button btnShareReceipt = new Button(this);
        btnShareReceipt.setText("Share Receipt");

        btnShareReceipt.setOnClickListener(v -> {
            String receipt =
                    "HELPING HANDS - DONATION RECEIPT\n\n" +
                            "Receipt No: HH-" + donationId + "\n" +
                            "Beneficiary: " + beneficiary + "\n" +
                            "Request: " + title + "\n" +
                            String.format(Locale.getDefault(),
                                    "Amount: ₹%.2f\n", amount) +
                            "Date: " + date + "\n" +
                            "Status: " + status + "\n\n" +
                            "Thank you for supporting Helping Hands.";

            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_SUBJECT,
                    "Helping Hands Donation Receipt");
            shareIntent.putExtra(Intent.EXTRA_TEXT, receipt);

            startActivity(Intent.createChooser(
                    shareIntent, "Share Donation Receipt"));
        });

        content.addView(btnShareReceipt);

        card.addView(content);
        donationsContainer.addView(card);
    }

    private void addText(
            LinearLayout parent,
            String value,
            int size,
            int color,
            boolean bold) {

        TextView textView = new TextView(this);
        textView.setText(value);
        textView.setTextSize(size);
        textView.setTextColor(getColor(color));

        if (bold) {
            textView.setTypeface(
                    null,
                    android.graphics.Typeface.BOLD
            );
        }

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        params.bottomMargin = dp(10);

        textView.setLayoutParams(params);
        parent.addView(textView);
    }

    private int dp(int value) {
        return (int) (value *
                getResources().getDisplayMetrics().density);
    }
}
