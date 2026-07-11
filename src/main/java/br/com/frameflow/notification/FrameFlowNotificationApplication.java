package br.com.frameflow.notification;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "br.com.frameflow")
public class FrameFlowNotificationApplication {
    public static void main(String[] args) {
        SpringApplication.run(FrameFlowNotificationApplication.class, args);
    }
}