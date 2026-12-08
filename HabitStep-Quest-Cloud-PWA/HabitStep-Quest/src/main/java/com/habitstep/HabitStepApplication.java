package com.habitstep;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import java.util.TimeZone;

@SpringBootApplication
public class HabitStepApplication {
    public static void main(String[] args) {
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Tokyo"));
        SpringApplication.run(HabitStepApplication.class, args);
        System.out.println("\n=========================================================");
        System.out.println("  ⚔️ HabitStep Quest v3.0 (Cloud & PWA対応) が起動しました！");
        System.out.println("  アクセスURL: http://localhost:8080");
        System.out.println("  デモアカウント: ID = demo / PASS = demo1234");
        System.out.println("=========================================================\n");
    }
}
