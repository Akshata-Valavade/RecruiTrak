package com.arrow.gc.recruitrak.service.impl;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.arrow.gc.recruitrak.constants.Constants;
import com.arrow.gc.recruitrak.dao.ArtCandidateDao;
import com.arrow.gc.recruitrak.dao.ArtJobRequestDao;
import com.arrow.gc.recruitrak.dao.ArtUserDao;
import com.arrow.gc.recruitrak.dao.ArtUserRoleDao;
import com.arrow.gc.recruitrak.dao.ScheduleInterviewDao;
import com.arrow.gc.recruitrak.entity.ArtCandidateEntity;
import com.arrow.gc.recruitrak.entity.ArtJobRequestEntity;
import com.arrow.gc.recruitrak.entity.ArtUserEntity;
import com.arrow.gc.recruitrak.entity.ArtUserRoleEntity;
import com.arrow.gc.recruitrak.entity.ScheduleInterviewEntity;
import com.arrow.gc.recruitrak.model.Attachments;
import com.arrow.gc.recruitrak.model.Interview;
import com.arrow.gc.recruitrak.model.JobRequestSummary;
import com.arrow.gc.recruitrak.model.ScheduleInterview;
import com.arrow.gc.recruitrak.model.ScheduledInterviewSearch;
import com.arrow.gc.recruitrak.response.Response;
import com.arrow.gc.recruitrak.service.ArtCandidateService;
import com.arrow.gc.recruitrak.service.ScheduleInterviewService;
import com.arrow.gc.recruitrak.util.DateTimeUtils;
import com.arrow.gc.recruitrak.util.EmailUtility;
import com.arrow.gc.recruitrak.util.PaginationUtils;

@Service
public class ScheduleInterviewServiceImpl implements ScheduleInterviewService {

	@Value("${screenshot.attachment.path}")
	private String screenshotAttachmentPath;

	private static final Logger logger = LoggerFactory.getLogger(ScheduleInterviewServiceImpl.class);

	private final ArtCandidateService artCandidateService;

	@Autowired

	private ScheduleInterviewDao scheduleInterviewDao;

	@Autowired

	private ArtCandidateDao artCandidateDao;

	@Autowired

	private ArtUserRoleDao artUserRoleDao;

	@Autowired

	private ArtJobRequestDao artJobRequestDao;

	@Autowired

	private ArtUserDao artUserDao;

	public ScheduleInterviewServiceImpl(ScheduleInterviewDao scheduleInterviewDao, ArtCandidateDao artCandidateDao,
			ArtUserDao artUserDao, ArtCandidateService artCandidateService, ArtUserRoleDao artUserRoleDao,
			ArtJobRequestDao artJobRequestDao) {
		this.scheduleInterviewDao = scheduleInterviewDao;
		this.artCandidateDao = artCandidateDao;
		this.artUserDao = artUserDao;
		this.artUserRoleDao = artUserRoleDao;
		this.artCandidateService = artCandidateService;
		this.artJobRequestDao = artJobRequestDao;
	}

	@Autowired

	private EmailUtility emailUtility;

	@Override

