package com.chayuan.backend.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Data
@Configuration
@ConfigurationProperties(prefix = "warning")
public class WarningSettings {

    private Thresholds warningThresholds = new Thresholds();
    private List<Rule> notificationRules = new ArrayList<>(Arrays.asList(
            new Rule("紧急", "邮件和短信通知", true, Arrays.asList("张三", "李四")),
            new Rule("高", "邮件通知", true, Arrays.asList("王五")),
            new Rule("中", "应用内通知", true, Arrays.asList("赵六")),
            new Rule("低", "无需通知", false, new ArrayList<>())
    ));

    @Data
    public static class Thresholds {
        private int critical = 20;
        private int high = 10;
        private int medium = 5;
    }

    @Data
    public static class Rule {
        private String condition;
        private String action;
        private boolean enabled;
        private List<String> assignedUsers;

        public Rule() {}

        public Rule(String condition, String action, boolean enabled, List<String> assignedUsers) {
            this.condition = condition;
            this.action = action;
            this.enabled = enabled;
            this.assignedUsers = assignedUsers;
        }
    }
}