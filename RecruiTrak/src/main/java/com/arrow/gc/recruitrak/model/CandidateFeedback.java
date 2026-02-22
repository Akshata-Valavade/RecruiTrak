package com.arrow.gc.recruitrak.model;

import java.util.List;


public class CandidateFeedback {
    private Long candidateId;
    private String candidateName;
    private String interviewStatus;
    private String reasonOfRejection;
    private List<RoundFeedback> roundFeedbacks;

    public CandidateFeedback(Long candidateId, String candidateName, String interviewStatus, String reasonOfRejection, List<RoundFeedback> roundFeedbacks) {
        this.candidateId = candidateId;
        this.candidateName = candidateName;
        this.interviewStatus = interviewStatus;
        this.reasonOfRejection = reasonOfRejection;
        this.roundFeedbacks = roundFeedbacks;
    }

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

	public String getInterviewStatus() {
		return interviewStatus;
	}

	public void setInterviewStatus(String interviewStatus) {
		this.interviewStatus = interviewStatus;
	}
	
	

	public String getReasonOfRejection() {
		return reasonOfRejection;
	}

	public void setReasonOfRejection(String reasonOfRejection) {
		this.reasonOfRejection = reasonOfRejection;
	}

	public List<RoundFeedback> getRoundFeedbacks() {
		return roundFeedbacks;
	}

	public void setRoundFeedbacks(List<RoundFeedback> roundFeedbacks) {
		this.roundFeedbacks = roundFeedbacks;
	}

    

}
