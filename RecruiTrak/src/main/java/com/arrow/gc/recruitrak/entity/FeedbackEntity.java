package com.arrow.gc.recruitrak.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "feedback")
public class FeedbackEntity {
	
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name="feedback_id")
    private Long feedbackId;

    @Column(name="panel_member_id")
    private String panelMemberId;
    
    @Column(name = "round_type")
    private String roundType;

    @Column(name="skill_name")
    private String skillName;

    @Column(name="skill_rating")
    private Integer skillRating;

    @Column(name="skill_comments")
    private String skillComments;
    
    @Column(name="recommendation")
    private String recommendation;

    @Column(name="feedback_by")
    private String feedbackBy;

    @Column(name="feedback_date")
    private LocalDateTime feedbackDate;

    @Column(name="feedback_updated_by")
    private String feedbackUpdatedBy;

    @Column(name="feedback_updated_date_time")
    private LocalDateTime feedbackUpdatedDateTime;

    @Column(name="request_id")
    private Long requestId;

    @Column(name="candidate_id")
    private Long candidateId;

    @Column(name="interview_id")
    private Long interviewId;

	public Long getFeedbackId() {
		return feedbackId;
	}

	public void setFeedbackId(Long feedbackId) {
		this.feedbackId = feedbackId;
	}

	public String getPanelMemberId() {
		return panelMemberId;
	}

	public void setPanelMemberId(String panelMemberId) {
		this.panelMemberId = panelMemberId;
	}
	
	

	public String getRoundType() {
		return roundType;
	}

	public void setRoundType(String roundType) {
		this.roundType = roundType;
	}

	public String getSkillName() {
		return skillName;
	}

	public void setSkillName(String skillName) {
		this.skillName = skillName;
	}

	public Integer getSkillRating() {
		return skillRating;
	}

	public void setSkillRating(Integer skillRating) {
		this.skillRating = skillRating;
	}

	public String getSkillComments() {
		return skillComments;
	}

	public void setSkillComments(String skillComments) {
		this.skillComments = skillComments;
	}

	public String getRecommendation() {
		return recommendation;
	}

	public void setRecommendation(String recommendation) {
		this.recommendation = recommendation;
	}

	public String getFeedbackBy() {
		return feedbackBy;
	}

	public void setFeedbackBy(String globalId) {
		this.feedbackBy = globalId;
	}

	public LocalDateTime getFeedbackDate() {
		return feedbackDate;
	}

	public void setFeedbackDate(LocalDateTime feedbackDate) {
		this.feedbackDate = feedbackDate;
	}

	public String getFeedbackUpdatedBy() {
		return feedbackUpdatedBy;
	}

	public void setFeedbackUpdatedBy(String feedbackUpdatedBy) {
		this.feedbackUpdatedBy = feedbackUpdatedBy;
	}

	public LocalDateTime getFeedbackUpdatedDateTime() {
		return feedbackUpdatedDateTime;
	}

	public void setFeedbackUpdatedDateTime(LocalDateTime feedbackUpdatedDateTime) {
		this.feedbackUpdatedDateTime = feedbackUpdatedDateTime;
	}

	public Long getRequestId() {
		return requestId;
	}

	public void setRequestId(Long requestId) {
		this.requestId = requestId;
	}

	public Long getCandidateId() {
		return candidateId;
	}

	public void setCandidateId(Long candidateId) {
		this.candidateId = candidateId;
	}

	public Long getInterviewId() {
		return interviewId;
	}

	public void setInterviewId(Long interviewId) {
		this.interviewId = interviewId;
	}
    

}
