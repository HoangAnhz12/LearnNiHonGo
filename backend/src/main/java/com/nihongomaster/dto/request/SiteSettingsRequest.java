package com.nihongomaster.dto.request;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

public class SiteSettingsRequest {
    @NotBlank
    @Size(max = 80)
    private String siteName;

    @NotBlank
    @Size(max = 255)
    private String tagline;

    @Size(max = 500)
    private String announcement;

    private boolean registrationOpen;

    @Email
    @Size(max = 255)
    private String contactEmail;

    @Size(max = 500)
    @Pattern(regexp = "^https?://[^\\s]+$")
    private String contactUrl;

    public String getSiteName() { return siteName; }
    public void setSiteName(String siteName) { this.siteName = siteName; }
    public String getTagline() { return tagline; }
    public void setTagline(String tagline) { this.tagline = tagline; }
    public String getAnnouncement() { return announcement; }
    public void setAnnouncement(String announcement) { this.announcement = announcement; }
    public boolean isRegistrationOpen() { return registrationOpen; }
    public void setRegistrationOpen(boolean registrationOpen) { this.registrationOpen = registrationOpen; }
    public String getContactEmail() { return contactEmail; }
    public void setContactEmail(String contactEmail) { this.contactEmail = contactEmail; }
    public String getContactUrl() { return contactUrl; }
    public void setContactUrl(String contactUrl) { this.contactUrl = contactUrl; }
}
