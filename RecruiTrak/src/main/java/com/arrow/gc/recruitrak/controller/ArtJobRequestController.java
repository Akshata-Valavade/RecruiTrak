
package com.arrow.gc.recruitrak.controller;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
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
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.arrow.gc.recruitrak.constants.Constants;
import com.arrow.gc.recruitrak.constants.RequestEndpoints;
import com.arrow.gc.recruitrak.entity.ArtJobRequestEntity;
import com.arrow.gc.recruitrak.entity.ArtUserRoleEntity;
import com.arrow.gc.recruitrak.model.ArtJobRequest;
import com.arrow.gc.recruitrak.model.Attachments;
import com.arrow.gc.recruitrak.model.JobRequestSummary;
import com.arrow.gc.recruitrak.model.SkillsToCheckModel;
import com.arrow.gc.recruitrak.model.SuggestedPanel;
import com.arrow.gc.recruitrak.response.Response;
import com.arrow.gc.recruitrak.service.ArtJobRequestService;
import com.arrow.gc.recruitrak.service.ArtUserRoleService;
import com.arrow.gc.recruitrak.service.ArtUserService;
import com.arrow.gc.recruitrak.service.RoundsService;
import com.arrow.gc.recruitrak.service.SkillsToCheckService;
import com.arrow.gc.recruitrak.service.SuggestedPanelService;
import com.arrow.gc.recruitrak.util.SessionManager;

@RestController
public class ArtJobRequestController {

	private static final Logger logger = LoggerFactory.getLogger(ArtJobRequestController.class);

	@Value("${file.attachment.path}")
	private String fileAttachmentPath;

	private final ArtJobRequestService artJobRequestService;
	private final ArtUserRoleService artUserRoleService;
	private final ArtUserService artUserService;
	private final RoundsService roundsService;
	private final SkillsToCheckService skillsToCheckService;
	private final SuggestedPanelService suggestedPanelService;

	@Autowired

	public ArtJobRequestController(ArtJobRequestService artJobRequestService, ArtUserRoleService artUserRoleService,
			RoundsService roundsService, SkillsToCheckService skillsToCheckService,
			SuggestedPanelService suggestedPanelService, ArtUserService artUserService) {
		this.artJobRequestService = artJobRequestService;
		this.artUserRoleService = artUserRoleService;
		this.roundsService = roundsService;
		this.skillsToCheckService = skillsToCheckService;
		this.suggestedPanelService = suggestedPanelService;
		this.artUserService = artUserService;
	}

