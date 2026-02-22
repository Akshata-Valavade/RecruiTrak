package com.arrow.gc.recruitrak.entity;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity

@Table(name = "interview")
public class ScheduleInterviewEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "interview_id") 
    private Long interviewId;

    @ManyToOne
    @JoinColumn(name = "candidate_id", referencedColumnName = "candidate_id")
    private ArtCandidateEntity ArtCandidate;

    @JoinColumn(name = "request_id")
    private Long requestId; 
    
    @Column(name = "round_type")
    private String roundType;

	@Column(name = "interview_date_time")
    private LocalDateTime interviewDateTime;

    @Column(name = "attendees")
    private String attendees;

    @Column(name = "title")
    private String title;

    @Column(name = "description")
    private String description;

    @Column(name = "status")
    private String status;
    
    @Column(name = "screenshot_path")
    @JsonIgnore
    private String screenshotPath;
    
    @ManyToOne
    @JoinColumn(name = "scheduled_by", referencedColumnName = "global_id")
    private ArtUserEntity ArtUser;

    @Column(name = "scheduled_at_date_time")
    private LocalDateTime scheduledAtDateTime;

    @Column(name = "updated_by")
    private String updatedBy;

    @Column(name = "updated_date_time")
    private LocalDateTime updatedDateTime;

	public Long getInterviewId() {
		return interviewId;
	}

	public void setInterviewId(Long interviewId) {
		this.interviewId = interviewId;
	}

	public ArtCandidateEntity getArtCandidate() {
		return ArtCandidate;
	}

	public void setArtCandidate(ArtCandidateEntity artCandidate) {
		ArtCandidate = artCandidate;
	}

	public Long getRequestId() {
		return requestId;
	}

	public void setRequestId(Long requestId) {
		this.requestId = requestId;
	}
	
	
	public String getRoundType() {
		return roundType;
	}

	public void setRoundType(String roundType) {
		this.roundType = roundType;
	}

	public LocalDateTime getInterviewDateTime() {
		return interviewDateTime;
	}

	public void setInterviewDateTime(LocalDateTime interviewDateTime) {
		this.interviewDateTime = interviewDateTime;
	}


	public String getAttendees() {
		return attendees;
	}

	public void setAttendees(String attendees) {
		this.attendees = attendees;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getScreenshotPath() {
		return screenshotPath;
	}

	public void setScreenshotPath(String screenshotPath) {
		this.screenshotPath = screenshotPath;
	}

	public ArtUserEntity getArtUser() {
		return ArtUser;
	}

	public void setArtUser(ArtUserEntity artUser) {
		ArtUser = artUser;
	}

	public LocalDateTime getScheduledAtDateTime() {
		return scheduledAtDateTime;
	}

	public void setScheduledAtDateTime(LocalDateTime scheduledAtDateTime) {
		this.scheduledAtDateTime = scheduledAtDateTime;
	}

	public String getUpdatedBy() {
		return updatedBy;
	}

	public void setUpdatedBy(String globalId) {
		this.updatedBy = globalId;
	}

	public LocalDateTime getUpdatedDateTime() {
		return updatedDateTime;
	}

	public void setUpdatedDateTime(LocalDateTime updatedDateTime) {
		this.updatedDateTime = updatedDateTime;
	}
	
    
}