	public Response saveInterview(Long candidateId, ScheduleInterview scheduleInterview, String globalId) {
		// Fetch candidate entity by candidateId

		ArtCandidateEntity candidateEntity = artCandidateDao.findById(candidateId)
				.orElseThrow(() -> new RuntimeException("Candidate not found with ID: " + candidateId));

		Long requestId = candidateEntity.getRequestId();

		ArtJobRequestEntity jobRequestEntity = artJobRequestDao.findById(requestId)
				.orElseThrow(() -> new RuntimeException("Job request not found with ID: " + requestId));

		String jobRole = jobRequestEntity.getJobTitle();

		// Check if the candidate's interview status is "Shortlisted"
//    if (!"Shortlisted".equalsIgnoreCase(candidateEntity.getInterviewStatus()) || !"Interviewed".equalsIgnoreCase(candidateEntity.getInterviewStatus())) {
//        logger.warn("Interview cannot be scheduled because the candidate's status is not 'Shortlisted'. Current status: {}", candidateEntity.getInterviewStatus());
//        return new Response("failure", "Interview cannot be scheduled. Candidate's status must be 'Shortlisted'.", null);
//    }

		// Fetch the user scheduling the interview

		ArtUserEntity artUserEntity = artUserDao.findByGlobalId(globalId);

		// Validate attendees' email IDs

		List<String> validEmailIds = new ArrayList<>();
		Map<String, String> invalidEmailNotifications = new HashMap<>();
		validateEmailIds(String.join(",", scheduleInterview.getPanelMembers()), validEmailIds,
				invalidEmailNotifications);

		// If there are invalid email IDs, return a partial success response

		if (!invalidEmailNotifications.isEmpty()) {
			logger.warn("Some users are not authorized as panel members: {}", invalidEmailNotifications);
			return new Response("partial_success", "Some users are not authorized as panel members.",
					invalidEmailNotifications);
		}

		// Parse the provided date and time from the frontend

		String dateTimeString = scheduleInterview.getDate() + "T" + scheduleInterview.getTime();
		LocalDateTime localDateTime = LocalDateTime.parse(dateTimeString);

		// Convert the local date and time to UTC

		ZonedDateTime zonedDateTime = localDateTime.atZone(ZoneId.systemDefault());
		LocalDateTime utcDateTime = zonedDateTime.withZoneSameInstant(ZoneId.of("UTC")).toLocalDateTime();

		// Map the model to the entity

		ScheduleInterviewEntity interviewEntity = new ScheduleInterviewEntity();
		ArtCandidateEntity candiate = artCandidateDao.findByCandidateId(candidateId);
		interviewEntity.setArtCandidate(candiate);
		interviewEntity.setRequestId(requestId);
		interviewEntity.setRoundType(scheduleInterview.getRoundType());
		;
		interviewEntity.setTitle(scheduleInterview.getTitle());
		interviewEntity.setDescription(scheduleInterview.getDescription());
		interviewEntity.setInterviewDateTime(utcDateTime);
		interviewEntity.setAttendees(String.join(",", validEmailIds));
		interviewEntity.setStatus("Scheduled");
		ArtUserEntity artUser = artUserDao.findByGlobalId(globalId);
		interviewEntity.setArtUser(artUser);
		interviewEntity.setScheduledAtDateTime(DateTimeUtils.getCurrentUtcDateTime());
		interviewEntity.setUpdatedBy(globalId);
		interviewEntity.setUpdatedDateTime(DateTimeUtils.getCurrentUtcDateTime());

		// Save the entity to the database

		ScheduleInterviewEntity savedEntity = scheduleInterviewDao.save(interviewEntity);

		// Prepare email content

		String subject = scheduleInterview.getTitle();
//		String htmlBody = "<html><body>" + "<h1 style='color: #333;'>" + scheduleInterview.getTitle() + "</h1>"
//				+ "<p style='font-size: 16px; color: #555;'>" + scheduleInterview.getDescription() + "</p>"
//				+ "<p style='font-size: 14px; color: #777;'>Thank you,<br>Recruitment Team</p>" + "</body></html>";

		// Fetch the sender's email address

//		String senderEmail = artUserEntity.getEmailId();

		String senderEmail = "Akshata.Valavade@arrow.com";

		LocalDateTime localTime = DateTimeUtils.convertToLocalTime(utcDateTime);

		// Send email to attendees

		boolean isSent = false;
		try {
			isSent = emailUtility.sendHtmlEmail(senderEmail, validEmailIds, subject, requestId, jobRole,
					scheduleInterview.getDescription(), localTime, // Start time
					localTime.plusMinutes(30) // End time (30 minutes after start time)
			);
		} catch (Exception e) {
			logger.error("Failed to send email: {}", e.getMessage());
		}

		// Prepare the response message

		String emailStatusMessage = isSent ? "Email sent successfully to all recipients." : "Failed to send email.";

		// Update the candidate's status

		Optional<ArtCandidateEntity> candidateOptional = artCandidateDao.findById(candidateId);

		if (candidateOptional.isPresent()) {
			ArtCandidateEntity candidate = candidateOptional.get();
			String interviewStatus = candidate.getInterviewStatus();
			if (!"Interview In-Process".equals(interviewStatus)) {
				boolean updatedStatus = artCandidateService.updateStatus(candidateId, "Scheduled", globalId, null);
				if (updatedStatus) {
					logger.info("Candidate status updated to 'Scheduled'.");
				} else {
					logger.warn("Failed to update candidate status to 'Scheduled'.");
				}
			} else {
				logger.info("Candidate interview status is already 'Interview In-Process'. No update needed.");
			}
		} else {
			logger.warn("Candidate not found for candidateId: " + candidateId);
		}

		// Return the response

		return new Response("success", "Interview scheduled successfully. " + emailStatusMessage, savedEntity);
	}

