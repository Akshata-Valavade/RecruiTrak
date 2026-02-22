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

@Table(name = "art_job_request")
public class ArtJobRequestEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "request_id")
    private Long requestId;
    

    @Column(name = "job_title")
    private String jobTitle;

    @Column(name = "job_grade")
    private String jobGrade;
    
    @Column(name = "job_location")
    private String jobLocation;
    
    @Column(name = "number_of_positions")
    private Integer numberOfPositions;

    
    @Column(name = "years_of_experience")
    private Integer yearsOfExperience;

    @Column(name = "job_description")
    private String jobDescription;
    

    @Column(name = "file_attachment_path")
    @JsonIgnore
    private String fileAttachmentPath;

    @Column(name = "status")
    private String status;
    
    @ManyToOne
    @JoinColumn(name = "requested_department_id", referencedColumnName = "department_id")
    private DepartmentEntity department;
    
    @Column(name = "requested_project_names")
    private String requestedProjectNames;
    
    @ManyToOne
    @JoinColumn(name = "submitted_by", referencedColumnName = "GLOBAL_ID")
    private ArtUserEntity ArtUser;

    @Column(name = "submission_date")
    private LocalDateTime submissionDate;

    @Column(name = "updated_by")
    private String updatedBy;

    @Column(name = "updated_date_time")
    private LocalDateTime updatedDateTime;
    
    // Getters and Setters

	public Long getRequestId() {
		return requestId;
	}

	public void setRequestId(Long requestId) {
		this.requestId = requestId;
	}

	public DepartmentEntity getDepartment() {
		return department;
	}

	public void setDepartment(DepartmentEntity department) {
		this.department = department;
	}

	public String getRequestedProjectNames() {
		return requestedProjectNames;
	}

	public void setRequestedProjectNames(String requestedProjectNames) {
		this.requestedProjectNames = requestedProjectNames;
	}

	public Integer getNumberOfPositions() {
		return numberOfPositions;
	}

	public void setNumberOfPositions(Integer numberOfPositions) {
		this.numberOfPositions = numberOfPositions;
	}

	public String getJobTitle() {
		return jobTitle;
	}

	public void setJobTitle(String jobTitle) {
		this.jobTitle = jobTitle;
	}

	public String getJobGrade() {
		return jobGrade;
	}

	public void setJobGrade(String jobGrade) {
		this.jobGrade = jobGrade;
	}

	public String getJobLocation() {
		return jobLocation;
	}

	public void setJobLocation(String jobLocation) {
		this.jobLocation = jobLocation;
	}

	public Integer getNumberOfPositons() {
		return numberOfPositions;
	}

	public void setNumberOfPositons(Integer numberOfPositions) {
		this.numberOfPositions = numberOfPositions;
	}

	public Integer getYearsOfExperience() {
		return yearsOfExperience;
	}

	public void setYearsOfExperience(Integer yearsOfExperience) {
		this.yearsOfExperience = yearsOfExperience;
	}

	public String getJobDescription() {
		return jobDescription;
	}

	public void setJobDescription(String jobDescription) {
		this.jobDescription = jobDescription;
	}

	public String getFileAttachmentPath() {
		return fileAttachmentPath;
	}

	public void setFileAttachmentPath(String fileAttachmentPath) {
		this.fileAttachmentPath = fileAttachmentPath;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public ArtUserEntity getArtUser() {
		return ArtUser;
	}

	public void setArtUser(ArtUserEntity artUser) {
		ArtUser = artUser;
	}

	public LocalDateTime getSubmissionDate() {
		return submissionDate;
	}

	public void setSubmissionDate(LocalDateTime submissionDate) {
		this.submissionDate = submissionDate;
	}

	public String getUpdatedBy() {
		return updatedBy;
	}

	public void setUpdatedBy(String updatedBy) {
		this.updatedBy = updatedBy;
	}

	public LocalDateTime getUpdatedDateTime() {
		return updatedDateTime;
	}

	public void setUpdatedDateTime(LocalDateTime updatedDateTime) {
		this.updatedDateTime = updatedDateTime;
	}

	
}
