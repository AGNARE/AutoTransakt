package com.autotransact.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private final Security security = new Security();
    private final Mpc mpc = new Mpc();
    private final Reporting reporting = new Reporting();
    private final Scheduler scheduler = new Scheduler();
    private final Notifications notifications = new Notifications();

    public Security getSecurity() {
        return security;
    }

    public Mpc getMpc() {
        return mpc;
    }

    public Reporting getReporting() {
        return reporting;
    }

    public Scheduler getScheduler() {
        return scheduler;
    }

    public Notifications getNotifications() {
        return notifications;
    }

    public static class Security {
        private String jwtSecret;
        private long jwtExpirationMinutes;

        public String getJwtSecret() {
            return jwtSecret;
        }

        public void setJwtSecret(String jwtSecret) {
            this.jwtSecret = jwtSecret;
        }

        public long getJwtExpirationMinutes() {
            return jwtExpirationMinutes;
        }

        public void setJwtExpirationMinutes(long jwtExpirationMinutes) {
            this.jwtExpirationMinutes = jwtExpirationMinutes;
        }
    }

    public static class Mpc {
        private boolean mockMode = true;
        private String baseUrl;

        public boolean isMockMode() {
            return mockMode;
        }

        public void setMockMode(boolean mockMode) {
            this.mockMode = mockMode;
        }

        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }
    }

    public static class Reporting {
        private String timezone = "Asia/Bishkek";

        public String getTimezone() {
            return timezone;
        }

        public void setTimezone(String timezone) {
            this.timezone = timezone;
        }
    }

    public static class Scheduler {
        private String registryCron;
        private String dailyReportCron;
        private String weeklyReportCron;
        private String monthlyReportCron;

        public String getRegistryCron() {
            return registryCron;
        }

        public void setRegistryCron(String registryCron) {
            this.registryCron = registryCron;
        }

        public String getDailyReportCron() {
            return dailyReportCron;
        }

        public void setDailyReportCron(String dailyReportCron) {
            this.dailyReportCron = dailyReportCron;
        }

        public String getWeeklyReportCron() {
            return weeklyReportCron;
        }

        public void setWeeklyReportCron(String weeklyReportCron) {
            this.weeklyReportCron = weeklyReportCron;
        }

        public String getMonthlyReportCron() {
            return monthlyReportCron;
        }

        public void setMonthlyReportCron(String monthlyReportCron) {
            this.monthlyReportCron = monthlyReportCron;
        }
    }

    public static class Notifications {
        private String adminEmail = "admin@autotransact.com";
        private boolean enabled = true;

        public String getAdminEmail() {
            return adminEmail;
        }

        public void setAdminEmail(String adminEmail) {
            this.adminEmail = adminEmail;
        }

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }
    }
}
