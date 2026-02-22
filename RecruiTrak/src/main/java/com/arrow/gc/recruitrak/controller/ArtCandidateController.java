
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
import org.springframework.core.io.InputStreamResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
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
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.arrow.gc.recruitrak.constants.Constants;
import com.arrow.gc.recruitrak.entity.ArtCandidateEntity;
import com.arrow.gc.recruitrak.model.ArtCandidate;
import com.arrow.gc.recruitrak.model.Attachments;
import com.arrow.gc.recruitrak.model.CandidateFeedback;
import com.arrow.gc.recruitrak.model.JobRequestSummary;
import com.arrow.gc.recruitrak.model.SearchCandidate;
import com.arrow.gc.recruitrak.response.Response;
import com.arrow.gc.recruitrak.service.ArtCandidateService;
import com.arrow.gc.recruitrak.service.ArtUserRoleService;
import com.arrow.gc.recruitrak.util.SessionManager;

@RestController

public class ArtCandidateController {

	private final ArtCandidateService artCandidateService;
	private final ArtUserRoleService artUserRoleService;
	private static final Logger logger = LoggerFactory.getLogger(ArtCandidateController.class);

	public ArtCandidateController(ArtCandidateService artCandidateService, ArtUserRoleService artUserRoleService) {
		this.artCandidateService = artCandidateService;
		this.artUserRoleService = artUserRoleService;
	}

	/**
	 * Add a new candidate.
	 */

