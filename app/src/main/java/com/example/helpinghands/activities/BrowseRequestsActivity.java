
package com.example.helpinghands.activities;

import android.app.Activity;
import android.database.Cursor;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import android.content.Intent;
import android.widget.Button;

import com.example.helpinghands.R;
import com.example.helpinghands.database.DatabaseHelper;
import com.google.android.material.card.MaterialCardView;



import java.util.Locale;

public class BrowseRequestsActivity extends Activity {

    private DatabaseHelper databaseHelper;
    private LinearLayout requestsContainer;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_browse_requests);

        requestsContainer = findViewById(R.id.requestsContainer);
        tvEmpty = findViewById(R.id.tvEmpty);

        databaseHelper = new DatabaseHelper(this);

        loadRequests();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (requestsContainer != null && databaseHelper != null) {
            loadRequests();
        }
    }

    private void loadRequests() {

        requestsContainer.removeAllViews();

        Cursor cursor = databaseHelper.getApprovedRequests();

        if (cursor == null || cursor.getCount() == 0) {
            tvEmpty.setVisibility(TextView.VISIBLE);
            tvEmpty.setText("No approved requests available.");
            if (cursor != null) {
                cursor.close();
            }
            return;
        }

        tvEmpty.setVisibility(TextView.GONE);

        try {
            while (cursor.moveToNext()) {

                String title = cursor.getString(
                        cursor.getColumnIndexOrThrow("title"));

                int requestId = cursor.getInt(
                        cursor.getColumnIndexOrThrow("request_id"));

                String description = cursor.getString(
                        cursor.getColumnIndexOrThrow("description"));

                double amount = cursor.getDouble(
                        cursor.getColumnIndexOrThrow("amount_needed"));

                String beneficiary = cursor.getString(
                        cursor.getColumnIndexOrThrow("name"));

                addRequestCard(requestId, title, description, amount, beneficiary);
            }
        } finally {
            cursor.close();
        }
    }


    private void addRequestCard(
            int requestId,
            String title,
            String description,
            double amount,
            String beneficiary) {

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
                14, R.color.text_secondary, true);

        addText(content,
                description,
                14, R.color.text_primary, false);

        addText(content,
                String.format(Locale.getDefault(),
                        "Amount needed: ₹%.2f", amount),
                16, R.color.primary, true);

        TextView status = new TextView(this);
        status.setText("VERIFIED REQUEST");
        status.setTextSize(12);
        status.setTextColor(getColor(R.color.success));
        status.setTypeface(null, android.graphics.Typeface.BOLD);

        content.addView(status);

        Button btnDonate = new Button(this);
        btnDonate.setText("Donate");

        btnDonate.setOnClickListener(v -> {
            Intent intent = new Intent(
                    BrowseRequestsActivity.this,
                    DonationActivity.class
            );

            int donorId = getIntent().getIntExtra("USER_ID", -1);

            intent.putExtra("USER_ID", donorId);
            intent.putExtra("REQUEST_ID", requestId);

            startActivity(intent);
        });

        content.addView(btnDonate);

        card.addView(content);
        requestsContainer.addView(card);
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
            textView.setTypeface(null,
                    android.graphics.Typeface.BOLD);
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
