package com.ryloxian.msgsaver;

import android.app.Activity;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.animation.AnimationUtils;
import android.widget.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class MainActivity extends Activity {
    LinearLayout listLayout;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#1A1A2E"));
        root.setPadding(20, 40, 20, 20);

        TextView title = new TextView(this);
        title.setText("💬 Msg Saver");
        title.setTextSize(26);
        title.setTextColor(Color.WHITE);
        title.setPadding(10, 10, 10, 30);
        root.addView(title);

        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);

        Button perm = makeButton("Grant permission", "#9D4EDD");
        perm.setOnClickListener(v -> startActivity(
            new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)));

        Button ref = makeButton("Refresh", "#00B4D8");
        ref.setOnClickListener(v -> load());

        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1);
        bp.setMargins(0, 0, 10, 0);
        btnRow.addView(perm, bp);
        LinearLayout.LayoutParams bp2 = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1);
        btnRow.addView(ref, bp2);
        root.addView(btnRow);

        listLayout = new LinearLayout(this);
        listLayout.setOrientation(LinearLayout.VERTICAL);
        listLayout.setPadding(0, 20, 0, 0);

        ScrollView sv = new ScrollView(this);
        sv.addView(listLayout);
        root.addView(sv);

        setContentView(root);
    }

    Button makeButton(String text, String color) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setTextColor(Color.WHITE);
        btn.setPadding(20, 20, 20, 20);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor(color));
        bg.setCornerRadius(24);
        btn.setBackground(bg);
        return btn;
    }

    @Override
    protected void onResume() { super.onResume(); load(); }

    void load() {
        List<String> lines = new ArrayList<>();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(
                openFileInput("msgs.txt"), StandardCharsets.UTF_8))) {
            String s;
            while ((s = r.readLine()) != null) lines.add(s);
        } catch (Exception e) { }
        Collections.reverse(lines);

        listLayout.removeAllViews();

        if (lines.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("No messages yet.");
            empty.setTextColor(Color.parseColor("#AAAAAA"));
            empty.setPadding(20, 40, 20, 20);
            listLayout.addView(empty);
            return;
        }

        String[] colors = {"#16213E", "#0F3460", "#1B1B2F"};
        int i = 0;
        for (String line : lines) {
            TextView tv = new TextView(this);
            tv.setText(line);
            tv.setTextColor(Color.WHITE);
            tv.setTextSize(15);
            tv.setPadding(24, 24, 24, 24);

            GradientDrawable bg = new GradientDrawable();
            bg.setColor(Color.parseColor(colors[i % colors.length]));
            bg.setCornerRadius(20);
            tv.setBackground(bg);

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 0, 0, 16);
            tv.setLayoutParams(lp);

            listLayout.addView(tv);

            tv.setAlpha(0f);
            tv.setTranslationY(40f);
            tv.animate().alpha(1f).translationY(0f).setDuration(350).setStartDelay(i * 60L).start();

            i++;
        }
    }
}