	@Override

	public Response getInterviewDetailsByRoundType(Long interviewId, String globalId, String roundType) {
		// Fetch candidate entity by candidateId

		ArtUserEntity userEntity = artUserDao.findByGlobalId(globalId);
		String emailId = userEntity.getEmailId();

		// Fetch interview details for the candidate

		ScheduleInterviewEntity interviewEntity = scheduleInterviewDao
				.findByInterviewIdAndRoundType(interviewId, roundType)
				.orElseThrow(() -> new RuntimeException("No interview scheduled for candidate with ID: " + interviewId
						+ " and round type " + roundType));

		// Construct the response dynamically

		LocalDateTime utcDateTime = DateTimeUtils.convertToLocalTime(interviewEntity.getInterviewDateTime());

		Map<String, Object> responseData = new HashMap<>();
		responseData.put("title", interviewEntity.getTitle());
		responseData.put("description", interviewEntity.getDescription());
		responseData.put("roundType", interviewEntity.getRoundType());
		responseData.put("interviewId", interviewEntity.getInterviewId());
		responseData.put("datetime", utcDateTime);
		responseData.put("attendees", List.of(interviewEntity.getAttendees().split(",")));
		responseData.put("status", interviewEntity.getStatus());
		responseData.put("scheduledBy", interviewEntity.getArtUser().getFirstName());
		responseData.put("scheduledAt", interviewEntity.getScheduledAtDateTime().toString());
		responseData.put("updatedBy", interviewEntity.getUpdatedBy());
		responseData.put("updatedAt", interviewEntity.getUpdatedDateTime().toString());

		// Return the response

//    List<String> attendees = List.of(interviewEntity.getAttendees().split(","));
//  
//    boolean isPresent = attendees.stream().anyMatch(attendee -> attendee.equals(emailId));
//    
//    
//    
//    if(isPresent || (globalId.equalsIgnoreCase(interviewEntity.getScheduledBy())) || (globalId.equalsIgnoreCase(interviewEntity.getScheduledBy()) )) {
//    	return new Response("success", "Interview details fetched successfully.", responseData);
//    }
//    else {
//    	return new Response("Failure", "You are not authorized to view this page");
//    }
		return new Response("success", "Interview details fetched successfully.", responseData);

	}

