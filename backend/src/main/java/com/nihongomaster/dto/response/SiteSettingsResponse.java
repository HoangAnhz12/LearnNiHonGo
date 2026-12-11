package com.nihongomaster.dto.response;

public class SiteSettingsResponse {
    private final String siteName;
    private final String tagline;
    private final String announcement;
    private final boolean registrationOpen;
    private final String contactEmail;
    private final String contactUrl;

    public SiteSettingsResponse(String siteName, String tagline, String announcement,
                                boolean registrationOpen, String contactEmail, String contactUrl) {
        this.siteName = siteName;
        this.tagline = tagline;
        this.announcement = announcement;
        this.registrationOpen = registrationOpen;
        this.contactEmail = contactEmail;
        this.contactUrl = contactUrl;
    }

    public String getSiteName() { return siteName; }
    public String getTagline() { return tagline; }
    public String getAnnouncement() { return announcement; }
    public boolean isRegistrationOpen() { return registrationOpen; }
    public String getContactEmail() { return contactEmail; }
    public String getContactUrl() { return contactUrl; }
}
