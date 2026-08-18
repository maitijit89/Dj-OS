package com.jmos.settings;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

public class SettingsActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setupLayout();
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    private void setupLayout() {
        ScrollView scrollView = new ScrollView(this);
        scrollView.setBackgroundColor(0xFF0B0D17);

        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setPadding(dp(16), dp(32), dp(16), dp(32));

        // Header
        TextView headerTitle = new TextView(this);
        headerTitle.setText("JM OS CONTROL CENTER");
        headerTitle.setTextSize(24);
        headerTitle.setTextColor(0xFF00E5FF);
        headerTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        headerTitle.setPadding(0, 0, 0, dp(24));
        mainLayout.addView(headerTitle);

        // System Info Card
        mainLayout.addView(createCategoryTitle("System Information"));
        mainLayout.addView(createSystemInfoCard());

        // Performance Settings
        mainLayout.addView(createCategoryTitle("Performance & Rendering"));
        mainLayout.addView(createSettingItem("HyperOS Fluidity Mode", "Enable ultra-smooth animations and transitions", true));
        mainLayout.addView(createSettingItem("Aggressive RAM Management", "Kill heavy background tasks aggressively", false));
        mainLayout.addView(createSettingItem("ZRAM Compression", "Enable high-ratio RAM compression", true));

        // Display & UI
        mainLayout.addView(createCategoryTitle("Display & UI"));
        mainLayout.addView(createSettingItem("Dynamic Gradient UI", "Use live gradients in system apps", true));
        mainLayout.addView(createSettingItem("Glassmorphism Effects", "Enable blurs and translucency", true));
        mainLayout.addView(createSettingItem("Center Clock", "Center the status bar clock", true));

        // Advanced
        mainLayout.addView(createCategoryTitle("Advanced"));
        mainLayout.addView(createSettingItem("Signature Spoofing", "Allow microG and custom service spoofing", true));
        mainLayout.addView(createSettingItem("Advanced Reboot Menu", "Show recovery and bootloader options", true));

        scrollView.addView(mainLayout);
        setContentView(scrollView);
    }

    private TextView createCategoryTitle(String title) {
        TextView textView = new TextView(this);
        textView.setText(title);
        textView.setTextSize(14);
        textView.setTextColor(0xFF8888AA);
        textView.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        textView.setAllCaps(true);
        textView.setPadding(dp(8), dp(24), dp(8), dp(8));
        return textView;
    }

    private View createSystemInfoCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(20), dp(20), dp(20), dp(20));

        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setCornerRadius(dp(16));
        cardBg.setColor(0xFF101026);
        cardBg.setStroke(dp(1), 0x3300E5FF);
        card.setBackground(cardBg);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        );
        params.bottomMargin = dp(16);
        card.setLayoutParams(params);

        TextView osVersion = new TextView(this);
        osVersion.setText("JM OS v2.0.0 (Production Level)");
        osVersion.setTextSize(18);
        osVersion.setTextColor(Color.WHITE);
        osVersion.setTypeface(Typeface.DEFAULT_BOLD);
        card.addView(osVersion);

        TextView androidVersion = new TextView(this);
        androidVersion.setText("Based on Android 15");
        androidVersion.setTextSize(14);
        androidVersion.setTextColor(0xFFAAAAAA);
        androidVersion.setPadding(0, dp(4), 0, 0);
        card.addView(androidVersion);
        
        TextView kernelInfo = new TextView(this);
        kernelInfo.setText("Kernel: JM-Vortex-Kernel");
        kernelInfo.setTextSize(12);
        kernelInfo.setTextColor(0xFF8888AA);
        kernelInfo.setPadding(0, dp(8), 0, 0);
        card.addView(kernelInfo);

        return card;
    }

    private View createSettingItem(String title, String summary, boolean defaultChecked) {
        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.HORIZONTAL);
        item.setGravity(Gravity.CENTER_VERTICAL);
        item.setPadding(dp(16), dp(16), dp(16), dp(16));
        
        GradientDrawable itemBg = new GradientDrawable();
        itemBg.setCornerRadius(dp(12));
        itemBg.setColor(0xFF15152D);
        itemBg.setStroke(dp(1), 0x22FFFFFF);
        
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        );
        params.bottomMargin = dp(8);
        item.setLayoutParams(params);
        item.setBackground(itemBg);

        LinearLayout textLayout = new LinearLayout(this);
        textLayout.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f
        );
        
        TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextSize(16);
        titleView.setTextColor(0xFFE5E5F0);
        textLayout.addView(titleView);

        TextView summaryView = new TextView(this);
        summaryView.setText(summary);
        summaryView.setTextSize(12);
        summaryView.setTextColor(0xFF8888AA);
        textLayout.addView(summaryView);

        item.addView(textLayout, textParams);

        Switch toggle = new Switch(this);
        toggle.setChecked(defaultChecked);
        toggle.setOnCheckedChangeListener((buttonView, isChecked) -> {
            Toast.makeText(this, title + " is now " + (isChecked ? "ON" : "OFF"), Toast.LENGTH_SHORT).show();
        });
        item.addView(toggle);

        return item;
    }
}