	public List<Map<String, Object>> getInterviewDetails(Long candidateId, String globalId) {
		// Fetch candidate entity by candidateId

		ArtCandidateEntity candidateEntity = artCandidateDao.findById(candidateId)
				.orElseThrow(() -> new RuntimeException("Candidate not found with ID: " + candidateId));

		ArtUserEntity userEntity = artUserDao.findByGlobalId(globalId);
		String emailId = userEntity.getEmailId();

		// Fetch interview details for the candidate

		List<ScheduleInterviewEntity> interviewEntities = scheduleInterviewDao
				.findByCandidateIdOrderByInterviewId(candidateId);
		;

		// Construct the response dynamically

		List<Map<String, Object>> interviewList = interviewEntities.stream().map(interviewEntity -> {
			LocalDateTime utcDateTime = DateTimeUtils.convertToLocalTime(interviewEntity.getInterviewDateTime());
			Map<String, Object> responseData = new HashMap<>();
			responseData.put("title", interviewEntity.getTitle());
			responseData.put("description", interviewEntity.getDescription());
			responseData.put("roundType", interviewEntity.getRoundType());
			responseData.put("interviewId", interviewEntity.getInterviewId());
			responseData.put("datetime", utcDateTime);
			responseData.put("attendees", List.of(interviewEntity.getAttendees().split(",")));
			responseData.put("status", interviewEntity.getStatus());
			responseData.put("scheduledBy", interviewEntity.getArtUser().getFirstName());
			responseData.put("scheduledAt", DateTimeUtils.convertToLocalTime(interviewEntity.getScheduledAtDateTime()));
			responseData.put("updatedBy", interviewEntity.getUpdatedBy());
			responseData.put("updatedAt", DateTimeUtils.convertToLocalTime(interviewEntity.getUpdatedDateTime()));

			return responseData;

		}).toList();
		return interviewList;

	}

	@Override

	public Response updateInterview(Long interviewId, ScheduleInterview scheduleInterview, String globalId) {
		// Fetch the existing interview entity by candidateId

		Optional<ScheduleInterviewEntity> interview = scheduleInterviewDao.findById(interviewId);

		
		// Fetch the user scheduling the update

		ArtUserEntity artUserEntity = artUserDao.findByGlobalId(globalId);

		// Validate attendees' email IDs

		List<String> validEmailIds = new ArrayList<>();
//		validEmailIds.add("Akshata.Valavade@arrow.com");
		Map<String, String> invalidEmailNotifications = new HashMap<>();
		validateEmailIds(String.join(",", scheduleInterview.getPanelMembers()), validEmailIds,
				invalidEmailNotifications);

		// If there are invalid email IDs, return a partial success response

		if (!invalidEmailNotifications.isEmpty()) {
			logger.warn("Some users are not authorized as panel members: {}", invalidEmailNotifications);
			return new Response("partial_success", "Some users are not authorized as panel members.",
					invalidEmailNotifications);
		}

		// Update fields only if they are provided in the ScheduleInterview model
		ScheduleInterviewEntity interviewEntity = interview.get();
		interviewEntity.setTitle(scheduleInterview.getTitle());
		interviewEntity.setDescription(scheduleInterview.getDescription());
		interviewEntity.setRoundType(scheduleInterview.getRoundType());
		
		Long requestId = interviewEntity.getRequestId();

		ArtJobRequestEntity jobRequestEntity = artJobRequestDao.findById(requestId)
				.orElseThrow(() -> new RuntimeException("Job request not found with ID: " + requestId));

		String jobRole = jobRequestEntity.getJobTitle();


		// Parse and update the interview date and time

		String dateTimeString = scheduleInterview.getDate() + "T" + scheduleInterview.getTime();
		LocalDateTime localDateTime = LocalDateTime.parse(dateTimeString);
		ZonedDateTime zonedDateTime = localDateTime.atZone(ZoneId.systemDefault());
		LocalDateTime utcDateTime = zonedDateTime.withZoneSameInstant(ZoneId.of("UTC")).toLocalDateTime();
		interviewEntity.setInterviewDateTime(utcDateTime);

		// Update attendees

		interviewEntity.setAttendees(String.join(",", validEmailIds));

		// Update metadata

		interviewEntity.setUpdatedBy(globalId);
		interviewEntity.setUpdatedDateTime(DateTimeUtils.getCurrentUtcDateTime());

		// Prepare email content

		String subject = scheduleInterview.getTitle();
//		String htmlBody = "<html><body>" + "<h1 style='color: #333;'>" + scheduleInterview.getTitle() + "</h1>"
//				+ "<p style='font-size: 16px; color: #555;'>" + scheduleInterview.getDescription() + "</p>"
//				+ "<p style='font-size: 14px; color: #777;'>Thank you,<br>Recruitment Team</p>" + "</body></html>";

		// Fetch the sender's email address

//		String senderEmail = artUserEntity.getEmailId();

		String senderEmail = "Akshata.Valavade@arrow.com";

		LocalDateTime localTime = DateTimeUtils.convertToLocalTime(utcDateTime);

		// Send email to attendees

		boolean isSent = false;
		try {
			isSent = emailUtility.sendHtmlEmail(senderEmail, validEmailIds, subject, requestId, jobRole, scheduleInterview.getDescription(), localTime, // Start time
					localTime.plusMinutes(30) // End time (30 minutes after start time)
			);
		} catch (Exception e) {
			logger.error("Failed to send email: {}", e.getMessage());
		}

		// Prepare the response message

		String emailStatusMessage = isSent ? "Email sent successfully to all recipients." : "Failed to send email.";

		// Save the updated entity to the database

		ScheduleInterviewEntity updatedEntity = scheduleInterviewDao.save(interviewEntity);

		// Prepare the response

		return new Response("success", "Interview details updated successfully. " + emailStatusMessage, updatedEntity);
	}

