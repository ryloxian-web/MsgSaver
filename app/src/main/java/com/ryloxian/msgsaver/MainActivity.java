package com.ryloxian.msgsaver;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.provider.Settings;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    LinearLayout root, listLayout, btnRowRef;
    TextView titleView;
    EditText searchBox;
    List<String[]> allMessages = new ArrayList<>();
    boolean inChat = false;
    boolean darkMode = true;
    String currentSender = "";
    String searchQuery = "";

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        buildUI();
    }

    String bg1() { return darkMode ? "#1A1A2E" : "#F5F0E8"; }
    String bg2() { return darkMode ? "#16213E" : "#FFFFFF"; }
    String bg3() { return darkMode ? "#0F3460" : "#E8E0F5"; }
    String textMain() { return darkMode ? "#FFFFFF" : "#222222"; }
    String textSub() { return darkMode ? "#AAAAAA" : "#666666"; }

    void buildUI() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor(bg1()));
        root.setPadding(20, 40, 20, 20);

        LinearLayout titleRow = new LinearLayout(this);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);

        titleView = new TextView(this);
        titleView.setText("💬 Msg Saver");
        titleView.setTextSize(24);
        titleView.setTextColor(Color.parseColor(textMain()));
        titleView.setPadding(10, 10, 10, 20);
        LinearLayout.LayoutParams tvlp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1);
        titleRow.addView(titleView, tvlp);

        Button themeBtn = new Button(this);
        themeBtn.setText(darkMode ? "☀" : "🌙");
        themeBtn.setTextSize(16);
        GradientDrawable tbg = new GradientDrawable();
        tbg.setColor(Color.parseColor("#9D4EDD"));
        tbg.setCornerRadius(50);
        themeBtn.setBackground(tbg);
        themeBtn.setTextColor(Color.WHITE);
        themeBtn.setOnClickListener(v -> { darkMode = !darkMode; buildUI(); });
        titleRow.addView(themeBtn);
        root.addView(titleRow);

        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        Button perm = makeButton("Permission do", "#9D4EDD");
        perm.setOnClickListener(v -> startActivity(
            new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)));
        Button ref = makeButton("Refresh", "#00B4D8");
        ref.setOnClickListener(v -> load());
        Button clear = makeButton("Clear", "#E63946");
        clear.setOnClickListener(v -> {
            try (FileOutputStream f = openFileOutput("msgs.txt", MODE_PRIVATE)) {
                f.write("".getBytes(StandardCharsets.UTF_8));
            } catch (Exception e) { }
            MsgListener.seen.clear();
            load();
        });

        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1);
        bp.setMargins(0, 0, 8, 0);
        btnRow.addView(perm, bp);
        LinearLayout.LayoutParams bp2 = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1);
        bp2.setMargins(0, 0, 8, 0);
        btnRow.addView(ref, bp2);
        LinearLayout.LayoutParams bp3 = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1);
        btnRow.addView(clear, bp3);
        btnRowRef = btnRow;
        root.addView(btnRow);

        searchBox = new EditText(this);
        searchBox.setHint("Search sender...");
        searchBox.setHintTextColor(Color.parseColor("#888888"));
        searchBox.setTextColor(Color.parseColor(textMain()));
        searchBox.setPadding(24, 20, 24, 20);
        GradientDrawable sbg = new GradientDrawable();
        sbg.setColor(Color.parseColor(bg2()));
        sbg.setCornerRadius(20);
        searchBox.setBackground(sbg);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        slp.setMargins(0, 16, 0, 0);
        searchBox.setLayoutParams(slp);
        searchBox.setText(searchQuery);
        searchBox.addTextChangedListener(new TextWatcher() {
            public void afterTextChanged(Editable s) {
                searchQuery = s.toString().toLowerCase();
                if (!inChat) showContactList();
            }
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) {}
        });
        root.addView(searchBox);

        listLayout = new LinearLayout(this);
        listLayout.setOrientation(LinearLayout.VERTICAL);
        listLayout.setPadding(0, 20, 0, 0);

        ScrollView sv = new ScrollView(this);
        sv.addView(listLayout);
        root.addView(sv);

        setContentView(root);

        if (inChat) {
            btnRowRef.setVisibility(View.GONE);
            searchBox.setVisibility(View.GONE);
            titleView.setText("← " + currentSender);
            titleView.setOnClickListener(v -> onBackPressed());
        }

        load();
    }

    Button makeButton(String text, String color) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setTextColor(Color.WHITE);
        btn.setTextSize(12);
        btn.setPadding(10, 16, 10, 16);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor(color));
        bg.setCornerRadius(20);
        btn.setBackground(bg);
        return btn;
    }

    @Override
    public void onBackPressed() {
        if (inChat) {
            inChat = false;
            buildUI();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onResume() { super.onResume(); load(); }

    void load() {
        allMessages.clear();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(
                openFileInput("msgs.txt"), StandardCharsets.UTF_8))) {
            String s;
            while ((s = r.readLine()) != null) {
                String[] parts = s.split("\\|~\\|", 4);
                if (parts.length == 4) allMessages.add(parts);
            }
        } catch (Exception e) { }

        if (inChat) showChat(currentSender);
        else showContactList();
    }

    void showContactList() {
        listLayout.removeAllViews();
        if (allMessages.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("Abhi koi message nahi.");
            empty.setTextColor(Color.parseColor(textSub()));
            empty.setPadding(20, 40, 20, 20);
            listLayout.addView(empty);
            return;
        }

        LinkedHashMap<String, String[]> lastMsgPerSender = new LinkedHashMap<>();
        for (int i = allMessages.size() - 1; i >= 0; i--) {
            String[] m = allMessages.get(i);
            if (!lastMsgPerSender.containsKey(m[2])) lastMsgPerSender.put(m[2], m);
        }

        int i = 0;
        for (Map.Entry<String, String[]> e : lastMsgPerSender.entrySet()) {
            String sender = e.getKey();
            String[] m = e.getValue();
            boolean senderMatch = sender.toLowerCase().contains(searchQuery);
            boolean textMatch = m[3].toLowerCase().contains(searchQuery);
            if (!searchQuery.isEmpty() && !senderMatch && !textMatch) continue;

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.VERTICAL);
            row.setPadding(24, 24, 24, 24);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(Color.parseColor(bg2()));
            bg.setCornerRadius(20);
            row.setBackground(bg);

            TextView name = new TextView(this);
            name.setText(sender + "  [" + m[1] + "]");
            name.setTextColor(Color.parseColor(textMain()));
            name.setTextSize(17);
            row.addView(name);

            TextView preview = new TextView(this);
            String txt = m[3];
            if (txt.length() > 40) txt = txt.substring(0, 40) + "...";
            preview.setText(txt);
            preview.setTextColor(Color.parseColor(textSub()));
            preview.setTextSize(13);
            preview.setPadding(0, 6, 0, 0);
            row.addView(preview);

            TextView time = new TextView(this);
            time.setText(m[0]);
            time.setTextColor(Color.parseColor("#777777"));
            time.setTextSize(11);
            time.setPadding(0, 6, 0, 0);
            row.addView(time);

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 0, 0, 16);
            row.setLayoutParams(lp);

            row.setOnClickListener(v -> openChat(sender));

            row.setAlpha(0f);
            row.animate().alpha(1f).setStartDelay(i * 50L).setDuration(300).start();

            listLayout.addView(row);
            i++;
        }
    }

    void openChat(String sender) {
        inChat = true;
        currentSender = sender;
        buildUI();
    }

    String dateLabel(String dateStr) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM", Locale.US);
            Date msgDate = sdf.parse(dateStr);
            Calendar today = Calendar.getInstance();
            Calendar msgCal = Calendar.getInstance();
            msgCal.setTime(msgDate);
            msgCal.set(Calendar.YEAR, today.get(Calendar.YEAR));

            Calendar yesterday = (Calendar) today.clone();
            yesterday.add(Calendar.DAY_OF_YEAR, -1);

            if (sameDay(today, msgCal)) return "Today";
            if (sameDay(yesterday, msgCal)) return "Yesterday";
            return dateStr;
        } catch (Exception e) { return dateStr; }
    }

    boolean sameDay(Calendar a, Calendar b) {
        return a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR) &&
               a.get(Calendar.YEAR) == b.get(Calendar.YEAR);
    }

    void showChat(String sender) {
        listLayout.removeAllViews();
        List<String[]> chatMsgs = new ArrayList<>();
        for (String[] m : allMessages) {
            if (m[2].equals(sender)) chatMsgs.add(m);
        }

        String lastDate = "";
        int i = 0;
        for (String[] m : chatMsgs) {
            String date = m[0].split(" ")[0];
            if (!date.equals(lastDate)) {
                TextView header = new TextView(this);
                header.setText(dateLabel(date));
                header.setTextColor(Color.parseColor(textSub()));
                header.setTextSize(11);
                header.setGravity(Gravity.CENTER);
                header.setPadding(0, 16, 0, 16);
                listLayout.addView(header);
                lastDate = date;
            }

            LinearLayout bubbleWrap = new LinearLayout(this);
            bubbleWrap.setOrientation(LinearLayout.VERTICAL);
            bubbleWrap.setPadding(24, 16, 24, 16);

            GradientDrawable bg = new GradientDrawable();
            bg.setColor(Color.parseColor(bg3()));
            bg.setCornerRadius(24);
            bubbleWrap.setBackground(bg);

            TextView msg = new TextView(this);
            msg.setText(m[3]);
            msg.setTextColor(Color.parseColor(textMain()));
            msg.setTextSize(15);
            bubbleWrap.addView(msg);

            TextView time = new TextView(this);
            time.setText(m[0].split(" ")[1]);
            time.setTextColor(Color.parseColor(textSub()));
            time.setTextSize(10);
            time.setGravity(Gravity.END);
            time.setPadding(0, 6, 0, 0);
            bubbleWrap.addView(time);

            String fullText = m[3];
            bubbleWrap.setOnLongClickListener(v -> {
                ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                cm.setPrimaryClip(ClipData.newPlainText("msg", fullText));
                Toast.makeText(this, "Copied", Toast.LENGTH_SHORT).show();
                return true;
            });

            LinearLayout outer = new LinearLayout(this);
            outer.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams bwLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            bwLp.setMargins(0, 0, 80, 12);
            outer.addView(bubbleWrap, bwLp);

            outer.setAlpha(0f);
            outer.setTranslationY(20f);
            outer.animate().alpha(1f).translationY(0f).setStartDelay(i * 40L).setDuration(250).start();

            listLayout.addView(outer);
            i++;
        }
    }
            }
