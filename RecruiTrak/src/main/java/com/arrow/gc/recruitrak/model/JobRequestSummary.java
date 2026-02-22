package com.arrow.gc.recruitrak.model;

import java.time.LocalDateTime;
import java.util.List;

public class JobRequestSummary {
	
	private Long requestId;
    private String jobTitle;
    private String jobGrade;
    private String status;
    private String submissionBy;
    private String departmentName;
    private String projectNames;
    private LocalDateTime submissionDate;
    private int candidatesApplied;
    private int interviewInProcess;
    private int candidatesOffered;
    private int jobRequestsInProcess;


    // Getters and Setters
    
    public Long getRequestId() {
		return requestId;
	}

	public void setRequestId(Long requestId) {
		this.requestId = requestId;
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

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getSubmissionBy() {
		return submissionBy;
	}

	public void setSubmissionBy(String submissionBy) {
		this.submissionBy = submissionBy;
	}

	public String getDepartmentName() {
		return departmentName;
	}

	public void setDepartmentName(String departmentName) {
		this.departmentName = departmentName;
	}

	public String getProjectNames() {
		return projectNames;
	}

	public void setProjectNames(String projectNames) {
		this.projectNames = projectNames;
	}

	public LocalDateTime getSubmissionDate() {
		return submissionDate;
	}

	public void setSubmissionDate(LocalDateTime submissionDate) {
		this.submissionDate = submissionDate;
	}

	public int getCandidatesApplied() {
        return candidatesApplied;
    }

    public void setCandidatesApplied(int candidatesApplied) {
        this.candidatesApplied = candidatesApplied;
    }

    public int getInterviewInProcess() {
        return interviewInProcess;
    }

    public void setInterviewInProcess(int interviewInProcess) {
        this.interviewInProcess = interviewInProcess;
    }

    public int getCandidatesOffered() {
        return candidatesOffered;
    }

    public void setCandidatesOffered(int candidatesOffered) {
        this.candidatesOffered = candidatesOffered;
    }

    public int getJobRequestsInProcess() {
        return jobRequestsInProcess;
    }

    public void setJobRequestsInProcess(int jobRequestsInProcess) {
        this.jobRequestsInProcess = jobRequestsInProcess;
    }
}
