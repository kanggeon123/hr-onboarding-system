package com.beaconfire.hiring.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "hiring")
public class HiringProperties {
    private int registrationTokenHours = 3;
    private String registrationUrl = "http://localhost:5173/register";
    private String frontendBaseUrl = "http://localhost:5173";
    private String hrEmailFrom = "hr@beaconfire.local";
    private boolean emailEnabled = false;

    public int getRegistrationTokenHours() { return registrationTokenHours; }
    public void setRegistrationTokenHours(int registrationTokenHours) { this.registrationTokenHours = registrationTokenHours; }
    public String getRegistrationUrl() { return registrationUrl; }
    public void setRegistrationUrl(String registrationUrl) { this.registrationUrl = registrationUrl; }
    public String getFrontendBaseUrl() { return frontendBaseUrl; }
    public void setFrontendBaseUrl(String frontendBaseUrl) { this.frontendBaseUrl = frontendBaseUrl; }
    public String getHrEmailFrom() { return hrEmailFrom; }
    public void setHrEmailFrom(String hrEmailFrom) { this.hrEmailFrom = hrEmailFrom; }
    public boolean isEmailEnabled() { return emailEnabled; }
    public void setEmailEnabled(boolean emailEnabled) { this.emailEnabled = emailEnabled; }
}
