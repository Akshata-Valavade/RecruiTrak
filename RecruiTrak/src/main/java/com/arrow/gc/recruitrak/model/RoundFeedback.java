package com.arrow.gc.recruitrak.model;

import java.util.List;
import java.util.stream.Collectors;

import com.arrow.gc.recruitrak.entity.FeedbackEntity;

public class RoundFeedback {
	
	private String roundType;
    private List<SkillFeedback> skillFeedbacks;

    public RoundFeedback(String roundType, List<FeedbackEntity> feedbacks) {
        this.roundType = roundType;
        this.skillFeedbacks = feedbacks.stream()
            .map(feedback -> new SkillFeedback(feedback.getSkillName(), feedback.getSkillRating()))
            .collect(Collectors.toList());
    }

    
	public String getRoundType() {
        return roundType;
    }

    public void setRoundType(String roundType) {
        this.roundType = roundType;
    }

    public List<SkillFeedback> getSkillFeedbacks() {
        return skillFeedbacks;
    }

    public void setSkillFeedbacks(List<SkillFeedback> skillFeedbacks) {
        this.skillFeedbacks = skillFeedbacks;
    }

}
