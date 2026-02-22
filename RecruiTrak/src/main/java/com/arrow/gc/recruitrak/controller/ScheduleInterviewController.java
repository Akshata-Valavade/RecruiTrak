
package com.arrow.gc.recruitrak.controller;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.InputStreamResource;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.arrow.gc.recruitrak.constants.Constants;
import com.arrow.gc.recruitrak.entity.ScheduleInterviewEntity;
import com.arrow.gc.recruitrak.model.Attachments;
import com.arrow.gc.recruitrak.model.Interview;
import com.arrow.gc.recruitrak.model.ScheduleInterview;
import com.arrow.gc.recruitrak.model.ScheduledInterviewSearch;
import com.arrow.gc.recruitrak.response.Response;
import com.arrow.gc.recruitrak.service.ArtUserRoleService;
import com.arrow.gc.recruitrak.service.ScheduleInterviewService;
import com.arrow.gc.recruitrak.util.SessionManager;

@RestController
public class ScheduleInterviewController {

	private static final Logger logger = LoggerFactory.getLogger(ScheduleInterviewController.class);

	private final ScheduleInterviewService scheduleInterviewService;

	private final ArtUserRoleService artUserRoleService;

	public ScheduleInterviewController(ScheduleInterviewService scheduleInterviewService,
			ArtUserRoleService artUserRoleService) {

		this.scheduleInterviewService = scheduleInterviewService;
		this.artUserRoleService = artUserRoleService;

	}

	@PostMapping("/schedule/{candidateId}")
	public ResponseEntity<Response> scheduleInterview(@PathVariable Long candidateId,
			@RequestBody ScheduleInterview scheduleInterview, @RequestHeader("Authorization") String token) {

		Response response = new Response();

		try {
			// Retrieve globalId from the token

			String globalId = SessionManager.getUserByToken(token);
			if (globalId == null) {
				return ResponseEntity.status(401)
						.body(new Response("error", "Unauthorized access. Please check your credentials."));
			}

			// Save the interview data with globalId

			List<String> roles = artUserRoleService.retrieveRolesByGlobalId(globalId);
			boolean isHR = roles.stream().anyMatch(role -> "HR".equalsIgnoreCase(role));

			if (isHR) {
				response = scheduleInterviewService.saveInterview(candidateId, scheduleInterview, globalId);
				return ResponseEntity.ok(response);
			} else {
				response.setStatus(Constants.FAILURE);
				response.setMessage("Access denied. You do not have permission to view job requests.");
				return new ResponseEntity<>(response, HttpStatus.FORBIDDEN);
			}

		} catch (Exception e) {
			// Return error response

			return ResponseEntity.status(500)
					.body(new Response("error", "Failed to schedule interview: " + e.getMessage()));
		}
	}

	@GetMapping("/getSchedule/{interviewId}/{roundType}")
	public ResponseEntity<Response> getScheduledInterviewDetailsByRoundType(@PathVariable Long interviewId,
			@PathVariable String roundType, @RequestHeader("Authorization") String token) {
		try {
			// Retrieve globalId from the token

			String globalId = SessionManager.getUserByToken(token);
			if (globalId == null) {
				return ResponseEntity.status(401)
						.body(new Response("error", "Unauthorized access. Please check your credentials."));
			}

			// Fetch interview details

			Response response = scheduleInterviewService.getInterviewDetailsByRoundType(interviewId, globalId,
					roundType);

			// Return the response

			return ResponseEntity.ok(response);
		} catch (Exception e) {
			// Return error response

			return ResponseEntity.status(500)
					.body(new Response("error", "Failed to fetch interview details: " + e.getMessage()));
		}
	}

	@GetMapping("/getSchedule/{candidateId}")
	public ResponseEntity<Response> getScheduledInterviewDetails(@PathVariable Long candidateId,
			@RequestHeader("Authorization") String token) {
		Response response = new Response();
		try {
			// Retrieve globalId from the token

			String globalId = SessionManager.getUserByToken(token);
			if (globalId == null) {
				return ResponseEntity.status(401)
						.body(new Response("error", "Unauthorized access. Please check your credentials."));
			}

			// Fetch interview details

			List<Map<String, Object>> interviewList = scheduleInterviewService.getInterviewDetails(candidateId,
					globalId);
			response.setStatus(Constants.SUCCESS);
			response.setMessage("Interviews Fetched Successfully");
			response.setData(interviewList);
			// Return the response

			return ResponseEntity.ok(response);
		} catch (Exception e) {
			// Return error response

			return ResponseEntity.status(500)
					.body(new Response("error", "Failed to fetch interview details: " + e.getMessage()));
		}
	}