	/**
	 * Create a new Job Request.
	 */
	@PostMapping(value = RequestEndpoints.JOB_REQUEST, consumes = "multipart/form-data", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Response> createJobRequest(@RequestPart ArtJobRequest artJobRequest,
			@RequestPart(required = false) MultipartFile jobDescriptionFile, @RequestPart List<String> rounds,
			@RequestPart List<String> emailIds, @RequestPart List<String> primarySkills,
			@RequestPart List<String> secondarySkills, @RequestHeader("Authorization") String token) {

		Response response = new Response();
		try {
			String globalId = SessionManager.getUserByToken(token);
			if (globalId == null) {
				response.setStatus(Constants.FAILURE);
				response.setMessage("Unauthorized access. Please check your credentials.");
				return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
			}

			Long requestId = artJobRequestService.save(artJobRequest, jobDescriptionFile, globalId);

			roundsService.saveRounds(requestId, rounds);

			String emailIdsString = String.join(",", emailIds);
			SuggestedPanel model = new SuggestedPanel();
			model.setEmailIds(emailIdsString);
			suggestedPanelService.savePanelMembers(requestId, model);

			String primarySkillsToCheckString = String.join(",", primarySkills);
			String secondarySkillsToCheckString = String.join(",", secondarySkills);

			SkillsToCheckModel skillsToCheckModel = new SkillsToCheckModel();
			skillsToCheckModel.setPrimarySkills(primarySkillsToCheckString);
			skillsToCheckModel.setSecondarySkills(secondarySkillsToCheckString);
			skillsToCheckService.saveSkillsToCheck(requestId, skillsToCheckModel);

			response.setStatus(Constants.SUCCESS);
			response.setMessage("Job request saved successfully.");
			response.setData(requestId);
			return ResponseEntity.ok(response);

		} catch (RuntimeException ex) {
			logger.error("RuntimeException in createJobRequest", ex);
			response.setStatus(Constants.FAILURE);
			response.setMessage("A system error occurred while saving the job request. Please try again.");
			return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);

		} catch (Exception ex) {
			logger.error("Exception in createJobRequest", ex);
			response.setStatus(Constants.FAILURE);
			response.setMessage("An unexpected error occurred while saving the job request. Please try again.");
			return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	/**
	 * Get Job Requests with Pagination.
	 */

	@GetMapping("/job-requests/{pageNumber}/{pageSize}")
	public ResponseEntity<Response> getJobRequests(@RequestHeader("Authorization") String token,
			@PathVariable int pageNumber, @PathVariable int pageSize) {

		Response response = new Response();
		try {
			String globalId = SessionManager.getUserByToken(token);
			System.out.println(globalId);
			if (globalId == null) {
				response.setStatus(Constants.FAILURE);
				response.setMessage("Unauthorized access. Please check your credentials.");
				return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
			}

			List<ArtUserRoleEntity> userRoles = artUserRoleService.getRolesByGlobalId(globalId);
			boolean isHR = userRoles.stream().anyMatch(role -> "HR".equalsIgnoreCase(role.getRoleName()));
			boolean isManager = userRoles.stream().anyMatch(role -> "Manager".equalsIgnoreCase(role.getRoleName()));

			Map<String, Object> page;
			if (isHR) {
				page = artJobRequestService.getAllJobRequests(pageSize, pageNumber);
			} else if (isManager) {
				page = artJobRequestService.getJobRequestsByGlobalId(globalId, pageSize, pageNumber);
			} else {
				response.setStatus(Constants.FAILURE);
				response.setMessage("Access denied. You do not have permission to view job requests.");
				return new ResponseEntity<>(response, HttpStatus.FORBIDDEN);
			}

			response.setStatus(Constants.SUCCESS);
			response.setData(page); // Set data as the encapsulated object

			response.setMessage("Job requests fetched successfully.");
			return ResponseEntity.ok(response);

		} catch (Exception ex) {
			logger.error("Exception in getJobRequests", ex);
			response.setStatus(Constants.FAILURE);
			response.setMessage("An error occurred while fetching job requests. Please try again.");
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
		}
	}

	/**
	 * Get a Job Request by ID.
	 */

	@GetMapping("job-request/{requestId}")
	public ResponseEntity<Response> getJobRequestById(@RequestHeader("Authorization") String token,
			@PathVariable Long requestId) {
		try {
			logger.debug("Token received: {}", token);
			String globalId = SessionManager.getUserByToken(token);

			if (globalId == null) {
				logger.warn("Global ID is null for token: {}", token);
				return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
						.body(new Response("FAILURE", "Unauthorized access."));
			}

			logger.debug("Global ID retrieved: {}", globalId);

			List<String> roles = artUserRoleService.retrieveRolesByGlobalId(globalId);
			boolean isHR = roles.stream().anyMatch(role -> "HR".equalsIgnoreCase(role));
			boolean isManager = roles.stream().anyMatch(role -> "Manager".equalsIgnoreCase(role));
			logger.debug("Roles retrieved: {}", roles);

			Optional<Map<String, Object>> jobRequestOptional = artJobRequestService.getJobRequestById(requestId);

			if (jobRequestOptional.isPresent()) {
				Map<String, Object> jobRequest = jobRequestOptional.get();
				logger.debug("Job Request retrieved: {}", jobRequest);

//          if (isManager && !jobRequest.get("submittedBy").equals(globalId)) {
//          logger.warn("Access denied for globalId: {} on requestId: {}", globalId, requestId);
//          return ResponseEntity.status(HttpStatus.FORBIDDEN)
//                  .body(new Response("FAILURE", "Access denied."));
//          }

				logger.info("Access granted for globalId: {} on requestId: {}", globalId, requestId);
				return ResponseEntity.ok(new Response("SUCCESS", "Job request retrieved successfully.", jobRequest));
			} else {
				logger.warn("Job request not found for requestId: {}", requestId);
				return ResponseEntity.status(HttpStatus.NOT_FOUND)
						.body(new Response("FAILURE", "Job request not found."));
			}
		} catch (Exception ex) {
			logger.error("Error fetching job request by ID", ex);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
					new Response("FAILURE", "An error occurred while fetching the job request. Please try again."));
		}
	}

	/**
	 * Download Job Request Attachment.
	 */
	@GetMapping("/job-request/download/{requestId}")
	public ResponseEntity<InputStreamResource> downloadFile(@PathVariable Long requestId) {
		logger.info("Starting file download for requestId: {}", requestId);

		try {
			Attachments attachments = artJobRequestService.downloadAttachment(requestId);

			if (attachments == null || Constants.FAILURE.equals(attachments.getFileName())) {
				logger.error("File not found for requestId: {}", requestId);
				return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
			}

			HttpHeaders headers = new HttpHeaders();
			String fileName = attachments.getFileName();
			String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8).replace("+", "%20");

			headers.add(HttpHeaders.CONTENT_DISPOSITION,
					"attachment; filename=\"" + fileName + "\"; filename*=UTF-8''" + encodedFileName);
			headers.setContentType(MediaType.parseMediaType(attachments.getMimeType()));
			headers.setContentLength(attachments.getFileContent().available());
			headers.add("Access-Control-Expose-Headers", "Content-Disposition");

			return ResponseEntity.ok().headers(headers).body(new InputStreamResource(attachments.getFileContent()));

		} catch (IOException | NoSuchAlgorithmException e) {
			logger.error("Error while retrieving file for requestId: {}", requestId, e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
		}
	}

	/**
	 * Update Job Request Status.
	 */
	@PatchMapping("/job-request/{requestId}/{status}")
	public ResponseEntity<Response> updateStatus(@PathVariable Long requestId, @PathVariable String status,
			@RequestHeader("Authorization") String token) {

		Response response = new Response();
		try {
			String globalId = SessionManager.getUserByToken(token);
			if (globalId == null) {
				response.setStatus(Constants.FAILURE);
				response.setMessage("Unauthorized access. Please check your credentials.");
				return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
			}

			List<String> roles = artUserRoleService.retrieveRolesByGlobalId(globalId);
			boolean isHR = roles.stream().anyMatch(role -> "HR".equalsIgnoreCase(role));

			if (!isHR) {
				response.setStatus(Constants.FAILURE);
				response.setMessage("Access denied. Only HR users can update job request status.");
				return new ResponseEntity<>(response, HttpStatus.FORBIDDEN);
			}

			Optional<ArtJobRequestEntity> updatedJobRequest = artJobRequestService.updateStatus(requestId, status,
					globalId);
			if (updatedJobRequest.isPresent()) {
				response.setStatus(Constants.SUCCESS);
				response.setMessage("Status updated successfully.");
				return ResponseEntity.ok(response);
			} else {
				response.setStatus(Constants.FAILURE);
				response.setMessage("Job request not found.");
				return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
			}

		} catch (Exception ex) {
			logger.error("Exception in updateStatus", ex);
			response.setStatus(Constants.FAILURE);
			response.setMessage("An error occurred while updating job request status. Please try again.");
			return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	/**
	 * Update a Job Request.
	 */
	@PatchMapping("/job-request/update/{requestId}")
	public ResponseEntity<Response> updateJobRequest(@PathVariable Long requestId,
			@RequestHeader("Authorization") String token, @RequestPart ArtJobRequest updatedJobRequest,
			@RequestPart(required = false) MultipartFile jobDescriptionFile, @RequestPart List<String> rounds, // Ensure
																												// this
																												// is a
																												// List<String>
			@RequestPart List<String> primarySkills, // Ensure this is a List<String>
			@RequestPart List<String> secondarySkills, // Ensure this is a List<String>
			@RequestPart List<String> emailIds // Ensure this is a List<String>
	) {
		Response response = new Response();
		try {
			String globalId = SessionManager.getUserByToken(token);
			if (globalId == null) {
				response.setStatus(Constants.FAILURE);
				response.setMessage("Unauthorized access. Please check your credentials.");
				return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
			}

			boolean updateSuccessful = artJobRequestService.updateJobRequest(requestId, updatedJobRequest,
					jobDescriptionFile, globalId);

			if (updateSuccessful) {
				if (rounds != null && !rounds.isEmpty()) {
					roundsService.updateRounds(requestId, rounds);
				}

				if (primarySkills != null && secondarySkills != null) {
					SkillsToCheckModel skillsToCheckModel = new SkillsToCheckModel();
					skillsToCheckModel.setPrimarySkills(String.join(",", primarySkills));
					skillsToCheckModel.setSecondarySkills(String.join(",", secondarySkills));
					skillsToCheckService.updateSkillsToCheck(requestId, skillsToCheckModel);
				}

				if (emailIds != null && !emailIds.isEmpty()) {
					SuggestedPanel model = new SuggestedPanel();
					model.setEmailIds(String.join(",", emailIds));
					suggestedPanelService.updatePanelMembers(requestId, model);
				}

				response.setStatus(Constants.SUCCESS);
				response.setMessage("Job request updated successfully.");
				return ResponseEntity.ok(response);
			} else {
				response.setStatus(Constants.FAILURE);
				response.setMessage("Job request not found.");
				return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
			}
		} catch (IllegalArgumentException ex) {
			logger.error("IllegalArgumentException in updateJobRequest", ex);
			response.setStatus(Constants.FAILURE);
			response.setMessage(ex.getMessage());
			return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
		} catch (Exception ex) {
			logger.error("Exception in updateJobRequest", ex);
			response.setStatus(Constants.FAILURE);
			response.setMessage("An error occurred while updating the job request. Please try again.");
			return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@GetMapping("/departments")
	public Response getDepartmentsOrderedByJobRequests(@RequestHeader("Authorization") String token) {
		try {
			String globalId = SessionManager.getUserByToken(token);
			if (globalId == null) {

				return new Response(Constants.UNAUTHORIZED, "Unauthorized access. Please check your credentials.");
			}

			List<ArtUserRoleEntity> userRoles = artUserRoleService.getRolesByGlobalId(globalId);
			boolean isHR = userRoles.stream().anyMatch(role -> "HR".equalsIgnoreCase(role.getRoleName()));
			boolean isManager = userRoles.stream().anyMatch(role -> "Manager".equalsIgnoreCase(role.getRoleName()));

			if (isHR) {
				List<Map<String, Object>> departmentNames = artJobRequestService.getDepartmentsOrderedByJobRequests();
				return new Response(Constants.SUCCESS, "Departments retrieved successfully", departmentNames);
			} else if (isManager) {
				Map<String, Object> departmentName = artUserService.getDepartmentNameByGlobalId(globalId);
				return new Response(Constants.SUCCESS, "Departments retrieved successfully", departmentName);
			} else {
				return new Response(Constants.FAILURE, "No department found for the given globalId");
			}

		} catch (Exception e) {
			return new Response(Constants.FAILURE, "Failed to retrieve departments");
		}
	}

	@GetMapping("/departmentwise-job-summary/{departmentId}/{pageNumber}/{pageSize}")
	public Response getJobRequestSummaryByDepartment(@PathVariable Long departmentId, @PathVariable int pageNumber,
			@PathVariable int pageSize, @RequestHeader("Authorization") String token) {
		try {

			String globalId = SessionManager.getUserByToken(token);
			if (globalId == null) {
				return new Response(Constants.UNAUTHORIZED, "Unauthorized access. Please check your credentials.");
			}

			Page<JobRequestSummary> summariesPage = artJobRequestService.getJobRequestSummaryByDepartment(departmentId,
					pageNumber, pageSize);
			return new Response(Constants.SUCCESS, "Job request summaries fetched successfully", summariesPage);

		} catch (Exception e) {
			return new Response(Constants.ERROR, "Failed to fetch job request summaries: " + e.getMessage());

		}
	}

	@GetMapping("/search-job-requests")
	public ResponseEntity<Response> searchJobRequests(@RequestParam String query, @RequestParam int pageNumber,
			@RequestParam int pageSize, @RequestHeader("Authorization") String token) {
		try {
			String globalId = SessionManager.getUserByToken(token);
			if (globalId == null) {
				return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
						new Response(Constants.UNAUTHORIZED, "Unauthorized access. Please check your credentials."));
			}

			Page<JobRequestSummary> summariesPage = artJobRequestService.searchJobRequests(query, pageNumber, pageSize);
			return ResponseEntity
					.ok(new Response(Constants.SUCCESS, "Search results fetched successfully", summariesPage));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new Response(Constants.ERROR, "Failed to fetch search results: " + e.getMessage()));
		}
	}

	@GetMapping("/dashboard-search-job-requests")
	public ResponseEntity<Response> searchJobRequestsInDashboard(@RequestParam String query,
			@RequestParam int pageNumber, @RequestParam int pageSize, @RequestHeader("Authorization") String token) {
		try {
			String globalId = SessionManager.getUserByToken(token);
			if (globalId == null) {
				return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
						new Response(Constants.UNAUTHORIZED, "Unauthorized access. Please check your credentials."));
			}

			Map<String, Object> summariesPage = artJobRequestService.searchJobRequestsInDashboard(query, pageNumber,
					pageSize, globalId);
			return ResponseEntity.ok(
					new Response(Constants.SUCCESS, "Dashboard search results fetched successfully", summariesPage));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new Response(Constants.ERROR, "Failed to fetch dashboard search results: " + e.getMessage()));
		}
	}

}
