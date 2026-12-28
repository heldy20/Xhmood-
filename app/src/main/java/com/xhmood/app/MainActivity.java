package com.xhmood.app;

import android.app.Activity;
import android.os.Build;
import android.os.Bundle;
import android.graphics.Typeface;
import android.graphics.Color;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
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
    private static final String[][] CATALOG = {
        {"Xiaomi 14", "Xiaomi flagship series"},
        {"Xiaomi 13", "Xiaomi flagship series"},
        {"Xiaomi 13T", "Xiaomi T series"},
        {"Xiaomi 12", "Xiaomi flagship series"},
        {"Redmi Note 13 Pro", "Redmi Note series"},
        {"Redmi Note 12", "Redmi Note series"},
        {"POCO F6", "POCO F series"},
        {"POCO X6 Pro", "POCO X series"},
        {"Redmi 13C", "Redmi number series"},
        {"Xiaomi 11T", "Xiaomi T series"}
    };

    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private ProfileDb database;
    private LinearLayout profileList;
    private TextView countLabel;
    private TextView rootStatus;
    private TextView moduleStatus;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        database = new ProfileDb(this);
        buildUi();
        refreshProfiles();
        checkModuleFiles();
    }

    private void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(22), dp(16), dp(18));
        root.setBackgroundColor(BG);

        root.addView(text("XHMOOD", 28, TEXT, true));
        TextView subtitle = text("ROOT DEVICE TOOLKIT  •  v1.3.0", 11, MUTED, true);
        LinearLayout.LayoutParams sub = params(-1, -2);
        sub.topMargin = dp(3);
        root.addView(subtitle, sub);

        TextView hint = text("3-PANEL WORKSPACE  •  Geser ke samping pada layar kecil", 10, MUTED, false);
        LinearLayout.LayoutParams hp = params(-1, -2);
        hp.topMargin = dp(12);
        hp.bottomMargin = dp(10);
        root.addView(hint, hp);

        android.widget.HorizontalScrollView horizontal = new android.widget.HorizontalScrollView(this);
        horizontal.setFillViewport(false);
        horizontal.setHorizontalScrollBarEnabled(true);
        LinearLayout panels = new LinearLayout(this);
        panels.setOrientation(LinearLayout.HORIZONTAL);
        horizontal.addView(panels, new android.widget.HorizontalScrollView.LayoutParams(-2, -1));

        // LEFT PANEL: runtime and overview
        LinearLayout left = panel(panels, "01  •  RUNTIME & OVERVIEW");
        countLabel = text("0 profil tersimpan", 22, TEXT, true);
        left.addView(countLabel);
        left.addView(text("Penyimpanan lokal • SQLite", 11, MUTED, false));
        left.addView(section("DEVICE RUNTIME"));
        addInfo(left, "Model aktual", Build.MANUFACTURER + " " + Build.MODEL);
        addInfo(left, "Brand", Build.BRAND);
        addInfo(left, "Android", Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")");
        rootStatus = text("Root: belum diperiksa", 13, TEXT, true);
        LinearLayout.LayoutParams rs = params(-1, -2);
        rs.topMargin = dp(10);
        left.addView(rootStatus, rs);
        Button rootButton = button("PERIKSA AKSES ROOT");
        LinearLayout.LayoutParams rb = params(-1, dp(44));
        rb.topMargin = dp(8);
        left.addView(rootButton, rb);
        rootButton.setOnClickListener(v -> checkRoot());
        left.addView(section("LSPOSED RUNTIME"));
        moduleStatus = text("Memeriksa file modul…", 13, TEXT, true);
        left.addView(moduleStatus);
        left.addView(text("Status diagnostik modul. Aktivasi dan scope dikelola manual melalui LSPosed.", 11, MUTED, false));
        left.addView(section("APP INFO"));
        addInfo(left, "Package", getPackageName());
        addInfo(left, "Minimum Android", "API 31");

        // CENTER PANEL: random profile generation
        LinearLayout center = panel(panels, "02  •  RANDOM GENERATOR");
        center.addView(text("GENERATE RANDOM", 19, TEXT, true));
        TextView generatorDescription = text("Pilih satu perangkat secara acak dari katalog Xiaomi / Redmi / POCO, lalu simpan sebagai profil lokal.", 12, MUTED, false);
        LinearLayout.LayoutParams gd = params(-1, -2);
        gd.topMargin = dp(8);
        center.addView(generatorDescription, gd);
        Button randomButton = button("GENERATE 1 PROFIL ACAK");
        LinearLayout.LayoutParams randomParams = params(-1, dp(50));
        randomParams.topMargin = dp(18);
        center.addView(randomButton, randomParams);
        randomButton.setOnClickListener(v -> generateRandomProfile());
        Button batchButton = button("GENERATE SEMUA KATALOG");
        LinearLayout.LayoutParams batchParams = params(-1, dp(46));
        batchParams.topMargin = dp(9);
        center.addView(batchButton, batchParams);
        batchButton.setOnClickListener(v -> generateProfiles());
        center.addView(section("CATALOG SOURCE"));
        center.addView(text("10 entri perangkat tersimpan sebagai data katalog lokal. Generator tidak mengubah properti Android dan tidak memengaruhi aplikasi lain.", 12, MUTED, false));

        // RIGHT PANEL: saved profiles
        LinearLayout right = panel(panels, "03  •  PROFILES");
        right.addView(text("SAVED PROFILES", 19, TEXT, true));
        right.addView(text("Daftar profil lokal yang tersimpan di perangkat.", 11, MUTED, false));
        Button clear = button("HAPUS SEMUA PROFIL");
        LinearLayout.LayoutParams cp = params(-1, dp(42));
        cp.topMargin = dp(12);
        right.addView(clear, cp);
        clear.setOnClickListener(v -> {
            database.clear();
            refreshProfiles();
            Toast.makeText(this, "Semua profil dihapus", Toast.LENGTH_SHORT).show();
        });
        profileList = new LinearLayout(this);
        profileList.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams listParams = params(-1, -2);
        listParams.topMargin = dp(12);
        right.addView(profileList, listParams);

        root.addView(horizontal, new LinearLayout.LayoutParams(-1, 0, 1f));
        setContentView(root);
    }

    private LinearLayout panel(LinearLayout parent, String heading) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(15), dp(16), dp(15), dp(16));
        box.setBackgroundColor(PANEL);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(dp(300), -1);
        p.rightMargin = dp(12);
        parent.addView(box, p);
        TextView title = text(heading, 12, ACCENT, true);
        title.setLetterSpacing(0.04f);
        box.addView(title);
        View divider = new View(this);
        divider.setBackgroundColor(Color.rgb(55, 48, 75));
        LinearLayout.LayoutParams line = params(-1, dp(1));
        line.topMargin = dp(12);
        line.bottomMargin = dp(12);
        box.addView(divider, line);
        return box;
    }

    private void generateRandomProfile() {
        int index = new java.security.SecureRandom().nextInt(CATALOG.length);
        String[] item = CATALOG[index];
        boolean existed = database.exists(item[0]);
        if (!existed) database.insert(item[0], item[1]);
        refreshProfiles();
        Toast.makeText(this, existed ? item[0] + " sudah ada di profil" : "Profil acak disimpan: " + item[0], Toast.LENGTH_LONG).show();
    }

    private void generateProfiles() {
        int inserted = 0;
        for (String[] item : CATALOG) {
            if (!database.exists(item[0])) {
                database.insert(item[0], item[1]);
                inserted++;
            }
        }
        refreshProfiles();
        Toast.makeText(this, inserted + " profil baru disimpan", Toast.LENGTH_LONG).show();
    }

    private void refreshProfiles() {
        if (profileList == null) return;
        profileList.removeAllViews();
        Cursor cursor = database.all();
        int count = cursor.getCount();
        countLabel.setText(count + (count == 1 ? " profil tersimpan" : " profil tersimpan"));
        if (count == 0) {
            profileList.addView(text("Belum ada profil. Tekan tombol buat profil Xiaomi.", 13, MUTED, false));
        }
        while (cursor.moveToNext()) {
            final long id = cursor.getLong(0);
            String name = cursor.getString(1);
            String family = cursor.getString(2);
            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setPadding(dp(15), dp(13), dp(15), dp(13));
            item.setBackgroundColor(PANEL);
            LinearLayout.LayoutParams ip = params(-1, -2);
            ip.bottomMargin = dp(8);
            profileList.addView(item, ip);
            item.addView(text(name, 16, TEXT, true));
            item.addView(text(family + " • Entri katalog lokal", 12, MUTED, false));
            Button remove = button("HAPUS PROFIL");
            LinearLayout.LayoutParams rp = params(-1, dp(40));
            rp.topMargin = dp(8);
            item.addView(remove, rp);
            remove.setOnClickListener(v -> {
                database.delete(id);
                refreshProfiles();
            });
        }
        cursor.close();
    }

    private void checkModuleFiles() {
        boolean entry = false;
        try {
            String[] files = getAssets().list("");
            if (files != null) for (String f : files) if ("xposed_init".equals(f)) entry = true;
        } catch (Exception ignored) { }
        boolean manager = isPackageInstalled("org.lsposed.manager");
        String status;
        if (!entry) status = "Entry point xposed_init tidak ditemukan";
        else if (manager) status = "Manager LSPosed terdeteksi; aktifkan modul dan scope secara manual";
        else status = "Entry point tersedia; aplikasi Manager LSPosed tidak terdeteksi";
        moduleStatus.setText(status);
    }

    private boolean isPackageInstalled(String packageName) {
        try {
            getPackageManager().getPackageInfo(packageName, 0);
            return true;
        } catch (Exception ignored) {
            return false;
        }
    }

    private void checkRoot() {
        rootStatus.setText("Root: memeriksa…");
        worker.execute(() -> {
            String result = "Tidak terdeteksi / akses ditolak";
            try {
                Process process = new ProcessBuilder("su", "-c", "id").redirectErrorStream(true).start();
                boolean finished = process.waitFor(10, TimeUnit.SECONDS);
                if (!finished) {
                    process.destroyForcibly();
                    result = "Pemeriksaan melewati batas waktu";
                } else {
                    StringBuilder output = new StringBuilder();
                    try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                        String line;
                        while ((line = reader.readLine()) != null && output.length() < 2048) output.append(line);
                    }
                    if (process.exitValue() == 0 && output.toString().contains("uid=0")) result = "Akses root tersedia (uid=0)";
                }
            } catch (Exception ignored) { result = "su tidak tersedia atau permintaan ditolak"; }
            final String message = result;
            runOnUiThread(() -> rootStatus.setText("Root: " + message));
        });
    }

    private void addInfo(LinearLayout parent, String label, String value) {
        TextView row = text(label + "\n" + value, 13, TEXT, false);
        row.setPadding(0, dp(7), 0, dp(7));
        parent.addView(row);
    }

    private TextView section(String title) {
        TextView view = text(title, 12, ACCENT, true);
        LinearLayout.LayoutParams p = params(-1, -2);
        p.topMargin = dp(22); p.bottomMargin = dp(10);
        view.setLetterSpacing(0.08f);
        view.setLayoutParams(p);
        return view;
    }

    private LinearLayout card(LinearLayout parent) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(16), dp(16), dp(16), dp(16));
        box.setBackgroundColor(PANEL);
        parent.addView(box, params(-1, -2));
        return box;
    }

    private Button button(String label) {
        Button b = new Button(this);
        b.setText(label); b.setTextColor(Color.WHITE); b.setTextSize(12);
        b.setAllCaps(false);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(ACCENT));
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
    private int dp(int value) {
        return (int)(value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override protected void onDestroy() {
        worker.shutdownNow();
        if (database != null) database.close();
        super.onDestroy();
    }

    private static class ProfileDb extends SQLiteOpenHelper {
        ProfileDb(Context context) { super(context, "xh_mood_profiles.db", null, 1); }
        @Override public void onCreate(SQLiteDatabase db) {
            db.execSQL("CREATE TABLE profiles (_id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL UNIQUE, family TEXT NOT NULL, created_at INTEGER NOT NULL)");
        }
        @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) { }
        void insert(String name, String family) {
            ContentValues values = new ContentValues();
            values.put("name", name); values.put("family", family); values.put("created_at", System.currentTimeMillis());
            getWritableDatabase().insertWithOnConflict("profiles", null, values, SQLiteDatabase.CONFLICT_IGNORE);
        }
        boolean exists(String name) {
            try (Cursor c = getReadableDatabase().rawQuery("SELECT _id FROM profiles WHERE name=?", new String[]{name})) {
                return c.moveToFirst();
            }
        }
        Cursor all() {
            return getReadableDatabase().rawQuery("SELECT _id,name,family FROM profiles ORDER BY name COLLATE NOCASE", null);
        }
        void delete(long id) { getWritableDatabase().delete("profiles", "_id=?", new String[]{String.valueOf(id)}); }
        void clear() { getWritableDatabase().delete("profiles", null, null); }
    }
}
