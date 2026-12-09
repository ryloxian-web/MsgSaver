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
        String line = app + " | " + t + ": " + m.toString().replace("\n", " ");
        if (seen.contains(line)) return;
        seen.add(line);
        if (seen.size() > 300) seen.remove(seen.iterator().next());
        String time = new SimpleDateFormat("dd/MM HH:mm", Locale.US).format(new Date());
        try (FileOutputStream f = openFileOutput("msgs.txt", MODE_APPEND)) {
            f.write((time + "  " + line + "\n").getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) { }
    }
}