	private void validateEmailIds(String emailIds, List<String> validEmailIds,
			Map<String, String> invalidEmailNotifications) {
		// Split the comma-separated email IDs into a list

		List<String> emailIdList = List.of(emailIds.split(","));

		// Iterate through each email ID

		emailIdList.forEach(emailId -> {
			String trimmedEmailId = emailId.trim();

			// Validate email format (optional, but recommended)
			if (!isValidEmailFormat(trimmedEmailId)) {
				invalidEmailNotifications.put(trimmedEmailId, "Invalid email format.");
				return;
			}

			// Check if the user exists in the system

			Optional<ArtUserEntity> user = artUserDao.findByEmailId(trimmedEmailId);
			if (user.isPresent()) {
				// Fetch roles from ArtUserRoleEntity

				List<ArtUserRoleEntity> userRoles = artUserRoleDao.findByArtUser_GlobalId(user.get().getGlobalId());
				boolean isPanel = userRoles.stream().anyMatch(role -> "panel".equalsIgnoreCase(role.getRoleName()));
				if (isPanel) {
					validEmailIds.add(trimmedEmailId);
				} else {
					invalidEmailNotifications.put(trimmedEmailId, "User does not have the 'panel' role.");
				}
			} else {
				invalidEmailNotifications.put(trimmedEmailId, "User not found in the system.");
			}
		});
	}

	private boolean isValidEmailFormat(String email) {
		String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";
		return email.matches(emailRegex);
	}

	@Override

	public Map<String, Object> getAllScheduledInterviews(int pageSize, int pageNumber) {
		try {
			Pageable pageable = PaginationUtils.createPageable(pageSize, pageNumber, "interviewDateTime");
			Page<ScheduleInterviewEntity> page = scheduleInterviewDao.findAll(pageable);
			
			// Transform the content of the page into a List<Map<String, Object>>
			List<Map<String, Object>> interviews = page.getContent().stream().map(interview -> {
				Map<String, Object> interviewMap = new HashMap<>();

				interviewMap.put("id", interview.getInterviewId());
				interviewMap.put("interviewDateTime", interview.getInterviewDateTime());
				interviewMap.put("candidateName", interview.getArtCandidate().getCandidateName());
				interviewMap.put("candidateId", interview.getArtCandidate().getCandidateId());
				interviewMap.put("status", interview.getStatus());
				interviewMap.put("roundType", interview.getRoundType());
				interviewMap.put("scheduledBy", interview.getArtUser().getFirstName());
				interviewMap.put("attendees", interview.getAttendees());

				// Add other fields as needed

				return interviewMap;
			}).collect(Collectors.toList());

			// Prepare the response with pagination metadata

			Map<String, Object> response = new HashMap<>();
			response.put("content", interviews);
			response.put("currentPage", page.getNumber());
			response.put("pageSize", page.getSize());
			response.put("totalElements", page.getTotalElements());
			response.put("totalPages", page.getTotalPages());
			response.put("isLast", page.isLast());

			return response;
		} catch (Exception ex) {
			logger.error("Exception in getScheduledInterviewsByRequestId: {}", ex.getMessage(), ex);
			throw new RuntimeException("Error fetching scheduled interviews by requestId", ex);
		}
	}