	@PatchMapping("/updateInterview/{interviewId}")
	public ResponseEntity<Response> updateInterviewDetails(@PathVariable Long interviewId,
			@RequestBody ScheduleInterview scheduleInterview, @RequestHeader("Authorization") String token) {

		Response response = new Response();

		try {
			// Retrieve globalId from the token

			String globalId = SessionManager.getUserByToken(token);
			if (globalId == null) {
				return ResponseEntity.status(401)
						.body(new Response("error", "Unauthorized access. Please check your credentials."));
			}

			// Update interview details

			response = scheduleInterviewService.updateInterview(interviewId, scheduleInterview, globalId);

			return ResponseEntity.ok(response);

		} catch (Exception e) {
			// Return error response

			return ResponseEntity.status(500)
					.body(new Response("error", "Failed to update interview details: " + e.getMessage()));
		}
	}
	
	/**
	 * Update the status of a interview.
	 */
	@PatchMapping("/interview/{interviewId}/{status}")
	public ResponseEntity<Response> updateStatus(@PathVariable Long interviewId, @PathVariable String status,
			@RequestHeader("Authorization") String token) { // Use Map to capture optional fields

		Response response = new Response();
		try {
			String globalId = SessionManager.getUserByToken(token);
			if (globalId == null) {
				response.setStatus(Constants.FAILURE);
				response.setMessage("Unauthorized access. Please check your credentials.");
				return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
			}

			// Pass the reason to the service layer

			boolean updatedStatus = scheduleInterviewService.updateStatus(interviewId, status, globalId);
			if (updatedStatus) {
				response.setStatus(Constants.SUCCESS);
				response.setMessage("Status updated successfully.");
				return ResponseEntity.ok(response);
			} else {
				response.setStatus(Constants.FAILURE);
				response.setMessage("Candidate not found.");
				return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
			}

		} catch (Exception ex) {
			logger.error("Exception in updateStatus", ex);
			response.setStatus(Constants.FAILURE);
			response.setMessage("An error occurred while updating interview status. Please try again.");
			return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@GetMapping("/scheduled-interviews/{pageNumber}/{pageSize}")
	public ResponseEntity<Response> getScheduledInterviews(@RequestHeader("Authorization") String token,
			@PathVariable int pageNumber, @PathVariable int pageSize) {

		Response response = new Response();
		try {
			// Retrieve globalId from the token

			String globalId = SessionManager.getUserByToken(token);
			if (globalId == null) {
				response.setStatus(Constants.FAILURE);
				response.setMessage("Unauthorized access. Please check your credentials.");
				return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
			}

			// Check user roles

			List<String> roles = artUserRoleService.retrieveRolesByGlobalId(globalId);
			boolean isHR = roles.stream().anyMatch(role -> "HR".equalsIgnoreCase(role));
			boolean isPanel = roles.stream().anyMatch(role -> "Panel".equalsIgnoreCase(role));

			// Fetch paginated scheduled interviews based on user role

			Map<String, Object> page;
			if (isHR) {
				page = scheduleInterviewService.getAllScheduledInterviews(pageSize, pageNumber);
			} else if (isPanel) {
				page = scheduleInterviewService.getScheduledInterviews(globalId, pageSize, pageNumber);
			} else {
				response.setStatus(Constants.FAILURE);
				response.setMessage("Access denied. You do not have permission to view scheduled interviews.");
				return new ResponseEntity<>(response, HttpStatus.FORBIDDEN);
			}

			response.setStatus(Constants.SUCCESS);
			response.setData(page);
			response.setMessage("Scheduled interviews fetched successfully.");
			return ResponseEntity.ok(response);

		} catch (Exception ex) {
			logger.error("Exception in getScheduledInterviews", ex);
			response.setStatus(Constants.FAILURE);
			response.setMessage("An error occurred while fetching scheduled interviews. Please try again.");
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
		}
	}

	@GetMapping("/scheduled-interviews/{requestId}/{pageNumber}/{pageSize}")
	public ResponseEntity<Response> getScheduledInterviewsByRequestId(@PathVariable Long requestId, // requestId as a
																									// path variable

			@PathVariable int pageNumber, // pageNumber as a path variable

			@PathVariable int pageSize, // pageSize as a path variable

			@RequestHeader("Authorization") String token) {

		Response response = new Response();
		try {
			// Retrieve globalId from the token

			String globalId = SessionManager.getUserByToken(token);
			if (globalId == null) {
				response.setStatus(Constants.FAILURE);
				response.setMessage("Unauthorized access. Please check your credentials.");
				return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
			}

			// Check user roles

//        List<String> roles = artUserRoleService.retrieveRolesByGlobalId(globalId);
//        boolean isHR = roles.stream().anyMatch(role -> "HR".equalsIgnoreCase(role));
//        boolean isPanel = roles.stream().anyMatch(role -> "Panel".equalsIgnoreCase(role));

			// Fetch paginated scheduled interviews based on user role and requestId

			Map<String, Object> page;
//        if (isHR) {
			page = scheduleInterviewService.getScheduledInterviewsByRequestId(requestId, pageSize, pageNumber);
//        } else if (isPanel) {
//            page = scheduleInterviewService.getScheduledInterviews(globalId, pageSize, pageNumber);
//        } else {
//            response.setStatus(Constants.FAILURE);
//            response.setMessage("Access denied. You do not have permission to view scheduled interviews.");
//            return new ResponseEntity<>(response, HttpStatus.FORBIDDEN);
//        }

			// Encapsulate scheduled interviews, total records, and total pages into a
			// single object

//        Map<String, Object> data = Map.of(
//            "scheduledInterviews", page.getContent(),
//            "totalRecords", page.getTotalElements(),
//            "totalPages", page.getTotalPages()
//        );

			response.setStatus(Constants.SUCCESS);
			response.setData(page);
			response.setMessage("Scheduled interviews fetched successfully.");
			return ResponseEntity.ok(response);

		} catch (Exception ex) {
			logger.error("Exception in getScheduledInterviewsByRequestId", ex);
			response.setStatus(Constants.FAILURE);
			response.setMessage("An error occurred while fetching scheduled interviews. Please try again.");
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
		}
	}
	
	@GetMapping("/scheduled-interviews-search")
	public Response getScheduledInterviewsBySearch(
			@RequestParam(required = false) String query,
            @RequestParam int pageNumber,
            @RequestParam int pageSize,
            @RequestHeader("Authorization") String token) {

		Response response = new Response();
		try {
			// Retrieve globalId from the token

			String globalId = SessionManager.getUserByToken(token);
			if (globalId == null) {
				response.setStatus(Constants.FAILURE);
				response.setMessage("Unauthorized access. Please check your credentials.");
				return new Response(Constants.UNAUTHORIZED, "Unauthorized access. Please check your credentials.");
			}

			// Check user roles

			List<String> roles = artUserRoleService.retrieveRolesByGlobalId(globalId);
			boolean isHR = roles.stream().anyMatch(role -> "HR".equalsIgnoreCase(role));
			boolean isPanel = roles.stream().anyMatch(role -> "Panel".equalsIgnoreCase(role));

			// Fetch paginated scheduled interviews based on user role

			if (isHR) {
				
				Page<ScheduledInterviewSearch> summariesPage = scheduleInterviewService.searchScheduledInterviews(query, pageNumber, pageSize);
				return new Response(Constants.SUCCESS, "Search results fetched successfully", summariesPage);
				
			} else if (isPanel) {
				
				Page<ScheduledInterviewSearch> summariesPage = scheduleInterviewService.searchScheduledInterviewsForPanel(globalId, query, pageNumber, pageSize);
				return new Response(Constants.SUCCESS, "Search results fetched successfully", summariesPage);
				
			} else {
				response.setStatus(Constants.FAILURE);
				response.setMessage("Access denied. You do not have permission to view scheduled interviews.");
				return new Response(Constants.UNAUTHORIZED, "Unauthorized access. Please check your credentials.");
			}

		} catch (Exception ex) {
			logger.error("Exception in getScheduledInterviews", ex);
			response.setStatus(Constants.FAILURE);
			response.setMessage("An error occurred while fetching scheduled interviews. Please try again.");
			return new Response(Constants.ERROR);
		}
	}
	
	
	@GetMapping("/upcoming-interviews")
	public Response getUpcomingInterviews(
            @RequestHeader("Authorization") String token) {

		Response response = new Response();
		try {
			// Retrieve globalId from the token

			String globalId = SessionManager.getUserByToken(token);
			if (globalId == null) {
				response.setStatus(Constants.FAILURE);
				response.setMessage("Unauthorized access. Please check your credentials.");
				return new Response(Constants.UNAUTHORIZED, "Unauthorized access. Please check your credentials.");
			}
			
	
			// Check user roles

			List<String> roles = artUserRoleService.retrieveRolesByGlobalId(globalId);
			boolean isPanel = roles.stream().anyMatch(role -> "Panel".equalsIgnoreCase(role));

			// Fetch paginated scheduled interviews based on user role

			if (isPanel) {
				
				List<Interview> upcomingInterviews = scheduleInterviewService.getScheduledInterviewsByAttendee(globalId);
				return new Response(Constants.SUCCESS, "Search results fetched successfully", upcomingInterviews);
				
			} else {
				response.setStatus(Constants.FAILURE);
				response.setMessage("Access denied. You do not have permission to view scheduled interviews.");
				return new Response(Constants.UNAUTHORIZED, "Unauthorized access. Please check your credentials.");
			}

		} catch (Exception ex) {
			logger.error("Exception in getUpcomingInterviews", ex);
			response.setStatus(Constants.FAILURE);
			response.setMessage("An error occurred while fetching scheduled interviews. Please try again.");
			return new Response(Constants.ERROR);
		}
	}
	
	@GetMapping("/recent-completed-interview")
	public Response getRecentCompletedInterview(
            @RequestHeader("Authorization") String token) {

		Response response = new Response();
		try {
			// Retrieve globalId from the token

			String globalId = SessionManager.getUserByToken(token);
			if (globalId == null) {
				response.setStatus(Constants.FAILURE);
				response.setMessage("Unauthorized access. Please check your credentials.");
				return new Response(Constants.UNAUTHORIZED, "Unauthorized access. Please check your credentials.");
			}
			
	
			// Check user roles

			List<String> roles = artUserRoleService.retrieveRolesByGlobalId(globalId);
			boolean isPanel = roles.stream().anyMatch(role -> "Panel".equalsIgnoreCase(role));

			// Fetch paginated scheduled interviews based on user role

			if (isPanel) {				
				Interview upcomingInterviews = scheduleInterviewService.getRecentInterviewsByAttendee(globalId);
				return new Response(Constants.SUCCESS, "Search results fetched successfully", upcomingInterviews);
				
			} else {
				response.setStatus(Constants.FAILURE);
				response.setMessage("Access denied. You do not have permission to view scheduled interviews.");
				return new Response(Constants.UNAUTHORIZED, "Unauthorized access. Please check your credentials.");
			}

		} catch (Exception ex) {
			logger.error("Exception in getRecentCompletedInterview", ex);
			response.setStatus(Constants.FAILURE);
			response.setMessage("An error occurred while fetching scheduled interviews. Please try again.");
			return new Response(Constants.ERROR);
		}
	}	
	
	
	/**
	 * Download candidate resume file.
	 */
	@GetMapping("/interview-screenshot/download/{interviewId}")
	public ResponseEntity<InputStreamResource> downloadFile(@PathVariable Long interviewId) {
		logger.info("Starting screenshot download for interviewId: {}", interviewId);

		try {
			Attachments attachments = scheduleInterviewService.downloadScreenshot(interviewId);

			if (attachments == null || Constants.FAILURE.equals(attachments.getFileName())) {
				logger.error("File not found for interviewId: {}", interviewId);
				return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
			}

			HttpHeaders headers = new HttpHeaders();
			String fileName = attachments.getFileName();
			String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8.toString()).replace("+", "%20");

			headers.add(HttpHeaders.CONTENT_DISPOSITION,
					"attachment; filename=\"" + fileName + "\"; filename*=UTF-8''" + encodedFileName);
			headers.setContentType(MediaType.parseMediaType(attachments.getMimeType()));
			headers.setContentLength(attachments.getFileContent().available());
			headers.add("Access-Control-Expose-Headers", "Content-Disposition");

			return ResponseEntity.ok().headers(headers).body(new InputStreamResource(attachments.getFileContent()));

		} catch (IOException e) {
			logger.error("Error while retrieving screenshot for interviewId: {}", interviewId, e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
		}
	}

}
