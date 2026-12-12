package com.bodriodroid.vgmdroid;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public final class MainActivity extends Activity {
    private static final int REQUEST_OPEN_FILE = 41;
    private TextView status;
    private TextView output;

    static {
        System.loadLibrary("vgmtrans_android");
    }

    private native String nativeScan(String absolutePath);

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(20, 28, 20, 20);
        root.setBackgroundColor(0xFF111318);

        TextView heading = new TextView(this);
        heading.setText("VGMTrans for Android");
        heading.setTextSize(24);
        heading.setTextColor(0xFFFFFFFF);
        root.addView(heading);

        TextView subtitle = new TextView(this);
        subtitle.setText("Select a game-audio file to scan with the VGMTrans core.");
        subtitle.setTextSize(14);
        subtitle.setTextColor(0xFFB8C0CC);
        root.addView(subtitle);

        Button choose = new Button(this);
        choose.setText("Choose file");
        choose.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("*/*");
            startActivityForResult(intent, REQUEST_OPEN_FILE);
        });
        root.addView(choose);

        status = new TextView(this);
        status.setText("Ready");
        status.setTextColor(0xFF8BD5CA);
        status.setPadding(0, 18, 0, 8);
        root.addView(status);

        ScrollView scroll = new ScrollView(this);
        output = new TextView(this);
        output.setTextColor(0xFFE6EAF0);
        output.setTextSize(13);
        output.setText("VGMTrans engine status will appear here.");
        scroll.addView(output);
        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        setContentView(root);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQUEST_OPEN_FILE || resultCode != RESULT_OK || data == null) return;

        Uri uri = data.getData();
        if (uri == null) return;

        status.setText("Copying selected file…");
        new Thread(() -> {
            try {
                File input = copyToCache(uri);
                String result = nativeScan(input.getAbsolutePath());
                runOnUiThread(() -> {
                    status.setText("Scan finished");
                    output.setText(result);
                });
            } catch (Exception error) {
                runOnUiThread(() -> {
                    status.setText("Could not scan file");
                    output.setText(error.toString());
                });
            }
        }).start();
    }

    private File copyToCache(Uri uri) throws Exception {
        String displayName = "selected-file.bin";
        try (Cursor cursor = getContentResolver().query(
                uri, new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int nameColumn = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (nameColumn >= 0) {
                    String candidate = cursor.getString(nameColumn);
                    if (candidate != null && !candidate.trim().isEmpty()) {
                        displayName = candidate.replace('/', '_').replace('\\\\', '_');
                    }
                }
            }
        }

        File destination = new File(getCacheDir(), displayName);
        try (InputStream in = getContentResolver().openInputStream(uri);
             FileOutputStream out = new FileOutputStream(destination)) {
            if (in == null) throw new IllegalStateException("Unable to open selected document");
            byte[] buffer = new byte[64 * 1024];
            int count;
            while ((count = in.read(buffer)) != -1) out.write(buffer, 0, count);
        }
        return destination;
    }
}