	@Override

	@Transactional(readOnly = true)
	public Map<String, Object> getScheduledInterviews(String globalId, int pageSize, int pageNumber) {
		
		try {
			Pageable paging = PaginationUtils.createPageable(pageSize, pageNumber, "interviewDateTime");
			logger.debug("Fetching job requests for globalId: '{}', page: {}, size: {}", globalId, pageNumber,
					pageSize);
			ArtUserEntity attendees = artUserDao.findByGlobalId(globalId);
			String emailId = attendees.getEmailId();
			logger.info(emailId);
			
			Page<ScheduleInterviewEntity> page = scheduleInterviewDao.findByAttendeesContaining(emailId, paging);
			
			if (page == null || page.isEmpty()) {
				logger.warn("No schedule found for emailId: '{}'", emailId);
			} else {
				logger.debug("Found {} schedule for emailId: '{}'", page.getSize(), emailId);
			}

			// Transform the content of the page into a List<Map<String, Object>>
			List<Map<String, Object>> interviews = page.getContent().stream().map(interview -> {
				Map<String, Object> interviewMap = new HashMap<>();

				interviewMap.put("id", interview.getInterviewId());
				interviewMap.put("interviewDateTime", interview.getInterviewDateTime());
				interviewMap.put("candidateName", interview.getArtCandidate().getCandidateName());
				interviewMap.put("candidateId", interview.getArtCandidate().getCandidateId());
				interviewMap.put("status", interview.getStatus());
				interviewMap.put("roundType", interview.getRoundType());
				interviewMap.put("scheduledBy", interview.getArtUser().getFirstName());
				interviewMap.put("attendees", interview.getAttendees());

				// Add other fields as needed

				return interviewMap;
			}).collect(Collectors.toList());

			// Prepare the response with pagination metadata

			Map<String, Object> response = new HashMap<>();
			response.put("content", interviews);
			response.put("currentPage", page.getNumber());
			response.put("pageSize", page.getSize());
			response.put("totalElements", page.getTotalElements());
			response.put("totalPages", page.getTotalPages());
			response.put("isLast", page.isLast());

			return response;
		} catch (Exception ex) {
			logger.error("Exception in getScheduledInterviews: {}", ex.getMessage(), ex);
			throw new RuntimeException("Error fetching schedule by email Id", ex);
		}	
		
	}

	@Override

	public boolean updateStatus(Long interviewId, String status, String globalId) {
		Optional<ScheduleInterviewEntity> interviewOptional = scheduleInterviewDao.findById(interviewId);

		ScheduleInterviewEntity interview = interviewOptional.get();

//    if (interviewOptional.isPresent()) {
//    	ScheduleInterviewEntity interview = interviewOptional.get();
//        
//        if("Completed".equals(status)) {
		interview.setStatus(status);
		interview.setUpdatedBy(globalId);
		interview.setUpdatedDateTime(DateTimeUtils.getCurrentUtcDateTime());
		scheduleInterviewDao.save(interview);
		return true;
//        
//       }
//    
//    }
//    
//    return false;
	}

	@Override

