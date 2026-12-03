package com.example.helpinghands.activities;

import android.app.Activity;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Button;
import android.widget.Toast;
import android.content.Intent;

import com.example.helpinghands.R;
import com.example.helpinghands.database.DatabaseHelper;

public class ProfileActivity extends Activity {

    private DatabaseHelper databaseHelper;
    private int userId;

    private TextView tvName;
    private TextView tvEmail;
    private TextView tvPhone;
    private TextView tvRole;

    private Button btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        databaseHelper = new DatabaseHelper(this);

        userId = getIntent().getIntExtra("USER_ID", -1);

        tvName = findViewById(R.id.tvProfileName);
        tvEmail = findViewById(R.id.tvProfileEmail);
        tvPhone = findViewById(R.id.tvProfilePhone);
        tvRole = findViewById(R.id.tvProfileRole);
        btnLogout = findViewById(R.id.btnLogout);

        if (userId == -1) {
            finish();
            return;
        }

        loadProfile();

        btnLogout.setOnClickListener(v -> {
            Intent intent = new Intent(
                    ProfileActivity.this,
                    LoginActivity.class
            );

            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);
            finish();
        });
    }

    private void loadProfile() {
        Cursor cursor = databaseHelper.getUserDetails(userId);

        if (cursor != null) {
            try {
                if (cursor.moveToFirst()) {
                    tvName.setText(cursor.getString(0));
                    tvEmail.setText(cursor.getString(1));
                    tvPhone.setText(cursor.getString(2));
                    tvRole.setText(cursor.getString(3));
                } else {
                    Toast.makeText(this,
                            "Profile not found",
                            Toast.LENGTH_SHORT).show();
                }
            } finally {
                cursor.close();
            }
        }
    }
}