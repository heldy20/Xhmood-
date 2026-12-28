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
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(BG);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(20), dp(28), dp(20), dp(32));
        scroll.addView(page);

        page.addView(text("XHMOOD", 30, TEXT, true));
        TextView subtitle = text("ROOT DEVICE TOOLKIT  •  v1.2.0", 12, MUTED, true);
        LinearLayout.LayoutParams sub = params(-1, -2);
        sub.topMargin = dp(4);
        page.addView(subtitle, sub);

        page.addView(section("OVERVIEW"));
        LinearLayout overview = card(page);
        countLabel = text("0 profil tersimpan", 23, TEXT, true);
        overview.addView(countLabel);
        overview.addView(text("Penyimpanan lokal • SQLite", 12, MUTED, false));

        page.addView(section("DEVICE STATUS"));
        LinearLayout device = card(page);
        addInfo(device, "Model aktual", Build.MANUFACTURER + " " + Build.MODEL);
        addInfo(device, "Brand", Build.BRAND);
        addInfo(device, "Android", Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")");
        rootStatus = text("Root: belum diperiksa", 14, TEXT, true);
        device.addView(rootStatus);
        Button rootButton = button("PERIKSA AKSES ROOT");
        device.addView(rootButton, params(-1, dp(46)));
        rootButton.setOnClickListener(v -> checkRoot());

        page.addView(section("XIAOMI PROFILE MANAGER"));
        LinearLayout manager = card(page);
        manager.addView(text("Buat 10 entri katalog perangkat untuk pengelolaan dan dokumentasi lokal. Data profil hanya disimpan di XHMOOD; tidak diterapkan ke sistem atau aplikasi lain.", 13, MUTED, false));
        Button generate = button("BUAT 10 PROFIL XIAOMI");
        LinearLayout.LayoutParams gp = params(-1, dp(48));
        gp.topMargin = dp(12);
        manager.addView(generate, gp);
        generate.setOnClickListener(v -> generateProfiles());

        Button clear = button("HAPUS SEMUA PROFIL");
        LinearLayout.LayoutParams cp = params(-1, dp(44));
        cp.topMargin = dp(8);
        manager.addView(clear, cp);
        clear.setOnClickListener(v -> {
            database.clear();
            refreshProfiles();
            Toast.makeText(this, "Semua profil dihapus", Toast.LENGTH_SHORT).show();
        });

        page.addView(section("SAVED PROFILES"));
        profileList = new LinearLayout(this);
        profileList.setOrientation(LinearLayout.VERTICAL);
        page.addView(profileList);

        page.addView(section("LSPOSED MODULE"));
        LinearLayout module = card(page);
        moduleStatus = text("Memeriksa file modul…", 14, TEXT, true);
        module.addView(moduleStatus);
        module.addView(text("Kerangka modul tersedia untuk diagnostik/pengujian aplikasi yang dikembangkan sendiri. Hook perubahan identitas perangkat tidak diaktifkan.", 12, MUTED, false));

        page.addView(section("BUILD INFORMATION"));
        LinearLayout info = card(page);
        addInfo(info, "Package", getPackageName());
        addInfo(info, "Minimum Android", "API 31");
        addInfo(info, "Profile storage", "SQLite lokal");
        setContentView(scroll);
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
