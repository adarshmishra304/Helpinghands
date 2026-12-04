package com.example.helpinghands.activities;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.helpinghands.R;
import com.example.helpinghands.database.DatabaseHelper;
import com.example.helpinghands.utils.ProofStorage;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.io.IOException;

public class CreateRequestActivity extends Activity {

    private static final int REQUEST_PICK_PROOF = 1001;

    private TextInputEditText etRequestTitle;
    private TextInputEditText etRequestDescription;
    private TextInputEditText etAmountNeeded;

    private MaterialButton btnSubmitRequest;
    private MaterialButton btnAttachProof;
    private TextView tvProofName;
    private ImageView ivProofPreview;

    private DatabaseHelper databaseHelper;

    private int beneficiaryId;

    // The proof the user picked (copied into app storage on submit)
    private Uri proofUri;
    private String proofName;
    private String proofMime;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_request);

        etRequestTitle = findViewById(R.id.etRequestTitle);
        etRequestDescription = findViewById(R.id.etRequestDescription);
        etAmountNeeded = findViewById(R.id.etAmountNeeded);
        btnSubmitRequest = findViewById(R.id.btnSubmitRequest);
        btnAttachProof = findViewById(R.id.btnAttachProof);
        tvProofName = findViewById(R.id.tvProofName);
        ivProofPreview = findViewById(R.id.ivProofPreview);

        databaseHelper = new DatabaseHelper(this);

        beneficiaryId = getIntent().getIntExtra("USER_ID", -1);

        if (beneficiaryId == -1) {
            Toast.makeText(this,
                    "Unable to identify beneficiary account",
                    Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        btnAttachProof.setOnClickListener(v -> pickProof());
        btnSubmitRequest.setOnClickListener(v -> submitRequest());
    }

    private void pickProof() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        intent.putExtra(Intent.EXTRA_MIME_TYPES, ProofStorage.ALLOWED_MIME_TYPES);

        try {
            startActivityForResult(intent, REQUEST_PICK_PROOF);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this,
                    "No file picker available on this device",
                    Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode != REQUEST_PICK_PROOF
                || resultCode != RESULT_OK
                || data == null
                || data.getData() == null) {
            return;
        }

        Uri uri = data.getData();
        String mime = getContentResolver().getType(uri);

        if (!ProofStorage.isAllowedMimeType(mime)) {
            Toast.makeText(this,
                    "Please choose a JPG, PNG, WEBP or PDF file",
                    Toast.LENGTH_LONG).show();
            return;
        }

        long size = ProofStorage.getSize(this, uri);

        if (size > ProofStorage.MAX_SIZE_BYTES) {
            Toast.makeText(this,
                    "File is too large. Maximum size is 10 MB",
                    Toast.LENGTH_LONG).show();
            return;
        }

        proofUri = uri;
        proofMime = mime;
        proofName = ProofStorage.getDisplayName(this, uri);

        tvProofName.setText("Selected: " + proofName);
        tvProofName.setTextColor(getColor(R.color.success));
        tvProofName.setError(null);
        btnAttachProof.setText("CHANGE PROOF");

        Bitmap preview = ProofStorage.isImage(mime)
                ? ProofStorage.loadThumbnail(this, uri,
                getResources().getDisplayMetrics().widthPixels)
                : null;

        if (preview != null) {
            ivProofPreview.setImageBitmap(preview);
            ivProofPreview.setVisibility(View.VISIBLE);
        } else {
            ivProofPreview.setImageDrawable(null);
            ivProofPreview.setVisibility(View.GONE);
        }
    }

    private void submitRequest() {

        String title = etRequestTitle.getText().toString().trim();
        String description =
                etRequestDescription.getText().toString().trim();
        String amountText =
                etAmountNeeded.getText().toString().trim();

        if (title.isEmpty()) {
            etRequestTitle.setError("Enter request title");
            return;
        }

        if (description.isEmpty()) {
            etRequestDescription.setError("Enter request description");
            return;
        }

        if (amountText.isEmpty()) {
            etAmountNeeded.setError("Enter required amount");
            return;
        }

        double amount;

        try {
            amount = Double.parseDouble(amountText);
        } catch (NumberFormatException e) {
            etAmountNeeded.setError("Enter a valid amount");
            return;
        }

        if (!Double.isFinite(amount) || amount <= 0) {
            etAmountNeeded.setError("Amount must be greater than zero");
            return;
        }

        if (proofUri == null) {
            tvProofName.setError("Proof document is required");
            Toast.makeText(this,
                    "Please attach a proof document",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String proofPath;

        try {
            proofPath = ProofStorage.saveProof(this, proofUri, proofMime);
        } catch (IOException | SecurityException e) {
            Toast.makeText(this,
                    "Unable to save proof: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
            return;
        }

        boolean inserted = databaseHelper.submitAssistanceRequest(
                beneficiaryId,
                title,
                description,
                amount,
                proofPath,
                proofName,
                proofMime
        );

        if (inserted) {
            Toast.makeText(this,
                    "Assistance request submitted successfully!",
                    Toast.LENGTH_LONG).show();

            finish();

        } else {
            // Don't leave an orphan file behind if the insert failed
            ProofStorage.deleteProof(proofPath);

            Toast.makeText(this,
                    "Unable to submit request",
                    Toast.LENGTH_SHORT).show();
        }
    }
}
