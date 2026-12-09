package com.ryloxian.msgsaver;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class MainActivity extends Activity {
    TextView tv;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        Button perm = new Button(this);
        perm.setText("Permission do");
        perm.setOnClickListener(v -> startActivity(
            new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)));
        Button ref = new Button(this);
        ref.setText("Refresh");
        ref.setOnClickListener(v -> load());
        tv = new TextView(this);
        tv.setPadding(24, 24, 24, 24);
        tv.setTextIsSelectable(true);
        ScrollView sv = new ScrollView(this);
        sv.addView(tv);
        l.addView(perm);
        l.addView(ref);
        l.addView(sv);
        setContentView(l);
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
        tv.setText(lines.isEmpty() ? "Abhi koi message nahi." : String.join("\n\n", lines));
    }
}
