package com.arrow.gc.recruitrak.service.impl;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.arrow.gc.recruitrak.dao.ArtUserDao;
import com.arrow.gc.recruitrak.dao.FeedbackDao;
import com.arrow.gc.recruitrak.dao.ScheduleInterviewDao;
import com.arrow.gc.recruitrak.entity.ArtUserEntity;
import com.arrow.gc.recruitrak.entity.FeedbackEntity;
import com.arrow.gc.recruitrak.entity.ScheduleInterviewEntity;
import com.arrow.gc.recruitrak.model.Feedback;
import com.arrow.gc.recruitrak.service.ArtCandidateService;
import com.arrow.gc.recruitrak.service.FeedbackService;
import com.arrow.gc.recruitrak.service.ScheduleInterviewService;
import com.arrow.gc.recruitrak.util.DateTimeUtils;

@Service
public class FeedbackServiceImpl implements FeedbackService{
	
	private static final Logger logger = LoggerFactory.getLogger(FeedbackServiceImpl.class);
	
	@Autowired
    private ScheduleInterviewDao scheduleInterviewDao;

	
	@Autowired
	private  FeedbackDao feedbackDao;
	
	@Autowired
	private ArtUserDao artUserDao;
	
	@Autowired
	private  ArtCandidateService artCandidateService;
	
	@Autowired
	private  ScheduleInterviewService scheduleInterviewService;
	
	 @Autowired

	 private ModelMapper modelMapper; 

    public void saveFeedback(Feedback feedback, String globalId, Long interviewId) {
    // Convert Feedback to FeedbackEntity and save to the database
    
    Optional<ScheduleInterviewEntity> interview = scheduleInterviewDao.findById(interviewId);
            
    ScheduleInterviewEntity interviewEntity	= interview.get();
    LocalDateTime currentUtcDateTime = DateTimeUtils.getCurrentUtcDateTime();
    
//    note: change status of candidate interview status to interview

    FeedbackEntity feedbackEntity = new FeedbackEntity();
    feedbackEntity.setSkillName(feedback.getSkillName());
    feedbackEntity.setSkillRating(feedback.getSkillRating());
    feedbackEntity.setSkillComments(feedback.getSkillComments());
    feedbackEntity.setRecommendation(feedback.getRecommendation());
    feedbackEntity.setFeedbackBy(globalId);
    feedbackEntity.setFeedbackDate(currentUtcDateTime);
    feedbackEntity.setFeedbackUpdatedBy(globalId);
    feedbackEntity.setFeedbackUpdatedDateTime(currentUtcDateTime);
    feedbackEntity.setCandidateId(interviewEntity.getArtCandidate().getCandidateId());
    feedbackEntity.setRequestId(interviewEntity.getRequestId());
    feedbackEntity.setInterviewId(interviewEntity.getInterviewId());
    feedbackEntity.setRoundType(interviewEntity.getRoundType());
    feedbackEntity.setPanelMemberId(globalId);
    boolean updatedCandidateStatus = artCandidateService.updateStatus(interviewEntity.getArtCandidate().getCandidateId(), "Interview In-Process", globalId, null);
    boolean updatedInterviewStatus = scheduleInterviewService.updateStatus(interviewEntity.getInterviewId(), "Completed", globalId);
    
    if (updatedCandidateStatus) {
        logger.info("Candidate status updated to 'Interviewed'.");
    } else {
        logger.warn("Failed to update candidate status.");
    }
    
    if (updatedInterviewStatus) {
        logger.info("Interview status updated to 'Interviewed'.");
    } else {
        logger.warn("Failed to update Interview status.");
    }

    feedbackDao.save(feedbackEntity);
   }
    

    @Override

    public List<Map<String, Object>> getFeedbackByInterviewId(Long interviewId) {
        // Fetch feedback entities from the database

        List<FeedbackEntity> feedbackEntities = feedbackDao.findByInterviewId(interviewId);

        // Map FeedbackEntity to Feedback and include feedbackBy and feedbackDate

        List<Map<String, Object>> feedbackList = feedbackEntities.stream()
            .map(entity -> {
            	
            	Optional<ArtUserEntity> userOptional = artUserDao.findUserByGlobalId( entity.getFeedbackBy());
            	String feedbackBy = userOptional.map(user -> user.getFirstName() + " " + user.getLastName())
            			.orElse("Unknown User");
            	
                Map<String, Object> feedbackMap = new HashMap<>();
                feedbackMap.put("skillName", entity.getSkillName());
                feedbackMap.put("skillRating", entity.getSkillRating());
                feedbackMap.put("skillComments", entity.getSkillComments());
                feedbackMap.put("recommendation", entity.getRecommendation());
                feedbackMap.put("feedbackBy", feedbackBy); // Add feedbackBy
                feedbackMap.put("roundType", entity.getRoundType());
                feedbackMap.put("feedbackDate", entity.getFeedbackDate()); // Add feedbackDate

                return feedbackMap;
            })
            .toList();

        return feedbackList;
    }




}
