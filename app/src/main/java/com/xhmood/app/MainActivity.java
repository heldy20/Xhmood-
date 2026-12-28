package com.xhmood.app;

import android.app.Activity;
import android.os.Build;
import android.os.Bundle;
import android.graphics.Typeface;
import android.graphics.Color;
import android.content.Context;
import android.content.SharedPreferences;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class MainActivity extends Activity {
    private static final int BG = Color.rgb(9, 9, 15);
    private static final int PANEL = Color.rgb(23, 23, 35);
    private static final int TEXT = Color.rgb(241, 241, 248);
    private static final int MUTED = Color.rgb(160, 160, 180);
    private static final int ACCENT = Color.rgb(139, 92, 246);
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private TextView rootStatus;
    private EditText profileName;
    private EditText profileNotes;
    private SharedPreferences prefs;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        prefs = getSharedPreferences("profile_lab", Context.MODE_PRIVATE);
        buildUi();
    }

    private void buildUi() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(BG);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(20), dp(28), dp(20), dp(32));
        scroll.addView(page);

        TextView brand = text("XHMOOD", 30, TEXT, true);
        page.addView(brand);
        TextView subtitle = text("ROOT DEVICE TOOLKIT  •  v1.0.0", 12, MUTED, true);
        LinearLayout.LayoutParams subParams = params(-1, -2);
        subParams.topMargin = dp(4);
        page.addView(subtitle, subParams);

        page.addView(section("ROOT ACCESS"));
        LinearLayout rootCard = card(page);
        rootStatus = text("Status: belum diperiksa", 15, TEXT, true);
        rootCard.addView(rootStatus);
        Button check = button("PERIKSA AKSES ROOT");
        rootCard.addView(check, params(-1, dp(48)));
        check.setOnClickListener(v -> checkRoot());

        page.addView(section("INFORMASI PERANGKAT"));
        LinearLayout device = card(page);
        addInfo(device, "Model", Build.MANUFACTURER + " " + Build.MODEL);
        addInfo(device, "Brand", Build.BRAND);
        addInfo(device, "Android", Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")");
        addInfo(device, "Build fingerprint", Build.FINGERPRINT);

        page.addView(section("PROFILE LAB — LOKAL"));
        LinearLayout lab = card(page);
        TextView hint = text("Simpan catatan profil pengujian di dalam aplikasi. Data ini tidak mengubah properti sistem atau aplikasi lain.", 13, MUTED, false);
        lab.addView(hint);
        profileName = new EditText(this);
        profileName.setSingleLine(true);
        profileName.setTextColor(TEXT);
        profileName.setHintTextColor(MUTED);
        profileName.setHint("Nama profil pengujian");
        profileName.setText(prefs.getString("name", ""));
        lab.addView(profileName, params(-1, dp(52)));
        profileNotes = new EditText(this);
        profileNotes.setTextColor(TEXT);
        profileNotes.setHintTextColor(MUTED);
        profileNotes.setHint("Catatan / konfigurasi pengujian");
        profileNotes.setMinLines(3);
        profileNotes.setGravity(Gravity.TOP);
        profileNotes.setText(prefs.getString("notes", ""));
        lab.addView(profileNotes, params(-1, dp(112)));
        Button save = button("SIMPAN PROFIL LOKAL");
        lab.addView(save, params(-1, dp(48)));
        save.setOnClickListener(v -> {
            prefs.edit().putString("name", profileName.getText().toString().trim())
                    .putString("notes", profileNotes.getText().toString()).apply();
            save.setText("TERSIMPAN ✓");
        });

        page.addView(section("STATUS FITUR"));
        LinearLayout status = card(page);
        addInfo(status, "Root checker", "Read-only command check");
        addInfo(status, "System-wide spoofing", "Tidak diaktifkan");
        addInfo(status, "Profile Lab", "Penyimpanan lokal aplikasi");
        setContentView(scroll);
    }

    private void checkRoot() {
        rootStatus.setText("Status: memeriksa…");
        worker.execute(() -> {
            String result = "Tidak terdeteksi / akses ditolak";
            try {
                Process process = new ProcessBuilder("su", "-c", "id").redirectErrorStream(true).start();
                boolean finished = process.waitFor(10, TimeUnit.SECONDS);
                if (!finished) {
                    process.destroyForcibly();
                    result = "Pemeriksaan root melewati batas waktu";
                } else {
                    StringBuilder output = new StringBuilder();
                    try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                        String line;
                        while ((line = reader.readLine()) != null && output.length() < 2048) output.append(line);
                    }
                    int code = process.exitValue();
                    if (code == 0 && output.toString().contains("uid=0")) result = "Akses root tersedia (uid=0)";
                    else if (code == 0) result = "Perintah su merespons, tetapi uid=0 tidak terkonfirmasi";
                }
            } catch (Exception ignored) {
                result = "su tidak tersedia atau permintaan ditolak";
            }
            final String message = result;
            runOnUiThread(() -> rootStatus.setText("Status: " + message));
        });
    }

    private void addInfo(LinearLayout parent, String label, String value) {
        TextView row = text(label + "\n" + value, 13, TEXT, false);
        row.setPadding(0, dp(8), 0, dp(8));
        parent.addView(row);
    }

    private TextView section(String title) {
        TextView view = text(title, 12, ACCENT, true);
        LinearLayout.LayoutParams p = params(-1, -2);
        p.topMargin = dp(24); p.bottomMargin = dp(10);
        view.setLetterSpacing(0.08f);
        view.setLayoutParams(p);
        return view;
    }

    private LinearLayout card(LinearLayout parent) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(16), dp(16), dp(16), dp(16));
        box.setBackgroundColor(PANEL);
        LinearLayout.LayoutParams p = params(-1, -2);
        parent.addView(box, p);
        return box;
    }

    private Button button(String label) {
        Button b = new Button(this);
        b.setText(label); b.setTextColor(Color.WHITE); b.setTextSize(12);
        b.setAllCaps(false); b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(ACCENT));
        return b;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView v = new TextView(this);
        v.setText(value); v.setTextSize(size); v.setTextColor(color);
        if (bold) v.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return v;
    }

    private LinearLayout.LayoutParams params(int width, int height) {
        return new LinearLayout.LayoutParams(width, height);
    }
    private int dp(int value) { return (int)(value * getResources().getDisplayMetrics().density + 0.5f); }

    @Override protected void onDestroy() {
        worker.shutdownNow();
        super.onDestroy();
    }
}
