package com.habitstep.controller;

import com.habitstep.entity.PushDevice;
import com.habitstep.repository.PushDeviceRepository;
import com.habitstep.service.ReminderService;
import com.habitstep.service.UserService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.security.Principal;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@RestController
public class PushController {
    private final PushDeviceRepository devices;
    private final ReminderService reminders;
    private final UserService users;
    @Value("${CRON_SECRET:}") private String secret;

    public PushController(PushDeviceRepository devices, ReminderService reminders, UserService users) {
        this.devices = devices;
        this.reminders = reminders;
        this.users = users;
    }

    public record Registration(String endpoint, String p256dh, String auth) {}

    @GetMapping("/push/key")
    public Map<String,String> key() {
        return Map.of("key", reminders.publicKey);
    }

    @PostMapping("/push/{action}")
    public synchronized Map<String,Boolean> update(@PathVariable String action, @RequestBody Registration r, Principal principal) {
        Integer id = users.findByUserid(principal.getName()).getId();
        if (!ReminderService.allowed(r.endpoint())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        PushDevice d = devices.findByEndpoint(r.endpoint()).orElse(null);
        boolean mine = d != null && id.equals(d.userId);
        if ("status".equals(action)) return Map.of("active", mine);
        if ("off".equals(action)) {
            if (mine) devices.delete(d);
            return Map.of("active",false);
        }
        if ("test".equals(action) && mine) {
            if (!reminders.send(d,"テスト通知です。タップしてクエストボードを開けます。"))
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY);
            return Map.of("active",true);
        }
        if (!"on".equals(action) || reminders.publicKey.isBlank() || r.p256dh()==null || r.auth()==null
                || !r.p256dh().matches("[A-Za-z0-9_-]{87}") || !r.auth().matches("[A-Za-z0-9_-]{22}"))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        if (d != null && !mine) throw new ResponseStatusException(HttpStatus.CONFLICT);
        if (d == null && devices.countByUserId(id) >= 8) throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS);
        if (d == null) d = new PushDevice();
        d.userId=id;
        d.endpoint=r.endpoint();
        d.p256dh=r.p256dh();
        d.auth=r.auth();
        devices.save(d);
        return Map.of("active",true);
    }

    @PostMapping("/internal/reminders")
    public org.springframework.http.ResponseEntity<String> daily(@RequestHeader(value="X-Reminder-Key", defaultValue="") String key) {
        if (secret.length()<32 || !MessageDigest.isEqual(secret.getBytes(StandardCharsets.UTF_8),
                key.getBytes(StandardCharsets.UTF_8))) return org.springframework.http.ResponseEntity.status(403).body("Forbidden");
        if (reminders.publicKey.isBlank() || reminders.deliver()>0)
            return org.springframework.http.ResponseEntity.status(503).body("Check push configuration or failed devices");
        return org.springframework.http.ResponseEntity.ok("OK");
    }
}
