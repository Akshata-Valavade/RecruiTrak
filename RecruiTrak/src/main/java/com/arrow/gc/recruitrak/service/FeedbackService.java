package com.arrow.gc.recruitrak.service;

import java.util.List;
import java.util.Map;

import com.arrow.gc.recruitrak.model.Feedback;

public interface FeedbackService {

	void saveFeedback(Feedback feedback, String globalId, Long interviewId);

	List<Map<String, Object>> getFeedbackByInterviewId(Long interviewId);
	
	

}
