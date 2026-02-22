package com.arrow.gc.recruitrak.controller;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.arrow.gc.recruitrak.constants.Constants;
import com.arrow.gc.recruitrak.constants.RequestEndpoints;
import com.arrow.gc.recruitrak.entity.ArtUserRoleEntity;
import com.arrow.gc.recruitrak.model.Feedback;
import com.arrow.gc.recruitrak.response.Response;
import com.arrow.gc.recruitrak.service.ArtUserRoleService;
import com.arrow.gc.recruitrak.service.FeedbackService;
import com.arrow.gc.recruitrak.service.ScheduleInterviewService;
import com.arrow.gc.recruitrak.util.SessionManager;

@RestController
public class FeedbackController {
	private static final Logger logger = LoggerFactory.getLogger(FeedbackController.class);

	@Autowired

	private FeedbackService feedbackService;

	@Autowired
	private ArtUserRoleService artUserRoleService;
	
	@Autowired
	private ScheduleInterviewService scheduleInterviewService;
	

	@PostMapping(value= RequestEndpoints.SUBMIT_FEEDBACK, consumes = "multipart/form-data", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Response> submitFeedback(
			@RequestPart List<Feedback> feedbackList,
			@RequestPart(required = true) MultipartFile screenshot, 
			@PathVariable Long interviewId, 
			@RequestHeader("Authorization") String token) {

		Response response = new Response();
		try {
			String globalId = SessionManager.getUserByToken(token);
			if (globalId == null) {
				response.setStatus(Constants.FAILURE);
				response.setMessage("Unauthorized access. Please check your credentials.");
				return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
			}

			List<ArtUserRoleEntity> userRoles = artUserRoleService.getRolesByGlobalId(globalId);
			boolean isPanel = userRoles.stream().anyMatch(role -> "Panel".equalsIgnoreCase(role.getRoleName()));

			if (isPanel) {
				for (Feedback feedback : feedbackList) {
					feedbackService.saveFeedback(feedback, globalId, interviewId); // Pass the feedback object to the
																					// service

				}
				
				scheduleInterviewService.saveScreenshot(screenshot,interviewId);

				response.setStatus(Constants.SUCCESS);
				response.setMessage("Feedback submitted successfully.");
				return ResponseEntity.ok(response);
			} else {
				response.setStatus(Constants.FAILURE);
				response.setMessage("You are not authorized to view this page");
				return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
			}

		} catch (Exception ex) {
			logger.error("Exception in submitFeedback", ex);
			response.setStatus(Constants.FAILURE);
			response.setMessage("An unexpected error occurred while saving the Feedback. Please try again.");
			return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
		}

	}

	@GetMapping("/getFeedback/{interviewId}")
	public ResponseEntity<Response> getFeedbackByInterviewId(@PathVariable Long interviewId,
			@RequestHeader("Authorization") String token) {

		Response response = new Response();
		try {
			// Validate the token and get the globalId

			String globalId = SessionManager.getUserByToken(token);
			if (globalId == null) {
				response.setStatus(Constants.FAILURE);
				response.setMessage("Unauthorized access. Please check your credentials.");
				return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
			}

			// Fetch feedback for the given candidate ID

			List<Map<String, Object>> feedbackList = feedbackService.getFeedbackByInterviewId(interviewId);

			if (feedbackList.isEmpty()) {
				response.setStatus(Constants.FAILURE);
				response.setMessage("No feedback found for the given candidate ID.");
				return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
			}

			response.setStatus(Constants.SUCCESS);
			response.setMessage("Feedback fetched successfully.");
			response.setData(feedbackList);
			return ResponseEntity.ok(response);

		} catch (Exception ex) {
			logger.error("Exception in getFeedbackByInterviewId", ex);
			response.setStatus(Constants.FAILURE);
			response.setMessage("An unexpected error occurred while fetching the feedback. Please try again.");
			return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

}
