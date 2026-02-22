package com.arrow.gc.recruitrak.model;

import java.time.LocalDateTime;

public class Interview {
	
	 private Long interviewId;
	 private Long candidateId;
	 private Long requestId; 
	 private String roundType;
	 private LocalDateTime interviewDateTime;
	 private String attendees;
	 private String title;
	 private String status;
	 private String scheduledBy;
	 private LocalDateTime scheduledAtDateTime;
	public Long getInterviewId() {
		return interviewId;
	}
	public void setInterviewId(Long interviewId) {
		this.interviewId = interviewId;
	}
	public Long getCandidateId() {
		return candidateId;
	}
	public void setCandidateId(Long candidateId) {
		this.candidateId = candidateId;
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
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public String getScheduledBy() {
		return scheduledBy;
	}
	public void setScheduledBy(String scheduledBy) {
		this.scheduledBy = scheduledBy;
	}
	public LocalDateTime getScheduledAtDateTime() {
		return scheduledAtDateTime;
	}
	public void setScheduledAtDateTime(LocalDateTime scheduledAtDateTime) {
		this.scheduledAtDateTime = scheduledAtDateTime;
	}

}
