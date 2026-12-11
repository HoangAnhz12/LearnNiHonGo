package com.nihongomaster.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "site_settings")
public class SiteSettings extends BaseEntity {
    @Id
    private Long id;

    @Column(name = "site_name", nullable = false, length = 80)
    private String siteName;

    @Column(nullable = false, length = 255)
    private String tagline;

    @Column(length = 500)
    private String announcement;

    @Column(name = "registration_open", nullable = false)
    private boolean registrationOpen;

    @Column(name = "contact_email", length = 255)
    private String contactEmail;

    @Column(name = "contact_url", length = 500)
    private String contactUrl;

    protected SiteSettings() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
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
