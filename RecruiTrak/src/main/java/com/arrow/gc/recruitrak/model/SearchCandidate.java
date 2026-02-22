package com.arrow.gc.recruitrak.model;

import java.time.LocalDateTime;

public class SearchCandidate {

	private Long candidateId;
	private String candidateName;
	private String candidateEmailId;
	private Long experience;
	private String skills;
	private LocalDateTime uploadedDate;
	private String interviewStatus;

	// Default constructor (required by Hibernate)
	public SearchCandidate() {
	}

	// Constructor matching the JPQL query

	public SearchCandidate(Long candidateId, String candidateName, String candidateEmailId, Long experience,
			String skills, LocalDateTime uploadedDate, String interviewStatus) {
		this.candidateId = candidateId;
		this.candidateName = candidateName;
		this.candidateEmailId = candidateEmailId;
		this.experience = experience;
		this.skills = skills;
		this.uploadedDate = uploadedDate;
		this.interviewStatus = interviewStatus;
	}

	// Getters and Setters

	public Long getCandidateId() {
		return candidateId;
	}

	public void setCandidateId(Long candidateId) {
		this.candidateId = candidateId;
	}

	public String getCandidateName() {
		return candidateName;
	}

	public void setCandidateName(String candidateName) {
		this.candidateName = candidateName;
	}

	public String getCandidateEmailId() {
		return candidateEmailId;
	}

	public void setCandidateEmailId(String candidateEmailId) {
		this.candidateEmailId = candidateEmailId;
	}

	public Long getExperience() {
		return experience;
	}

	public void setExperience(Long experience) {
		this.experience = experience;
	}

	public String getSkills() {
		return skills;
	}

	public void setSkills(String skills) {
		this.skills = skills;
	}

	public LocalDateTime getUploadedDate() {
		return uploadedDate;
	}

	public void setUploadedDate(LocalDateTime uploadedDate) {
		this.uploadedDate = uploadedDate;
	}

	public String getInterviewStatus() {
		return interviewStatus;
	}

	public void setInterviewStatus(String interviewStatus) {
		this.interviewStatus = interviewStatus;
	}
}
