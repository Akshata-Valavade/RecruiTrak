
package com.arrow.gc.recruitrak.entity;

import jakarta.persistence.*;

@Entity

@Table(name = "art_suggested_panel")
public class SuggestedPanelEntity {

    @Id

    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "art_suggested_panel_id")
    private Long id;

    @Column(name = "email_id")
    private String emailId; // Comma-separated email IDs


    @Column(name = "request_id")
    private Long requestId;

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmailId() {
        return emailId;
    }

    public void setEmailId(String emailId) {
        this.emailId = emailId;
    }

    public Long getRequestId() {
        return requestId;
    }

    public void setRequestId(Long requestId) {
        this.requestId = requestId;
    }
}
