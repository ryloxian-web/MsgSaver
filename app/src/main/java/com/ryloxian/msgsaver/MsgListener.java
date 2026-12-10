package com.ryloxian.msgsaver;

import android.app.Notification;
import android.os.Bundle;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;

public class MsgListener extends NotificationListenerService {
    static LinkedHashSet<String> seen = new LinkedHashSet<>();

    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {
        String pkg = sbn.getPackageName();
        String app;
        if (pkg.equals("com.whatsapp")) app = "WA";
        else if (pkg.equals("com.whatsapp.w4b")) app = "Business";
        else return;
        Notification n = sbn.getNotification();
        if ((n.flags & Notification.FLAG_GROUP_SUMMARY) != 0) return;
        Bundle ex = n.extras;
        CharSequence t = ex.getCharSequence(Notification.EXTRA_TITLE);
        CharSequence m = ex.getCharSequence(Notification.EXTRA_TEXT);
        if (t == null || m == null) return;
        String sender = t.toString();
        String text = m.toString().replace("\n", " ").replace("|~|", " ");

        String lower = text.toLowerCase();
        String icon = "";
        if (lower.contains("photo")) icon = "📷 ";
        else if (lower.contains("video")) icon = "🎥 ";
        else if (lower.contains("voice message") || lower.contains("audio")) icon = "🎤 ";
        else if (lower.contains("sticker")) icon = "🧩 ";
        else if (lower.contains("document")) icon = "📄 ";
        else if (lower.contains("gif")) icon = "🎞 ";
        text = icon + text;

        String key = app + sender + text;
        if (seen.contains(key)) return;
        seen.add(key);
        if (seen.size() > 500) seen.remove(seen.iterator().next());
        String time = new SimpleDateFormat("dd/MM HH:mm", Locale.US).format(new Date());
        String line = time + "|~|" + app + "|~|" + sender + "|~|" + text;
        try (FileOutputStream f = openFileOutput("msgs.txt", MODE_APPEND)) {
            f.write((line + "\n").getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) { }
    }
}
