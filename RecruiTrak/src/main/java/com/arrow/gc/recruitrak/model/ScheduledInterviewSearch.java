package com.arrow.gc.recruitrak.model;

import java.time.LocalDateTime;

public class ScheduledInterviewSearch {

	private LocalDateTime interviewDateTime;
	private String candidateName;
	private String scheduledBy;
	private Long id;
	private String roundType;
	private String attendees;
	private String status;

	public ScheduledInterviewSearch(LocalDateTime interviewDate, String candidateName,String scheduledBy, Long interviewId,
			String roundType, String attendees, String status) {
		super();
		this.interviewDateTime = interviewDate;
		this.scheduledBy = scheduledBy;
		this.candidateName = candidateName;
		this.id = interviewId;
		this.roundType = roundType;
		this.attendees = attendees;
		this.status = status;
	}

	public ScheduledInterviewSearch() {
		// TODO Auto-generated constructor stub
	}

	
	public LocalDateTime getInterviewDateTime() {
		return interviewDateTime;
	}

	public void setInterviewDateTime(LocalDateTime interviewDateTime) {
		this.interviewDateTime = interviewDateTime;
	}

	public String getCandidateName() {
		return candidateName;
	}

	public void setCandidateName(String candidateName) {
		this.candidateName = candidateName;
	}

	public String getScheduledBy() {
		return scheduledBy;
	}

	public void setScheduledBy(String scheduledBy) {
		this.scheduledBy = scheduledBy;
	}

	
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getRoundType() {
		return roundType;
	}

	public void setRoundType(String roundType) {
		this.roundType = roundType;
	}

	public String getAttendees() {
		return attendees;
	}

	public void setAttendees(String attendees) {
		this.attendees = attendees;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

}
