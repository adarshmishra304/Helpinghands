
package com.example.helpinghands.activities;

import android.app.Activity;
import android.database.Cursor;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.helpinghands.R;
import com.example.helpinghands.database.DatabaseHelper;
import com.google.android.material.card.MaterialCardView;

import java.util.Locale;

public class AdminDonationsActivity extends Activity {

    private DatabaseHelper databaseHelper;
    private LinearLayout donationsContainer;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_donations);

        databaseHelper = new DatabaseHelper(this);

        donationsContainer = findViewById(R.id.donationsContainer);
        tvEmpty = findViewById(R.id.tvEmpty);

        loadDonations();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (donationsContainer != null && databaseHelper != null) {
            loadDonations();
        }
    }

    private void loadDonations() {

        donationsContainer.removeAllViews();

        Cursor cursor = databaseHelper.getAllDonations();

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

                String donor = cursor.getString(
                        cursor.getColumnIndexOrThrow("donor_name"));

                String request = cursor.getString(
                        cursor.getColumnIndexOrThrow("request_title"));

                double amount = cursor.getDouble(
                        cursor.getColumnIndexOrThrow("amount"));

                String date = cursor.getString(
                        cursor.getColumnIndexOrThrow("donation_date"));

                String status = cursor.getString(
                        cursor.getColumnIndexOrThrow("payment_status"));

                addDonationCard(
                        donor,
                        request,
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
            String donor,
            String request,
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

        addText(content, "Donor: " + donor,
                18, R.color.primary, true);

        addText(content, "Request: " + request,
                15, R.color.text_primary, false);

        addText(content,
                String.format(Locale.getDefault(),
                        "Amount: ₹%.2f", amount),
                17, R.color.primary, true);

        addText(content, "Date: " + date,
                14, R.color.text_secondary, false);

        addText(content, "Status: " + status,
                14, R.color.success, true);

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