	@Transactional(readOnly = true)
	public Map<String, Object> getScheduledInterviewsByRequestId(Long requestId, int pageSize, int pageNumber) {
		try {
			Pageable pageable = PaginationUtils.createPageable(pageSize, pageNumber, "interviewDateTime");
			Page<ScheduleInterviewEntity> page = scheduleInterviewDao.findLatestInterviewsByRequestId(requestId,
					pageable);

			// Transform the content of the page into a List<Map<String, Object>>
			List<Map<String, Object>> interviews = page.getContent().stream().map(interview -> {
				Map<String, Object> interviewMap = new HashMap<>();

				interviewMap.put("id", interview.getInterviewId());
				interviewMap.put("interviewDateTime", interview.getInterviewDateTime());
				interviewMap.put("candidateName", interview.getArtCandidate().getCandidateName());
				interviewMap.put("candidateId", interview.getArtCandidate().getCandidateId());
				interviewMap.put("status", interview.getStatus());
				interviewMap.put("roundType", interview.getRoundType());
				interviewMap.put("scheduledBy", interview.getArtUser().getFirstName());
				interviewMap.put("attendees", interview.getAttendees());

				// Add other fields as needed

				return interviewMap;
			}).collect(Collectors.toList());

			// Prepare the response with pagination metadata

			Map<String, Object> response = new HashMap<>();
			response.put("content", interviews);
			response.put("currentPage", page.getNumber());
			response.put("pageSize", page.getSize());
			response.put("totalElements", page.getTotalElements());
			response.put("totalPages", page.getTotalPages());
			response.put("isLast", page.isLast());

			return response;
		} catch (Exception ex) {
			logger.error("Exception in getScheduledInterviewsByRequestId: {}", ex.getMessage(), ex);
			throw new RuntimeException("Error fetching scheduled interviews by requestId", ex);
		}
	}

	@Override

	public Page<ScheduledInterviewSearch> searchScheduledInterviews(String query, int pageNumber, int pageSize) {
		Pageable pageable = PaginationUtils.createPageable(pageSize, pageNumber, "interviewDateTime");
		
		Page<ScheduleInterviewEntity> interviewSearch = scheduleInterviewDao.searchInterviews(query, pageable);
		
		
		Page<ScheduledInterviewSearch> summariesPage = interviewSearch.map(interview -> {

			ScheduledInterviewSearch summary = new ScheduledInterviewSearch();
			summary.setId(interview.getInterviewId());
			summary.setCandidateName(interview.getArtCandidate().getCandidateName());
			summary.setRoundType(interview.getRoundType());
			summary.setInterviewDateTime(interview.getInterviewDateTime());
			summary.setScheduledBy(interview.getArtUser().getFirstName());
			summary.setAttendees(interview.getAttendees());
			summary.setStatus(interview.getStatus());

			return summary;
		});

		return summariesPage;
	}

	@Override

	public Page<ScheduledInterviewSearch> searchScheduledInterviewsForPanel(String globalId, String query,
			int pageNumber, int pageSize) {

		ArtUserEntity attendees = artUserDao.findByGlobalId(globalId);
		String emailId = attendees.getEmailId();

		Pageable pageable = PaginationUtils.createPageable(pageSize, pageNumber, "interviewDateTime");
		
		Page<ScheduleInterviewEntity> interviewSearch = scheduleInterviewDao.searchInterviewsForPanel(emailId, query, pageable);
		
		Page<ScheduledInterviewSearch> summariesPage = interviewSearch.map(interview -> {

			ScheduledInterviewSearch summary = new ScheduledInterviewSearch();
			summary.setId(interview.getInterviewId());
			summary.setCandidateName(interview.getArtCandidate().getCandidateName());
			summary.setRoundType(interview.getRoundType());
			summary.setInterviewDateTime(interview.getInterviewDateTime());
			summary.setScheduledBy(interview.getArtUser().getFirstName());
			summary.setAttendees(interview.getAttendees());
			summary.setStatus(interview.getStatus());

			return summary;
		});

		return summariesPage;
	}

	@Override
	public List<Interview> getScheduledInterviewsByAttendee(String globalId) {

		String attendee = artUserDao.findEmailIdByGlobalId(globalId);
		List<ScheduleInterviewEntity> entities = scheduleInterviewDao.findByStatusAndAttendee("Scheduled", attendee);

		// Map entities to DTOs

		return entities.stream().map(this::convertToDTO).collect(Collectors.toList());
	}

	@Override
	public Interview getRecentInterviewsByAttendee(String globalId) {

		String attendee = artUserDao.findEmailIdByGlobalId(globalId);
		ScheduleInterviewEntity entity = scheduleInterviewDao.findLatestCompletedInterviewByAttendee(attendee);
		// Map entities to DTOs
		return convertToDTO(entity);
	}