	@PostMapping(value = "/addcandidate", consumes = "multipart/form-data", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Response> addCandidate(
			@RequestPart ArtCandidate artCandidate,
			@RequestPart(required = true) MultipartFile resumeFile, 
			@RequestHeader("Authorization") String token) {

		Response response = new Response();

		try {

			// Validate token and retrieve user

			String globalId = SessionManager.getUserByToken(token);
			if (globalId == null) {
				logger.error("Invalid token or user not found. Token: {}", token);
				response.setStatus(Constants.FAILURE);
				response.setMessage("Invalid token or user not found.");
				return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
			}

			// Save the candidate

			artCandidateService.save(artCandidate, resumeFile, globalId);

			// Respond with success

			response.setStatus(Constants.SUCCESS);
			response.setMessage("Candidate added successfully.");
			return ResponseEntity.ok(response);

		} catch (IllegalArgumentException ex) {
			// Handle user-friendly errors (e.g., duplicate email)
			logger.error("IllegalArgumentException in addCandidate: {}", ex.getMessage());
			response.setStatus(Constants.WARNING);
			response.setMessage(ex.getMessage());
			return new ResponseEntity<>(response, HttpStatus.CONFLICT);

		} catch (RuntimeException ex) {
			logger.error("RuntimeException in addCandidate", ex);
			response.setStatus(Constants.FAILURE);
			response.setMessage("A runtime error occurred while processing your request. Please try again later.");
			return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);

		} catch (Exception ex) {
			logger.error("Exception in addCandidate", ex);
			response.setStatus(Constants.FAILURE);
			response.setMessage("An unexpected error occurred while processing your request. Please contact support.");
			return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	/**
	 * Get all candidates with pagination.
	 */

	@GetMapping("/getcandidates/{pageNumber}/{pageSize}")
	public ResponseEntity<Response> getAllCandidates(@RequestHeader("Authorization") String token,
			@PathVariable int pageNumber, @PathVariable int pageSize) {

		Response response = new Response();
		try {
			// Validate the user's token

			String globalId = SessionManager.getUserByToken(token);
			if (globalId == null) {
				response.setStatus(Constants.FAILURE);
				response.setMessage("Unauthorized access. Please check your credentials.");
				return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
			}

			List<String> roles = artUserRoleService.retrieveRolesByGlobalId(globalId);
			boolean isHR = roles.stream().anyMatch(role -> "HR".equalsIgnoreCase(role));

			// Fetch paginated candidates

			if (isHR) {
				Page<ArtCandidateEntity> page = artCandidateService.getAllCandidates(pageSize, pageNumber);

				// Encapsulate candidate data with pagination details

				Map<String, Object> data = Map.of("candidates", page.getContent(), // List of candidates for the current
																					// page

						"totalRecords", page.getTotalElements(), // Total number of records

						"totalPages", page.getTotalPages() // Total number of pages

				);

				response.setStatus(Constants.SUCCESS);
				response.setData(data); // Set encapsulated data in response

				response.setMessage("Candidates fetched successfully.");
				return ResponseEntity.ok(response);
			} else {
				response.setStatus(Constants.FAILURE);
				response.setMessage("Unauthorized access. Please check your credentials.");
				return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
			}

		} catch (Exception ex) {
			logger.error("Error fetching candidates", ex);
			response.setStatus(Constants.FAILURE);
			response.setMessage("An error occurred while fetching candidates. Please try again later.");
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
		}
	}

	/**
	 * Get candidate details by candidate ID.
	 */

	@GetMapping("/getcandidate/{candidateId}")
	public ResponseEntity<Response> getCandidateById(@PathVariable Long candidateId,
			@RequestHeader("Authorization") String token) {
		Response response = new Response();

		String globalId = SessionManager.getUserByToken(token);
		if (globalId == null) {
			logger.error("Invalid token or user not found. Token: {}", token);
			response.setStatus(Constants.FAILURE);
			response.setMessage("Invalid token or user not found.");
			return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
		}

		try {
			logger.debug("Fetching candidate with ID: {}", candidateId);

			Optional<Map<String, Object>> candidateOptional = artCandidateService
					.getCandidateWithUserDetailsById(candidateId, globalId);

			if (candidateOptional.isPresent()) {
				response.setStatus(Constants.SUCCESS);
				response.setMessage("Candidate fetched successfully.");
				response.setData(candidateOptional.get());
				return ResponseEntity.ok(response);
			} else {
				response.setStatus(Constants.FAILURE);
				response.setMessage("Candidate not found with ID: " + candidateId);
				return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
			}
		} catch (Exception ex) {
			logger.error("Error fetching candidate with ID: {}", candidateId, ex);
			response.setStatus(Constants.FAILURE);
			response.setMessage("An error occurred while fetching candidate data. Please try again later.");
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
		}
	}

	/**
	 * Get candidate details by request ID.
	 */

	@GetMapping("/getCandidatesByRequestId/{requestId}/{pageNumber}/{pageSize}")
	public ResponseEntity<?> getCandidatesByRequestId(@PathVariable Long requestId, @PathVariable int pageNumber,
			@PathVariable int pageSize, @RequestHeader("Authorization") String token) {
		Response response = new Response();

		String globalId = SessionManager.getUserByToken(token);
		if (globalId == null) {
			logger.error("Invalid token or user not found. Token: {}", token);
			response.setStatus(Constants.FAILURE);
			response.setMessage("Invalid token or user not found.");
			return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
		}

		try {
			Page<ArtCandidateEntity> candidates = artCandidateService.getCandidatesByRequestId(requestId, pageSize,
					pageNumber);
			return ResponseEntity.ok(candidates);
		} catch (Exception ex) {
			logger.error("Error fetching candidates by requestId", ex);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("An error occurred while fetching candidates. Please try again later.");
		}
	}

	@GetMapping("/candidates/offered/{requestId}/{pageNumber}/{pageSize}")
	public Response getCandidatesWithOfferedStatus(@PathVariable Long requestId, @PathVariable int pageNumber,
			@PathVariable int pageSize, @RequestHeader("Authorization") String token) {

		String globalId = SessionManager.getUserByToken(token);
		if (globalId == null) {
			logger.error("Invalid token or user not found. Token: {}", token);
			return new Response(Constants.FAILURE, "Invalid token or user not found.");
		}
		{
			try {

				// Fetch candidates with "Offered" status and the given requestId

				Page<ArtCandidateEntity> candidatesPage = artCandidateService
						.getCandidatesByInterviewStatusAndRequestId("Offered", requestId, pageNumber, pageSize);

				// Return a successful response

				return new Response("success", "Candidates fetched successfully", candidatesPage);
			} catch (Exception e) {
				// Handle any exceptions and return an error response

				return new Response("error", "Failed to fetch candidates: " + e.getMessage());
			}
		}
	}

	/**
	 * Download candidate resume file.
	 */
	@GetMapping("/resume/download/{candidateId}")
	public ResponseEntity<InputStreamResource> downloadFile(@PathVariable Long candidateId) {
		logger.info("Starting file download for candidateId: {}", candidateId);

		try {
			Attachments attachments = artCandidateService.downloadAttachment(candidateId);

			if (attachments == null || Constants.FAILURE.equals(attachments.getFileName())) {
				logger.error("File not found for candidateId: {}", candidateId);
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

		} catch (IOException | NoSuchAlgorithmException e) {
			logger.error("Error while retrieving file for candidateId: {}", candidateId, e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
		}
	}

	/**
	 * Update the status of a candidate.
	 */

	@PatchMapping("/candidate/{candidateId}/{status}")
	public ResponseEntity<Response> updateStatus(@PathVariable Long candidateId, @PathVariable String status,
			@RequestHeader("Authorization") String token,
			@RequestBody(required = false) Map<String, String> requestBody) { // Use Map to capture optional fields

		Response response = new Response();
		try {
			String globalId = SessionManager.getUserByToken(token);
			if (globalId == null) {
				response.setStatus(Constants.FAILURE);
				response.setMessage("Unauthorized access. Please check your credentials.");
				return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
			}

			// Extract the reason from the request body (if provided)
			String reason = requestBody != null ? requestBody.get("reason") : null;

			// Pass the reason to the service layer

			boolean updatedStatus = artCandidateService.updateStatus(candidateId, status, globalId, reason);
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
			response.setMessage("An error occurred while updating candidate status. Please try again.");
			return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@PatchMapping("/updatecandidate/{candidateId}")
	public ResponseEntity<Response> updateCandidate(@PathVariable Long candidateId,
			@RequestPart ArtCandidate artCandidate, @RequestPart(required = true) MultipartFile resumeFile,
			@RequestHeader("Authorization") String token) {

		Response response = new Response();

		try {
			// Validate token

			String globalId = SessionManager.getUserByToken(token);
			if (globalId == null) {
				logger.error("Unauthorized access. Token: {}", token);
				response.setStatus(Constants.FAILURE);
				response.setMessage("Unauthorized access.");
				return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
			}

			// Update candidate details

			boolean success = artCandidateService.updateCandidate(candidateId, artCandidate, resumeFile, globalId);
			if (success) {
				response.setStatus(Constants.SUCCESS);
				response.setMessage("Candidate updated successfully.");
				return ResponseEntity.ok(response);
			} else {
				response.setStatus(Constants.FAILURE);
				response.setMessage("Candidate not found or update failed.");
				return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
			}
		} catch (Exception ex) {
			logger.error("Exception while updating candidate", ex);
			response.setStatus(Constants.FAILURE);
			response.setMessage("An error occurred while updating the candidate. Please try again later.");
			return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@GetMapping("candidates-summary/{requestId}")
	public Response getCandidatesWithRoundRatings(@PathVariable Long requestId,
			@RequestHeader("Authorization") String token) {
		try {

			String globalId = SessionManager.getUserByToken(token);
			if (globalId == null) {
				return new Response(Constants.UNAUTHORIZED, "Unauthorized access. Please check your credentials.");
			}

			List<CandidateFeedback> candidatesWithFeedback = artCandidateService.getCandidatesWithFeedback(requestId);
			return new Response("success", "Data fetched successfully", candidatesWithFeedback);
		} catch (Exception e) {
			return new Response("error", "Failed to fetch data: " + e.getMessage());
		}
	}
	
	@GetMapping("/search-candidates")
    public Response searchCandidates(
            @RequestParam(required = false) String query,
            @RequestParam int pageNumber,
            @RequestParam int pageSize,
            @RequestHeader("Authorization") String token) {
		
		try {
			String globalId = SessionManager.getUserByToken(token);
			if (globalId == null) {
				return new Response(Constants.UNAUTHORIZED, "Unauthorized access. Please check your credentials.");
			}

			Page<SearchCandidate> summariesPage = artCandidateService.searchCandidates(query, pageNumber, pageSize);
			return new Response(Constants.SUCCESS, "Search results fetched successfully", summariesPage);
		} catch (Exception e) {
			return new Response(Constants.ERROR, "Failed to fetch search results: " + e.getMessage());
		}
		
    }

}
