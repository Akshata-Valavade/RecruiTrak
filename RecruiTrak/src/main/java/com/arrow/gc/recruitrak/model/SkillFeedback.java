package com.arrow.gc.recruitrak.model;

public class SkillFeedback {
	
	private String skillName;
    private Integer skillRating;

    public SkillFeedback(String skillName, Integer skillRating) {
        this.skillName = skillName;
        this.skillRating = skillRating;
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

}