	private Interview convertToDTO(ScheduleInterviewEntity entity) {
		Interview dto = new Interview();
		dto.setInterviewId(entity.getInterviewId());
		dto.setCandidateId(entity.getArtCandidate().getCandidateId());
		dto.setRequestId(entity.getRequestId());
		dto.setRoundType(entity.getRoundType());
		dto.setInterviewDateTime(entity.getInterviewDateTime());
		dto.setAttendees(entity.getAttendees());
		dto.setTitle(entity.getTitle());
		dto.setStatus(entity.getStatus());
		dto.setScheduledBy(entity.getArtUser().getGlobalId());
		return dto;
	}

	@Override
	public void saveScreenshot(MultipartFile screenshot, Long interviewId) {
		logger.debug("Checking file format...");
		if (!isValidScreenshotFile(screenshot)) {
			String errorMsg = "Invalid file format. Only JPG, JPEG, PNG, and GIF files are allowed.";
			logger.error(errorMsg);
			throw new IllegalArgumentException(errorMsg);
		}

		try {
			ScheduleInterviewEntity entity = scheduleInterviewDao.findByInterviewId(interviewId);
			String fullFilePath = saveScreenshotFile(screenshot, interviewId);
			entity.setScreenshotPath(fullFilePath);
			scheduleInterviewDao.save(entity);
		} catch (Exception e) {
			logger.error("Error saving screenshot", e.getMessage(), e);
			throw new RuntimeException("Failed to save screenshot.", e);
		}

	}

	private boolean isValidScreenshotFile(MultipartFile screenshot) {
		String[] allowedExtensions = { "jpg", "jpeg", "png", "gif" };
		String fileName = screenshot.getOriginalFilename();
		logger.debug("File name: {}", fileName);
		if (fileName != null && fileName.contains(".")) {
			String fileExtension = fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
			logger.debug("File extension: {}", fileExtension);
			return Arrays.asList(allowedExtensions).contains(fileExtension);
		}
		return false;
	}

	private String saveScreenshotFile(MultipartFile screenshot, Long interviewId) {
		logger.info("Saving resume for candidate ID: {}", interviewId);

		String directory = screenshotAttachmentPath + File.separator + interviewId;
		String fileName = screenshot.getOriginalFilename();

		try {
			Path dirPath = Paths.get(directory);
			if (!Files.exists(dirPath)) {
				Files.createDirectories(dirPath);
			}

			Path filePath = dirPath.resolve(fileName);
			screenshot.transferTo(filePath.toFile());
			return filePath.toString();
		} catch (IOException e) {
			throw new RuntimeException("Failed to store file", e);
		}
	}

	@Override

	public Attachments downloadScreenshot(Long interviewId) throws IOException {
		Optional<ScheduleInterviewEntity> optionalEntity = scheduleInterviewDao.findById(interviewId);
		Attachments attachments = new Attachments();

		if (optionalEntity.isPresent()) {
			ScheduleInterviewEntity scheduleInterviewEntity = optionalEntity.get();
			if (scheduleInterviewEntity.getScreenshotPath() != null) {
				File file = new File(scheduleInterviewEntity.getScreenshotPath());
				if (file.exists()) {
					try (InputStream inputStream = new FileInputStream(file)) {
						byte[] fileBytes = inputStream.readAllBytes();
						ByteArrayInputStream arrayInputStream = new ByteArrayInputStream(fileBytes);

						String mimeType = Files.probeContentType(file.toPath());
						attachments.setFileName(file.getName());
						attachments.setFileContent(arrayInputStream);
						attachments.setMimeType(mimeType);
					}
				} else {
					attachments.setFileName(Constants.FAILURE);
					attachments.setFileContent(null);
				}
			} else {
				attachments.setFileName(Constants.FAILURE);
				attachments.setFileContent(null);
			}
		} else {
			attachments.setFileName(Constants.FAILURE);
			attachments.setFileContent(null);
		}

		return attachments;
	}

}
