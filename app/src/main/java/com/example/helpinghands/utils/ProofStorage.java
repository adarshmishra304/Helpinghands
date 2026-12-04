package com.example.helpinghands.utils;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.provider.OpenableColumns;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.UUID;

/**
 * Stores proof documents (images / PDFs) in the app's private storage
 * and opens them for viewing.
 *
 * Files are copied into the app because a content:// URI picked from the
 * gallery or file manager stops being readable once the picking screen closes.
 */
public final class ProofStorage {

    public static final long MAX_SIZE_BYTES = 10L * 1024 * 1024; // 10 MB

    public static final String[] ALLOWED_MIME_TYPES = {
            "image/jpeg", "image/png", "image/webp", "application/pdf"
    };

    private static final String PROOF_DIR = "proofs";

    private ProofStorage() {
    }

    public static boolean isAllowedMimeType(String mime) {
        if (mime == null) return false;
        for (String allowed : ALLOWED_MIME_TYPES) {
            if (allowed.equals(mime)) return true;
        }
        return false;
    }

    public static boolean isImage(String mime) {
        return mime != null && mime.startsWith("image/");
    }

    /** Display name of the picked file, e.g. "hospital_bill.pdf". */
    public static String getDisplayName(Context context, Uri uri) {
        try (Cursor cursor = context.getContentResolver().query(
                uri, new String[]{OpenableColumns.DISPLAY_NAME},
                null, null, null)) {
            if (cursor != null && cursor.moveToFirst() && !cursor.isNull(0)) {
                return cursor.getString(0);
            }
        }
        return "proof_document";
    }

    /** Size of the picked file in bytes, or -1 if unknown. */
    public static long getSize(Context context, Uri uri) {
        try (Cursor cursor = context.getContentResolver().query(
                uri, new String[]{OpenableColumns.SIZE},
                null, null, null)) {
            if (cursor != null && cursor.moveToFirst() && !cursor.isNull(0)) {
                return cursor.getLong(0);
            }
        }
        return -1;
    }

    /**
     * Copies the picked file into app storage.
     *
     * @return the absolute path of the saved copy
     */
    public static String saveProof(Context context, Uri uri, String mime)
            throws IOException {

        File dir = new File(context.getFilesDir(), PROOF_DIR);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IOException("Unable to create proof folder");
        }

        String extension = "application/pdf".equals(mime) ? ".pdf"
                : "image/png".equals(mime) ? ".png"
                : "image/webp".equals(mime) ? ".webp"
                : ".jpg";

        File target = new File(dir, UUID.randomUUID() + extension);

        try (InputStream in = context.getContentResolver().openInputStream(uri);
             OutputStream out = new FileOutputStream(target)) {

            if (in == null) {
                throw new IOException("Unable to read selected file");
            }

            byte[] buffer = new byte[8192];
            long total = 0;
            int read;

            while ((read = in.read(buffer)) != -1) {
                total += read;
                if (total > MAX_SIZE_BYTES) {
                    throw new IOException("File is larger than 10 MB");
                }
                out.write(buffer, 0, read);
            }
        } catch (IOException e) {
            //noinspection ResultOfMethodCallIgnored
            target.delete();
            throw e;
        }

        return target.getAbsolutePath();
    }

    public static void deleteProof(String path) {
        if (path != null) {
            //noinspection ResultOfMethodCallIgnored
            new File(path).delete();
        }
    }

    /** Small preview bitmap of an image proof, scaled down to save memory. */
    public static Bitmap loadThumbnail(String path, int targetWidthPx) {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(path, bounds);

        int sample = 1;
        while (bounds.outWidth / (sample * 2) >= targetWidthPx) {
            sample *= 2;
        }

        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = sample;
        return BitmapFactory.decodeFile(path, options);
    }

    /** Small preview bitmap of a picked (not yet saved) image, or null on failure. */
    public static Bitmap loadThumbnail(Context context, Uri uri, int targetWidthPx) {
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            try (InputStream in = context.getContentResolver().openInputStream(uri)) {
                BitmapFactory.decodeStream(in, null, bounds);
            }

            int sample = 1;
            while (bounds.outWidth / (sample * 2) >= targetWidthPx) {
                sample *= 2;
            }

            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = sample;
            try (InputStream in = context.getContentResolver().openInputStream(uri)) {
                return BitmapFactory.decodeStream(in, null, options);
            }
        } catch (IOException | SecurityException e) {
            return null;
        }
    }

    /** Opens the proof in an image viewer or PDF reader installed on the phone. */
    public static void openProof(Context context, String path, String mime) {
        File file = new File(path);

        if (!file.exists()) {
            Toast.makeText(context, "Proof file not found",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        Uri uri = FileProvider.getUriForFile(
                context,
                context.getPackageName() + ".fileprovider",
                file
        );

        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(uri, mime);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

        try {
            context.startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(context,
                    "No app found to open this file",
                    Toast.LENGTH_SHORT).show();
        }
    }
}
