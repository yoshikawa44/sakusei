package com.habitstep.service;

import com.habitstep.entity.PushDevice;
import com.habitstep.repository.PushDeviceRepository;
import com.habitstep.repository.TaskRepository;
import nl.martijndwars.webpush.*;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.impl.client.HttpClients;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.security.Security;
import java.time.LocalDate;
import java.nio.charset.StandardCharsets;

@Service
public class ReminderService {
    private final PushDeviceRepository devices;
    private final TaskRepository tasks;
    private final PushService sender;
    public final String publicKey;

    public ReminderService(PushDeviceRepository devices, TaskRepository tasks,
            @Value("${PUSH_PUBLIC:}") String pub, @Value("${PUSH_PRIVATE:}") String priv,
            @Value("${PUSH_SUBJECT:}") String subject) throws Exception {
        this.devices = devices;
        this.tasks = tasks;
        if (pub.isBlank() || priv.isBlank() || !subject.startsWith("mailto:")) {
            publicKey = "";
            sender = null;
        } else {
            Security.addProvider(new BouncyCastleProvider());
            sender = new PushService(pub, priv, subject);
            publicKey = pub;
        }
    }

    // 送信先はブラウザ各社の HTTPS 通知サービスだけに限定する。
    public static boolean allowed(String url) {
        return url != null && url.length() <= 1500 &&
            url.matches("https://(fcm[.]googleapis[.]com/(fcm/send|wp)|web[.]push[.]apple[.]com|updates[.]push[.]services[.]mozilla[.]com/wpush/v[12])/[a-zA-Z0-9_:.~-]+");
    }

    public boolean send(PushDevice d, String text) {
        if (!allowed(d.endpoint) || sender == null) return false;
        var config = RequestConfig.custom().setConnectTimeout(5000).setSocketTimeout(8000).build();
        try (var client = HttpClients.custom().disableRedirectHandling().disableAutomaticRetries()
                .setDefaultRequestConfig(config).build()) {
            var n = new Notification(d.endpoint, d.p256dh, d.auth, text.getBytes(StandardCharsets.UTF_8), 3600);
            var request = sender.preparePost(n, Encoding.AES128GCM);
            try (var response = client.execute(request)) {
                int status = response.getStatusLine().getStatusCode();
                if (status == 404 || status == 410) devices.delete(d);
                return status >= 200 && status < 300;
            }
        } catch (Exception ex) {
            System.err.println("Web Push failed: " + ex.getClass().getSimpleName());
            return false;
        }
    }

    // 1台につき日本時間で1日1回。失敗した端末は再実行時に再試行できる。
    public synchronized int deliver() {
        LocalDate today = LocalDate.now();
        int failed = 0;
        for (PushDevice d : devices.findAll()) {
            if (today.equals(d.lastSent)) continue;
            boolean habit = tasks.findHabitTasks(d.userId).stream().anyMatch(t -> !t.isDoneToday());
            boolean due = !tasks.findAlertTasks(d.userId, today.plusDays(7)).isEmpty();
            if (!habit && !due) continue;
            String message = habit && due ? "今日の習慣と長期タスクの期限を確認しましょう。"
                    : habit ? "今日の習慣に未完了の項目があります。" : "期限が近い、または期限を過ぎたタスクがあります。";
            if (send(d, message)) {
                d.lastSent = today;
                devices.save(d);
            } else failed++;
        }
        return failed;
    }
}
