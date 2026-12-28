package com.tabx.app;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.BatteryManager;
import android.os.Bundle;
import android.os.Environment;
import android.os.StatFs;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import android.content.SharedPreferences;
import java.text.DecimalFormat;

public class MainActivity extends Activity {
    private final int bg = Color.rgb(9, 13, 27);
    private final int panel = Color.rgb(20, 28, 49);
    private final int cyan = Color.rgb(70, 215, 245);
    private final int white = Color.rgb(238, 244, 255);
    private final int muted = Color.rgb(150, 166, 193);
    private LinearLayout root;
    private TextView batteryValue;
    private TextView storageValue;
    private EditText notes;
    private SharedPreferences prefs;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("tabx_local", MODE_PRIVATE);
        buildScreen();
    }

    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }

    private GradientDrawable shape(int color, int stroke) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(18));
        if (stroke != 0) d.setStroke(dp(1), stroke);
        return d;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private void buildScreen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(28), dp(20), dp(28));
        root.setBackgroundColor(bg);
        scroll.addView(root);
        setContentView(scroll);

        TextView brand = text("TAB-X  /  FIELD CONSOLE", 12, cyan, true);
        root.addView(brand);
        TextView title = text("Your tablet.\nUnder control.", 30, white, true);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(-1, -2);
        titleLp.topMargin = dp(12);
        root.addView(title, titleLp);
        TextView subtitle = text("A lightweight offline control center", 13, muted, false);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(-1, -2);
        subLp.topMargin = dp(7);
        root.addView(subtitle, subLp);

        LinearLayout stats = new LinearLayout(this);
        stats.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams statsLp = new LinearLayout.LayoutParams(-1, -2);
        statsLp.topMargin = dp(24);
        root.addView(stats, statsLp);
        batteryValue = text("--", 25, cyan, true);
        storageValue = text("--", 18, white, true);
        stats.addView(statCard("BATTERY", batteryValue), new LinearLayout.LayoutParams(0, dp(104), 1));
        View gap = new View(this);
        stats.addView(gap, new LinearLayout.LayoutParams(dp(10), 1));
        stats.addView(statCard("APP STORAGE", storageValue), new LinearLayout.LayoutParams(0, dp(104), 1));
        refreshStats();

        section("DEVICE INSPECTOR");
        addInfo("Model", android.os.Build.MANUFACTURER + " " + android.os.Build.MODEL);
        addInfo("Android", android.os.Build.VERSION.RELEASE + "  (API " + android.os.Build.VERSION.SDK_INT + ")");
        addInfo("App version", "TAB-X 1.0");

        section("QUICK TOOLS");
        addAction("Wi-Fi settings", "Open network controls", () -> openSettings(Settings.ACTION_WIFI_SETTINGS));
        addAction("Bluetooth settings", "Manage nearby devices", () -> openSettings(Settings.ACTION_BLUETOOTH_SETTINGS));
        addAction("Display settings", "Brightness and screen options", () -> openSettings(Settings.ACTION_DISPLAY_SETTINGS));
        addAction("System settings", "Open Android settings", () -> openSettings(Settings.ACTION_SETTINGS));

        section("FIELD NOTES");
        notes = new EditText(this);
        notes.setTextColor(white);
        notes.setHintTextColor(muted);
        notes.setHint("Write a note. It stays on this tablet.");
        notes.setText(prefs.getString("notes", ""));
        notes.setGravity(Gravity.TOP | Gravity.START);
        notes.setMinLines(4);
        notes.setPadding(dp(14), dp(12), dp(14), dp(12));
        notes.setBackground(shape(panel, Color.rgb(45, 66, 98)));
        root.addView(notes, new LinearLayout.LayoutParams(-1, dp(124)));
        Button save = button("SAVE NOTES");
        LinearLayout.LayoutParams saveLp = new LinearLayout.LayoutParams(-1, dp(48));
        saveLp.topMargin = dp(10);
        root.addView(save, saveLp);
        save.setOnClickListener(v -> {
            prefs.edit().putString("notes", notes.getText().toString()).apply();
            Toast.makeText(this, "Notes saved on this device", Toast.LENGTH_SHORT).show();
        });

        TextView footer = text("TAB-X  •  OFFLINE FIRST  •  VERSION 1.0", 10, muted, true);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams footLp = new LinearLayout.LayoutParams(-1, -2);
        footLp.topMargin = dp(28);
        root.addView(footer, footLp);
    }

    private View statCard(String label, TextView value) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(14), dp(14), dp(10), dp(10));
        box.setBackground(shape(panel, Color.rgb(39, 58, 88)));
        TextView l = text(label, 10, muted, true);
        box.addView(l);
        LinearLayout.LayoutParams valueLp = new LinearLayout.LayoutParams(-1, -2);
        valueLp.topMargin = dp(10);
        box.addView(value, valueLp);
        return box;
    }

    private void section(String name) {
        TextView t = text(name, 11, cyan, true);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(25);
        lp.bottomMargin = dp(10);
        root.addView(t, lp);
    }

    private void addInfo(String key, String value) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(14), dp(13), dp(14), dp(13));
        row.setBackground(shape(panel, 0));
        TextView left = text(key, 13, muted, false);
        TextView right = text(value, 13, white, true);
        right.setGravity(Gravity.END);
        row.addView(left, new LinearLayout.LayoutParams(0, -2, 1));
        row.addView(right, new LinearLayout.LayoutParams(0, -2, 1));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.bottomMargin = dp(7);
        root.addView(row, lp);
    }

    private Button button(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(Color.rgb(5, 20, 34));
        b.setTextSize(12);
        b.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        b.setAllCaps(false);
        b.setBackground(shape(cyan, 0));
        return b;
    }

    private void addAction(String title, String detail, Runnable action) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(14), dp(10), dp(10), dp(10));
        row.setBackground(shape(panel, 0));
        LinearLayout labels = new LinearLayout(this);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.addView(text(title, 14, white, true));
        TextView sub = text(detail, 11, muted, false);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(-1, -2);
        subLp.topMargin = dp(4);
        labels.addView(sub, subLp);
        row.addView(labels, new LinearLayout.LayoutParams(0, -2, 1));
        Button go = button("OPEN");
        row.addView(go, new LinearLayout.LayoutParams(dp(76), dp(42)));
        go.setOnClickListener(v -> action.run());
        row.setOnClickListener(v -> action.run());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.bottomMargin = dp(8);
        root.addView(row, lp);
    }

    private void refreshStats() {
        Intent battery = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (battery != null) {
            int level = battery.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            int scale = battery.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
            if (level >= 0 && scale > 0) batteryValue.setText((level * 100 / scale) + "%");
        }
        try {
            StatFs stat = new StatFs(Environment.getDataDirectory().getAbsolutePath());
            long free = stat.getAvailableBytes();
            storageValue.setText(formatSize(free) + " free");
        } catch (Exception e) {
            storageValue.setText("Unavailable");
        }
    }

    private String formatSize(long bytes) {
        double gb = bytes / (1024.0 * 1024.0 * 1024.0);
        return new DecimalFormat("0.0").format(gb) + " GB";
    }

    private void openSettings(String action) {
        try { startActivity(new Intent(action)); }
        catch (Exception e) { Toast.makeText(this, "Setting unavailable", Toast.LENGTH_SHORT).show(); }
    }
}
