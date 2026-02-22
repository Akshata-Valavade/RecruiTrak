package com.arrow.gc.recruitrak.model;

public class Feedback {
	
	private String skillName;

    private Integer skillRating;

    private String skillComments;
    
    private String recommendation;
    
    private String roundType;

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

	public String getRoundType() {
		return roundType;
	}

	public void setRoundType(String roundType) {
		this.roundType = roundType;
	}

}
