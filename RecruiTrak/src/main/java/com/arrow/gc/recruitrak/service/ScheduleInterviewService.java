package com.arrow.gc.recruitrak.service;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;

import com.arrow.gc.recruitrak.entity.ScheduleInterviewEntity;
import com.arrow.gc.recruitrak.model.Attachments;
import com.arrow.gc.recruitrak.model.Interview;
import com.arrow.gc.recruitrak.model.ScheduleInterview;
import com.arrow.gc.recruitrak.model.ScheduledInterviewSearch;
import com.arrow.gc.recruitrak.response.Response;

public interface ScheduleInterviewService {

	Response saveInterview(Long candidateId, ScheduleInterview scheduleInterview, String globalId);

	List<Map<String, Object>> getInterviewDetails(Long candidateId, String globalId);

	Response updateInterview(Long interviewId, ScheduleInterview scheduleInterview, String globalId);

	Map<String, Object> getAllScheduledInterviews(int pageSize, int pageNumber);

	Map<String, Object> getScheduledInterviews(String globalId, int pageSize, int pageNumber);
	
	public boolean updateStatus(Long interviewId, String status, String globalId);

	Map<String, Object> getScheduledInterviewsByRequestId(Long requestId, int pageSize, int pageNumber);

	Response getInterviewDetailsByRoundType(Long interviewId, String globalId, String roundType);

	Page<ScheduledInterviewSearch> searchScheduledInterviews(String query, int pageNumber, int pageSize);

	Page<ScheduledInterviewSearch> searchScheduledInterviewsForPanel(String globalId, String query, int pageNumber,
			int pageSize);

	List<Interview> getScheduledInterviewsByAttendee(String globalId);

	Interview getRecentInterviewsByAttendee(String globalId);

	void saveScreenshot(MultipartFile screenshot, Long interviewId);

	Attachments downloadScreenshot(Long interviewId) throws IOException ;

}
