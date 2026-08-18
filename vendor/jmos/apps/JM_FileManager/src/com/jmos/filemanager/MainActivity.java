package com.jmos.filemanager;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Environment;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {

    private ListView mListView;
    private LinearLayout mBreadcrumbLayout;
    private TextView mStatsTextView;
    private File mCurrentDir;
    private List<File> mFileList;
    private FileAdapter mAdapter;
    
    // Sorting state: 0 = Name, 1 = Date, 2 = Size
    private int mSortMode = 0;
    private TextView mSortButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        mFileList = new ArrayList<>();
        mCurrentDir = Environment.getExternalStorageDirectory();
        if (mCurrentDir == null || !mCurrentDir.exists()) {
            mCurrentDir = new File("/sdcard");
        }

        setupLayout();
        updateFileList();
    }

    // Helper to convert DP to PX
    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    private void setupLayout() {
        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setBackgroundColor(0xFF070714); // Deep Midnight Space Background

        // 1. BRANDED HEADER WITH GRADIENT
        LinearLayout headerBar = new LinearLayout(this);
        headerBar.setOrientation(LinearLayout.HORIZONTAL);
        headerBar.setGravity(Gravity.CENTER_VERTICAL);
        headerBar.setPadding(dp(20), dp(16), dp(20), dp(16));
        
        GradientDrawable headerGrad = new GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT,
            new int[]{0xFF0E0E2C, 0xFF003D4D}
        );
        headerBar.setBackground(headerGrad);

        // Logo Circle Glyph
        TextView logoCircle = new TextView(this);
        logoCircle.setText("JM");
        logoCircle.setTextSize(16);
        logoCircle.setTypeface(Typeface.DEFAULT_BOLD);
        logoCircle.setTextColor(Color.BLACK);
        logoCircle.setGravity(Gravity.CENTER);
        
        GradientDrawable logoBg = new GradientDrawable();
        logoBg.setShape(GradientDrawable.OVAL);
        logoBg.setColor(0xFF00E5FF); // Vibrant Cyan
        logoCircle.setBackground(logoBg);
        
        LinearLayout.LayoutParams logoParams = new LinearLayout.LayoutParams(dp(36), dp(36));
        logoParams.rightMargin = dp(16);
        headerBar.addView(logoCircle, logoParams);

        // Brand Name Block
        LinearLayout titleBlock = new LinearLayout(this);
        titleBlock.setOrientation(LinearLayout.VERTICAL);
        
        TextView appTitle = new TextView(this);
        appTitle.setText("JM FILE MANAGER");
        appTitle.setTextSize(18);
        appTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        appTitle.setTextColor(0xFF00E5FF);
        titleBlock.addView(appTitle);

        TextView subTitle = new TextView(this);
        subTitle.setText("JM OS System Utility • v2.0.0");
        subTitle.setTextSize(11);
        subTitle.setTextColor(0xFF8888AA);
        titleBlock.addView(subTitle);

        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f
        );
        headerBar.addView(titleBlock, titleParams);

        // Home Button
        TextView homeButton = new TextView(this);
        homeButton.setText("🏠");
        homeButton.setTextSize(18);
        homeButton.setGravity(Gravity.CENTER);
        homeButton.setPadding(dp(8), dp(8), dp(8), dp(8));
        homeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mCurrentDir = Environment.getExternalStorageDirectory();
                updateFileList();
            }
        });
        headerBar.addView(homeButton);

        mainLayout.addView(headerBar);

        // 2. DASHBOARD QUICK STATS BAR
        LinearLayout dashboardBar = new LinearLayout(this);
        dashboardBar.setOrientation(LinearLayout.HORIZONTAL);
        dashboardBar.setGravity(Gravity.CENTER_VERTICAL);
        dashboardBar.setPadding(dp(20), dp(10), dp(20), dp(10));
        dashboardBar.setBackgroundColor(0xFF0C0C22);

        mStatsTextView = new TextView(this);
        mStatsTextView.setText("Scanning storage...");
        mStatsTextView.setTextSize(13);
        mStatsTextView.setTextColor(0xFFAAAAAA);
        LinearLayout.LayoutParams statsParams = new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f
        );
        dashboardBar.addView(mStatsTextView, statsParams);

        // Sort Control Button
        mSortButton = new TextView(this);
        mSortButton.setText("Sort: Name ▾");
        mSortButton.setTextSize(12);
        mSortButton.setTypeface(Typeface.DEFAULT_BOLD);
        mSortButton.setTextColor(0xFF00E5FF);
        mSortButton.setPadding(dp(12), dp(6), dp(12), dp(6));
        
        GradientDrawable sortBg = new GradientDrawable();
        sortBg.setCornerRadius(dp(12));
        sortBg.setColor(0x2200E5FF);
        sortBg.setStroke(dp(1), 0x6600E5FF);
        mSortButton.setBackground(sortBg);
        
        mSortButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mSortMode = (mSortMode + 1) % 3;
                if (mSortMode == 0) mSortButton.setText("Sort: Name ▾");
                else if (mSortMode == 1) mSortButton.setText("Sort: Date ▾");
                else mSortButton.setText("Sort: Size ▾");
                sortFileList();
                mAdapter.notifyDataSetChanged();
            }
        });
        dashboardBar.addView(mSortButton);

        mainLayout.addView(dashboardBar);

        // Thin glow separator
        View divider = new View(this);
        divider.setBackgroundColor(0x2200E5FF);
        mainLayout.addView(divider, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));

        // 3. HORIZONTAL BREADCRUMB SCROLL
        HorizontalScrollView hsv = new HorizontalScrollView(this);
        hsv.setHorizontalScrollBarEnabled(false);
        hsv.setPadding(dp(16), dp(10), dp(16), dp(10));
        hsv.setBackgroundColor(0xFF08081A);

        mBreadcrumbLayout = new LinearLayout(this);
        mBreadcrumbLayout.setOrientation(LinearLayout.HORIZONTAL);
        mBreadcrumbLayout.setGravity(Gravity.CENTER_VERTICAL);
        hsv.addView(mBreadcrumbLayout);
        
        mainLayout.addView(hsv);

        // 4. MAIN LIST VIEW
        mListView = new ListView(this);
        mListView.setDivider(null); // Remove default divider to use Card margins
        mListView.setDividerHeight(0);
        mListView.setPadding(dp(16), dp(10), dp(16), dp(16));
        mListView.setClipToPadding(false);
        
        LinearLayout.LayoutParams listParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f
        );
        mainLayout.addView(mListView, listParams);

        setContentView(mainLayout);

        mAdapter = new FileAdapter();
        mListView.setAdapter(mAdapter);
        mListView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                File selectedFile = mFileList.get(position);
                if (selectedFile.isDirectory()) {
                    mCurrentDir = selectedFile;
                    updateFileList();
                } else {
                    Toast.makeText(MainActivity.this, "File: " + selectedFile.getName() + " (" + formatSize(selectedFile.length()) + ")", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void buildBreadcrumbs() {
        mBreadcrumbLayout.removeAllViews();
        
        String path = mCurrentDir.getAbsolutePath();
        String[] parts = path.split("/");
        
        // Add root node
        addBreadcrumbNode("storage", new File("/"));
        
        File accumPath = new File("/");
        for (String part : parts) {
            if (part.isEmpty()) continue;
            accumPath = new File(accumPath, part);
            
            // Add separator chevron
            TextView chevron = new TextView(this);
            chevron.setText(" › ");
            chevron.setTextColor(0xFF555577);
            chevron.setTextSize(14);
            mBreadcrumbLayout.addView(chevron);

            final File targetDir = accumPath;
            addBreadcrumbNode(part, targetDir);
        }
    }

    private void addBreadcrumbNode(String name, final File targetPath) {
        TextView node = new TextView(this);
        node.setText(name);
        node.setTextSize(13);
        node.setPadding(dp(6), dp(4), dp(6), dp(4));
        
        if (targetPath.getAbsolutePath().equals(mCurrentDir.getAbsolutePath())) {
            node.setTextColor(0xFF00E5FF); // Highlight current directory in cyan
            node.setTypeface(Typeface.DEFAULT_BOLD);
        } else {
            node.setTextColor(0xFF8888AA);
            node.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    mCurrentDir = targetPath;
                    updateFileList();
                }
            });
        }
        mBreadcrumbLayout.addView(node);
    }

    private void updateFileList() {
        mFileList.clear();

        File[] files = mCurrentDir.listFiles();
        
        // Add navigation node for parent directory
        File parent = mCurrentDir.getParentFile();
        if (parent != null && mCurrentDir.getPath().length() > 1 && !mCurrentDir.getAbsolutePath().equals("/sdcard")) {
            mFileList.add(parent);
        }

        int folderCount = 0;
        int fileCount = 0;

        if (files != null) {
            List<File> directories = new ArrayList<>();
            List<File> documents = new ArrayList<>();

            for (File file : files) {
                if (file.isDirectory()) {
                    directories.add(file);
                    folderCount++;
                } else {
                    documents.add(file);
                    fileCount++;
                }
            }

            // Apply active sorting model to partitions
            sortFilesList(directories);
            sortFilesList(documents);

            mFileList.addAll(directories);
            mFileList.addAll(documents);
        }

        mStatsTextView.setText("Folders: " + folderCount + "  |  Files: " + fileCount);
        
        buildBreadcrumbs();
        mAdapter.notifyDataSetChanged();
    }

    private void sortFileList() {
        // Exclude parent navigation item (..) if it exists at index 0
        int startIndex = 0;
        if (!mFileList.isEmpty() && mFileList.get(0).equals(mCurrentDir.getParentFile())) {
            startIndex = 1;
        }

        if (mFileList.size() > startIndex) {
            List<File> subList = mFileList.subList(startIndex, mFileList.size());
            sortFilesList(subList);
        }
    }

    private void sortFilesList(List<File> list) {
        Collections.sort(list, new Comparator<File>() {
            @Override
            public int compare(File f1, File f2) {
                if (mSortMode == 0) {
                    // Sort Name
                    return f1.getName().compareToIgnoreCase(f2.getName());
                } else if (mSortMode == 1) {
                    // Sort Date
                    return Long.compare(f2.lastModified(), f1.lastModified());
                } else {
                    // Sort Size
                    return Long.compare(f2.length(), f1.length());
                }
            }
        });
    }

    // Helper formatting methods for UI view
    private String formatSize(long size) {
        if (size <= 0) return "0 B";
        final String[] units = new String[]{"B", "KB", "MB", "GB", "TB"};
        int digitGroups = (int) (Math.log10(size) / Math.log10(1024));
        return String.format(Locale.getDefault(), "%.1f %s", size / Math.pow(1024, digitGroups), units[digitGroups]);
    }

    private String formatDate(long time) {
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy  HH:mm", Locale.getDefault());
        return sdf.format(new Date(time));
    }

    @Override
    public void onBackPressed() {
        File parent = mCurrentDir.getParentFile();
        if (parent != null && !mCurrentDir.getAbsolutePath().equals(Environment.getExternalStorageDirectory().getAbsolutePath()) && !mCurrentDir.getAbsolutePath().equals("/sdcard") && !mCurrentDir.getAbsolutePath().equals("/")) {
            mCurrentDir = parent;
            updateFileList();
        } else {
            super.onBackPressed();
        }
    }

    // CUSTOM MATERIAL CARD ADAPTER
    private class FileAdapter extends ArrayAdapter<File> {

        public FileAdapter() {
            super(MainActivity.this, 0, mFileList);
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            LinearLayout cardLayout;
            
            if (convertView == null) {
                // Construct Card Container Layout Programmatically
                cardLayout = new LinearLayout(getContext());
                cardLayout.setOrientation(LinearLayout.HORIZONTAL);
                cardLayout.setGravity(Gravity.CENTER_VERTICAL);
                cardLayout.setPadding(dp(16), dp(12), dp(16), dp(12));
                
                // Add margins around each list item to separate cards
                ListView.LayoutParams cardParams = new ListView.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                );
                cardLayout.setLayoutParams(cardParams);
                
                // Beautiful glassmorphism-style card background drawable
                GradientDrawable cardBg = new GradientDrawable();
                cardBg.setCornerRadius(dp(12));
                cardBg.setColor(0xFF101026); // Dark surface color
                cardBg.setStroke(dp(1), 0x22FFFFFF); // Slate soft border
                cardLayout.setBackground(cardBg);
            } else {
                cardLayout = (LinearLayout) convertView;
            }

            // Adjust card margin dynamically (workaround for ListView item limits)
            ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) cardLayout.getLayoutParams();
            if (mlp != null) {
                mlp.setMargins(0, 0, 0, dp(10)); // 10dp bottom spacing
                cardLayout.requestLayout();
            }

            File file = mFileList.get(position);

            // Reconstruct card content views programmatically
            cardLayout.removeAllViews();

            // 1. Icon column
            TextView iconText = new TextView(getContext());
            iconText.setTextSize(24);
            iconText.setGravity(Gravity.CENTER);
            
            LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(dp(44), dp(44));
            iconParams.rightMargin = dp(16);
            cardLayout.addView(iconText, iconParams);

            // 2. Info text vertical column
            LinearLayout infoColumn = new LinearLayout(getContext());
            infoColumn.setOrientation(LinearLayout.VERTICAL);
            
            TextView nameText = new TextView(getContext());
            nameText.setTextSize(15);
            nameText.setTypeface(Typeface.DEFAULT_BOLD);
            nameText.setTextColor(0xFFE5E5F0);
            nameText.setSingleLine(true);
            infoColumn.addView(nameText);

            TextView metaText = new TextView(getContext());
            metaText.setTextSize(12);
            metaText.setTextColor(0xFF8888AA);
            infoColumn.addView(metaText);

            LinearLayout.LayoutParams infoParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f
            );
            cardLayout.addView(infoColumn, infoParams);

            // 3. Arrow chevron indicator
            TextView chevron = new TextView(getContext());
            chevron.setText("›");
            chevron.setTextSize(20);
            chevron.setTextColor(0xFF555577);
            chevron.setGravity(Gravity.CENTER);
            cardLayout.addView(chevron, new LinearLayout.LayoutParams(dp(20), dp(44)));

            // Bind metadata and style parameters
            if (file.equals(mCurrentDir.getParentFile())) {
                iconText.setText("↩");
                iconText.setTextColor(0xFF00E5FF);
                nameText.setText(".. (Go Back)");
                nameText.setTextColor(0xFF00E5FF);
                metaText.setText("Parent Directory");
            } else {
                nameText.setText(file.getName());
                if (file.isDirectory()) {
                    iconText.setText("📁");
                    nameText.setTextColor(0xFFE5E5F0);
                    
                    // Count subfiles inside folders
                    File[] subFiles = file.listFiles();
                    int subCount = subFiles != null ? subFiles.length : 0;
                    metaText.setText(subCount + " items  |  " + formatDate(file.lastModified()));
                } else {
                    iconText.setText("📄");
                    nameText.setTextColor(0xFFC0C0E0);
                    metaText.setText(formatSize(file.length()) + "  |  " + formatDate(file.lastModified()));
                }
            }

            return cardLayout;
        }
    }
}
