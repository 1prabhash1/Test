package com.example.dspchecker;

import android.app.Activity;
import android.os.Bundle;
import android.os.Build;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.media.AudioManager;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private String adbCommands =
            "adb shell getprop ro.product.model\\n" +
            "adb shell getprop ro.product.device\\n" +
            "adb shell getprop ro.board.platform\\n" +
            "adb shell getprop ro.hardware\\n" +
            "adb shell dumpsys soundtrigger";

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        int pad = dp(20);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(pad, pad, pad, pad);
        page.setBackgroundColor(0xFFF5F7FA);

        ScrollView scroll = new ScrollView(this);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(content);

        TextView title = new TextView(this);
        title.setText("DSP Checker");
        title.setTextSize(26);
        title.setTypeface(null, Typeface.BOLD);
        title.setTextColor(0xFF172033);
        content.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Basic device diagnostics for low-power voice wake-up support");
        subtitle.setTextSize(14);
        subtitle.setTextColor(0xFF526078);
        subtitle.setPadding(0, dp(6), 0, dp(18));
        content.addView(subtitle);

        addSection(content, "DEVICE INFORMATION");
        addInfo(content, "Manufacturer", Build.MANUFACTURER);
        addInfo(content, "Model", Build.MODEL);
        addInfo(content, "Device", Build.DEVICE);
        addInfo(content, "Board", Build.BOARD);
        addInfo(content, "Hardware", Build.HARDWARE);
        addInfo(content, "Android version", Build.VERSION.RELEASE);
        addInfo(content, "SDK level", String.valueOf(Build.VERSION.SDK_INT));

        addSection(content, "AUDIO CAPABILITY CLUES");
        AudioManager audio = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        String lowLatency = audio.getProperty(AudioManager.PROPERTY_SUPPORT_AUDIO_LOW_LATENCY);
        String unprocessed = audio.getProperty(AudioManager.PROPERTY_SUPPORT_AUDIO_SOURCE_UNPROCESSED);
        addInfo(content, "Low-latency audio", displayProperty(lowLatency));
        addInfo(content, "Unprocessed audio source", displayProperty(unprocessed));
        boolean hasMic = getPackageManager().hasSystemFeature(PackageManager.FEATURE_MICROPHONE);
        addInfo(content, "Microphone feature", hasMic ? "Available" : "Not reported");

        TextView status = new TextView(this);
        status.setText("RESULT: NOT CONFIRMED");
        status.setTextSize(17);
        status.setTypeface(null, Typeface.BOLD);
        status.setTextColor(0xFF9A5B00);
        status.setPadding(0, dp(18), 0, dp(5));
        content.addView(status);

        TextView explanation = new TextView(this);
        explanation.setText(
            "These Android properties do NOT prove that a dedicated DSP or third-party " +
            "wake-word service is available. Low-latency audio is not the same as DSP " +
            "hotword detection. This app does not turn on or record from your microphone."
        );
        explanation.setTextSize(14);
        explanation.setTextColor(0xFF344054);
        content.addView(explanation);

        addSection(content, "NEXT CHECK — ADB");
        TextView adbHelp = new TextView(this);
        adbHelp.setText(
            "Connect the phone to a computer with USB debugging enabled, then run the " +
            "commands below in a terminal. The soundtrigger command may be unavailable " +
            "or restricted on some phone software; that alone does not prove there is no DSP."
        );
        adbHelp.setTextSize(14);
        adbHelp.setTextColor(0xFF344054);
        content.addView(adbHelp);

        TextView commands = new TextView(this);
        commands.setText(adbCommands);
        commands.setTextIsSelectable(true);
        commands.setTextSize(13);
        commands.setTypeface(Typeface.MONOSPACE);
        commands.setTextColor(0xFF087443);
        commands.setBackgroundColor(0xFFE8F5EE);
        commands.setPadding(dp(12), dp(12), dp(12), dp(12));
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        cp.setMargins(0, dp(10), 0, dp(10));
        content.addView(commands, cp);

        Button copy = new Button(this);
        copy.setText("Copy ADB commands");
        copy.setOnClickListener(v -> {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
            clipboard.setPrimaryClip(ClipData.newPlainText("DSP Checker ADB commands", adbCommands));
            Toast.makeText(this, "Commands copied", Toast.LENGTH_SHORT).show();
        });
        content.addView(copy);

        TextView footer = new TextView(this);
        footer.setText("Privacy: no microphone permission • no audio recording • works offline");
        footer.setTextSize(12);
        footer.setTextColor(0xFF667085);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, dp(20), 0, dp(8));
        content.addView(footer);

        page.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT));
        setContentView(page);
    }

    private String displayProperty(String value) {
        if (value == null || value.trim().isEmpty()) return "Not reported";
        return value;
    }

    private void addSection(LinearLayout parent, String text) {
        TextView heading = new TextView(this);
        heading.setText(text);
        heading.setTextSize(12);
        heading.setTypeface(null, Typeface.BOLD);
        heading.setTextColor(0xFF526078);
        heading.setPadding(0, dp(20), 0, dp(8));
        parent.addView(heading);
    }

    private void addInfo(LinearLayout parent, String label, String value) {
        TextView row = new TextView(this);
        row.setText(label + "\n" + value);
        row.setTextSize(15);
        row.setTextColor(0xFF172033);
        row.setBackgroundColor(0xFFFFFFFF);
        row.setPadding(dp(12), dp(10), dp(12), dp(10));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, dp(7));
        parent.addView(row, lp);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
