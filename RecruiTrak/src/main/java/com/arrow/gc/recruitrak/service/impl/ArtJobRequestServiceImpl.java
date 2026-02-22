
package com.arrow.gc.recruitrak.service.impl;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
import com.arrow.gc.recruitrak.dao.DepartmentDao;
import com.arrow.gc.recruitrak.dao.ProjectsDao;
import com.arrow.gc.recruitrak.dao.RoundsDao;
import com.arrow.gc.recruitrak.dao.SkillsToCheckDao;
import com.arrow.gc.recruitrak.dao.SuggestedPanelDao;
import com.arrow.gc.recruitrak.entity.ArtJobRequestEntity;
import com.arrow.gc.recruitrak.entity.ArtUserEntity;
import com.arrow.gc.recruitrak.entity.DepartmentEntity;
import com.arrow.gc.recruitrak.entity.SkillsToCheckEntity;
import com.arrow.gc.recruitrak.entity.SuggestedPanelEntity;
import com.arrow.gc.recruitrak.model.ArtJobRequest;
import com.arrow.gc.recruitrak.model.Attachments;
import com.arrow.gc.recruitrak.model.JobRequestSummary;
import com.arrow.gc.recruitrak.service.ArtJobRequestService;
import com.arrow.gc.recruitrak.service.ArtUserRoleService;
import com.arrow.gc.recruitrak.service.ArtUserService;
import com.arrow.gc.recruitrak.util.DateTimeUtils;
import com.arrow.gc.recruitrak.util.PaginationUtils;

@Service

public class ArtJobRequestServiceImpl implements ArtJobRequestService {

	private static final Logger logger = LoggerFactory.getLogger(ArtJobRequestServiceImpl.class);

	@Value("${file.attachment.path}")
	private String fileAttachmentPath;

	private final ArtJobRequestDao artJobRequestDao;
	private final ArtUserDao artUserDao;
	private final ArtUserRoleService artUserRoleService;
	private final ArtUserService artUserService;
	private final RoundsDao roundsDao;
	private final SkillsToCheckDao skillsToCheckDao;
	private final SuggestedPanelDao suggestedPanelDao;
	private final ArtCandidateDao artCandidateDao;
	private final DepartmentDao departmentDao;
	private final ProjectsDao projectsDao;

	public ArtJobRequestServiceImpl(ArtJobRequestDao artJobRequestDao, ArtUserDao artUserDao,
			ArtUserRoleService artUserRoleService, ArtUserService artUserService, RoundsDao roundsDao,
			SkillsToCheckDao skillsToCheckDao, SuggestedPanelDao suggestedPanelDao, DepartmentDao departmentDao,
			ArtCandidateDao artCandidateDao, ProjectsDao projectsDao) {
		this.artJobRequestDao = artJobRequestDao;
		this.artUserRoleService = artUserRoleService;
		this.artUserService = artUserService;
		this.roundsDao = roundsDao;
		this.skillsToCheckDao = skillsToCheckDao;
		this.suggestedPanelDao = suggestedPanelDao;
		this.departmentDao = departmentDao;
		this.artCandidateDao = artCandidateDao;
		this.artUserDao = artUserDao;
		this.projectsDao = projectsDao;
	}

	@Override

	public Long save(ArtJobRequest artJobRequest, MultipartFile jobDescriptionFile, String globalId) {
		List<String> roles = artUserRoleService.retrieveRolesByGlobalId(globalId);

		String relevantRole = determineRelevantRole(roles);

		ArtJobRequestEntity entity = populateJobRequestEntity(artJobRequest, globalId, relevantRole);

		ArtJobRequestEntity savedEntity = artJobRequestDao.save(entity);

		if (jobDescriptionFile != null && !jobDescriptionFile.isEmpty()) {
			handleFileUpload(jobDescriptionFile, savedEntity, globalId);
		}
//        create new round entity and skills panel members

		return entity.getRequestId();

	}

	private String determineRelevantRole(List<String> roles) {
		for (String role : roles) {
			if (role.equalsIgnoreCase("HR") || role.equalsIgnoreCase("Manager")) {
				return role;
			}
		}
		return null;
	}

	private ArtJobRequestEntity populateJobRequestEntity(ArtJobRequest artJobRequest, String globalId,
			String relevantRole) {
		if (relevantRole == null) {
			logger.warn("No suitable role found to create job request. GlobalId: {}", globalId);
			throw new IllegalArgumentException("User must have either HR or Manager role to set job request.");
		}
		logger.info("department name is: " + artJobRequest.getDepartmentName());
		Long departmentId;

		if (artJobRequest.getDepartmentName() == null) {
			departmentId = artUserService.getDepartmentIdByGlobalId(globalId);
		} else {
			departmentId = departmentDao.findDepartmentIdByDepartmentName(artJobRequest.getDepartmentName());
		}

		ArtJobRequestEntity entity = new ArtJobRequestEntity();
		entity.setJobTitle(artJobRequest.getJobTitle());
		entity.setJobGrade(artJobRequest.getJobGrade());
		entity.setJobLocation(artJobRequest.getJobLocation());
		entity.setNumberOfPositons(artJobRequest.getNumberOfPositions());
		entity.setYearsOfExperience(artJobRequest.getYearsOfExperience());
		entity.setJobDescription(artJobRequest.getJobDescription());
		DepartmentEntity department = departmentDao.findByDepartmentId(departmentId);
		entity.setDepartment(department);
		entity.setRequestedProjectNames(artJobRequest.getProjectName());

		if (relevantRole.equalsIgnoreCase("HR")) {
			entity.setStatus("In-Process");
		} else if (relevantRole.equalsIgnoreCase("Manager")) {
			entity.setStatus("Request Raised");
		}

		ArtUserEntity artUser = artUserDao.findByGlobalId(globalId);
		entity.setArtUser(artUser);
		LocalDateTime currentUtcDateTime = DateTimeUtils.getCurrentUtcDateTime();
		entity.setSubmissionDate(currentUtcDateTime);
		entity.setUpdatedBy(globalId);
		entity.setUpdatedDateTime(currentUtcDateTime);

		return entity;
	}

	private void handleFileUpload(MultipartFile jobDescriptionFile, ArtJobRequestEntity savedEntity, String globalId) {
		logger.debug("Checking file format...");
		if (!isValidJobDescriptionFile(jobDescriptionFile)) {
			String errorMsg = "Invalid file format. Only PDF, DOC, DOCX, TXT, and MD files are allowed.";
			logger.error(errorMsg);
			throw new IllegalArgumentException(errorMsg);
		}

		try {
			String fullFilePath = saveJobDescriptionFile(jobDescriptionFile, savedEntity.getRequestId(), globalId);
			savedEntity.setFileAttachmentPath(fullFilePath);
			artJobRequestDao.save(savedEntity);
		} catch (IOException e) {
			logger.error("Error saving job description file for request ID {}: {}", savedEntity.getRequestId(),
					e.getMessage(), e);
			throw new RuntimeException("Failed to save job description file.", e);
		}
	}

	private boolean isValidJobDescriptionFile(MultipartFile jobDescriptionFile) {
		String[] allowedExtensions = { "pdf", "doc", "docx", "txt", "md" };
		String fileName = jobDescriptionFile.getOriginalFilename();
		logger.debug("File name: {}", fileName);
		if (fileName != null && fileName.contains(".")) {
			String fileExtension = fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
			logger.debug("File extension: {}", fileExtension);
			return Arrays.asList(allowedExtensions).contains(fileExtension);
		}
		return false;
	}

	private String saveJobDescriptionFile(MultipartFile file, Long requestId, String globalId) throws IOException {

		logger.info("Saving Job Description File for requestId ID: {}", requestId);

		String fileName = file.getOriginalFilename();

		String directory = fileAttachmentPath + File.separator + requestId;

		try {
			Path dirPath = Paths.get(directory);
			if (!Files.exists(dirPath)) {
				Files.createDirectories(dirPath);
			}

			Path filePath = dirPath.resolve(fileName);
			file.transferTo(filePath.toFile());
			return filePath.toString();
		} catch (IOException e) {
			throw new RuntimeException("Failed to store file", e);
		}

	}

	@Override

	@Transactional(readOnly = true)
	public Map<String, Object> getAllJobRequests(int pageSize, int pageNumber) {

		try {
			Pageable pageable = PaginationUtils.createPageable(pageSize, pageNumber, "submissionDate");
			Page<ArtJobRequestEntity> page = artJobRequestDao.findAll(pageable);

			// Transform the content of the page into a List<Map<String, Object>>
			List<Map<String, Object>> jobrequests = page.getContent().stream().map(jobrequest -> {
				Map<String, Object> jobrequestMap = new HashMap<>();
				Optional<ArtUserEntity> userOptional = artUserDao
						.findUserByGlobalId(jobrequest.getArtUser().getGlobalId());
				String submissionBy = userOptional.map(user -> user.getFirstName() + " " + user.getLastName())
						.orElse("Unknown User");

				String departmentName = departmentDao
						.findDepartmentNameByDepartmentId(jobrequest.getDepartment().getDepartmentId());

				jobrequestMap.put("requestId", jobrequest.getRequestId());
				jobrequestMap.put("jobTitle", jobrequest.getJobTitle());
				jobrequestMap.put("jobGrade", jobrequest.getJobGrade());
				jobrequestMap.put("departmentName", departmentName);
				jobrequestMap.put("projectNames", jobrequest.getRequestedProjectNames());
				jobrequestMap.put("submissionDate", jobrequest.getSubmissionDate());
				jobrequestMap.put("submissionBy", submissionBy);
				jobrequestMap.put("status", jobrequest.getStatus());
				// Add other fields as needed

				return jobrequestMap;
			}).collect(Collectors.toList());

			// Prepare the response with pagination metadata

			Map<String, Object> response = new HashMap<>();
			response.put("content", jobrequests);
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
	public Map<String, Object> getJobRequestsByGlobalId(String globalId, int pageSize, int pageNumber) {

		try {
			Pageable paging = PaginationUtils.createPageable(pageSize, pageNumber, "submissionDate");
			logger.debug("Fetching job requests for globalId: '{}', page: {}, size: {}", globalId, pageNumber,
					pageSize);
			Page<ArtJobRequestEntity> page = artJobRequestDao.findBySubmittedBy(globalId, paging);
			if (page == null || page.isEmpty()) {
				logger.warn("No job requests found for globalId: '{}'", globalId);
			} else {
				logger.debug("Found {} job requests for globalId: '{}'", page.getSize(), globalId);
			}

			// Transform the content of the page into a List<Map<String, Object>>
			List<Map<String, Object>> jobrequests = page.getContent().stream().map(jobrequest -> {
				Map<String, Object> jobrequestMap = new HashMap<>();
				Optional<ArtUserEntity> userOptional = artUserDao
						.findUserByGlobalId(jobrequest.getArtUser().getGlobalId());
				String submissionBy = userOptional.map(user -> user.getFirstName() + " " + user.getLastName())
						.orElse("Unknown User");

				String departmentName = departmentDao
						.findDepartmentNameByDepartmentId(jobrequest.getDepartment().getDepartmentId());

				jobrequestMap.put("requestId", jobrequest.getRequestId());
				jobrequestMap.put("jobTitle", jobrequest.getJobTitle());
				jobrequestMap.put("jobGrade", jobrequest.getJobGrade());
				jobrequestMap.put("departmentName", departmentName);
				jobrequestMap.put("projectNames", jobrequest.getRequestedProjectNames());
				jobrequestMap.put("status", jobrequest.getStatus());
				jobrequestMap.put("submissionDate", jobrequest.getSubmissionDate());
				jobrequestMap.put("submissionBy", submissionBy);
				// Add other fields as needed

				return jobrequestMap;
			}).collect(Collectors.toList());

			// Prepare the response with pagination metadata

			Map<String, Object> response = new HashMap<>();
			response.put("content", jobrequests);
			response.put("currentPage", page.getNumber());
			response.put("pageSize", page.getSize());
			response.put("totalElements", page.getTotalElements());
			response.put("totalPages", page.getTotalPages());
			response.put("isLast", page.isLast());

			return response;
		} catch (Exception ex) {
			logger.error("Exception in getJobRequestsByGlobalId: {}", ex.getMessage(), ex);
			throw new RuntimeException("Error fetching job requests by globalId", ex);
		}

	}

	@Override

	public Attachments downloadAttachment(Long requestId) throws IOException {
		Optional<ArtJobRequestEntity> optionalArtJobRequestEntity = artJobRequestDao.findById(requestId);
		Attachments attachments = new Attachments();

		if (optionalArtJobRequestEntity.isPresent()) {
			ArtJobRequestEntity artJobRequestEntity = optionalArtJobRequestEntity.get();
			if (artJobRequestEntity.getFileAttachmentPath() != null) {
				File file = new File(artJobRequestEntity.getFileAttachmentPath());
				if (file.exists()) {
					try (InputStream inputStream = new FileInputStream(file)) {
						byte[] fileBytes = inputStream.readAllBytes();
						ByteArrayInputStream arrayInputStream = new ByteArrayInputStream(fileBytes);

						String mimeType = Files.probeContentType(file.toPath());
						String newFilename = file.getName();

						attachments.setFileName(newFilename);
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

	@Override

	@Transactional(readOnly = true)
	public Optional<Map<String, Object>> getJobRequestById(Long requestId) {
		try {
			logger.debug("Fetching job request with requestId: {}", requestId);

			Optional<ArtJobRequestEntity> jobRequestOptional = artJobRequestDao.findById(requestId);
			Optional<SkillsToCheckEntity> skillsOptional = skillsToCheckDao.findOptionalByRequestId(requestId);
			Optional<SuggestedPanelEntity> panelOptional = suggestedPanelDao.findOptionalByRequestId(requestId);

			if (jobRequestOptional.isPresent() && skillsOptional.isPresent() && panelOptional.isPresent()) {
				ArtJobRequestEntity jobRequest = jobRequestOptional.get();
				SkillsToCheckEntity skills = skillsOptional.get();
				SuggestedPanelEntity panel = panelOptional.get();
				List<String> rounds = roundsDao.findRoundTypesByRequestId(requestId);

				// Use the mapToResponse method to construct the response

				Map<String, Object> responseData = mapToResponse(jobRequest, skills, panel, rounds);

				return Optional.of(responseData);
			} else {
				logger.warn("Job request, skills, or panel not found for requestId: {}", requestId);
				return Optional.empty();
			}
		} catch (Exception ex) {
			logger.error("Exception in getJobRequestById: {}", ex.getMessage(), ex);
			throw new RuntimeException("Error fetching job request by requestId", ex);
		}
	}

	private Map<String, Object> mapToResponse(ArtJobRequestEntity jobRequest, SkillsToCheckEntity skills,
			SuggestedPanelEntity panel, List<String> rounds) {

		Optional<ArtUserEntity> userOptional = artUserDao.findUserByGlobalId(jobRequest.getArtUser().getGlobalId());
		String submissionBy = userOptional.map(user -> user.getFirstName() + " " + user.getLastName())
				.orElse("Unknown User");

		Map<String, Object> responseData = new HashMap<>();
		responseData.put("requestId", jobRequest.getRequestId());
		responseData.put("jobTitle", jobRequest.getJobTitle());
		responseData.put("submittedBy", submissionBy);
		responseData.put("submissionDate", jobRequest.getSubmissionDate());
		responseData.put("jobGrade", jobRequest.getJobGrade());
		responseData.put("jobLocation", jobRequest.getJobLocation());
		responseData.put("numberOfPositions", jobRequest.getNumberOfPositons());
		responseData.put("jobDescription", jobRequest.getJobDescription());
		responseData.put("status", jobRequest.getStatus());
		responseData.put("departmentName", jobRequest.getDepartment().getDepartmentName());
		responseData.put("projectNames", jobRequest.getRequestedProjectNames());
		responseData.put("yearsOfExperience", jobRequest.getYearsOfExperience());
		responseData.put("primarySkills", skills.getPrimarySkills());
		responseData.put("secondarySkills", skills.getSecondarySkills());
		responseData.put("panelMembers", panel.getEmailId());
		responseData.put("rounds", rounds);

		return responseData;
	}

	@Override

	public Optional<ArtJobRequestEntity> updateStatus(Long requestId, String status, String globalId) {
		List<String> userRoles = artUserRoleService.retrieveRolesByGlobalId(globalId);
		boolean isHR = userRoles.stream().anyMatch(role -> "HR".equalsIgnoreCase(role));

		if (!isHR) {
			logger.warn("User with globalId '{}' attempted to update status without HR role.", globalId);
			throw new IllegalArgumentException("Only users with the HR role can update the job request status.");
		}

		Optional<ArtJobRequestEntity> jobRequestOptional = artJobRequestDao.findById(requestId);
		if (jobRequestOptional.isPresent()) {
			ArtJobRequestEntity jobRequest = jobRequestOptional.get();
			jobRequest.setStatus(status);
			jobRequest.setUpdatedBy(globalId);
			jobRequest.setUpdatedDateTime(DateTimeUtils.getCurrentUtcDateTime());

			artJobRequestDao.save(jobRequest);
			return Optional.of(jobRequest);
		}

		return Optional.empty();
	}

	@Override

	@Transactional

	public boolean updateJobRequest(Long requestId, ArtJobRequest updatedJobRequest, MultipartFile jobDescriptionFile,
			String globalId) {

		logger.info("Starting update process for job request ID: {}", requestId);

		Long departmentId;

		if (updatedJobRequest.getDepartmentName() == null) {
			departmentId = artUserService.getDepartmentIdByGlobalId(globalId);
		} else {
			departmentId = departmentDao.findDepartmentIdByDepartmentName(updatedJobRequest.getDepartmentName());
		}

		String projectNames = String.join(",", updatedJobRequest.getProjectName());

		// Validate user role

		List<String> userRoles = artUserRoleService.retrieveRolesByGlobalId(globalId);
		boolean isHR = userRoles.stream().anyMatch(role -> "HR".equalsIgnoreCase(role));
		boolean isManager = userRoles.stream().anyMatch(role -> "Manager".equalsIgnoreCase(role));

		if (!isHR && !isManager) {
			logger.warn("User with globalId '{}' attempted to update a job request without permission.", globalId);
			throw new IllegalArgumentException("You do not have the necessary permissions to update a job request.");
		}

		// Fetch the existing job request

		Optional<ArtJobRequestEntity> jobRequestOptional = artJobRequestDao.findById(requestId);
		if (jobRequestOptional.isEmpty()) {
			logger.warn("Job request with ID {} not found.", requestId);
			return false;
		}

		ArtJobRequestEntity existingJobRequest = jobRequestOptional.get();

		// Ensure managers can only update their own job requests

		if (isManager && !existingJobRequest.getArtUser().getGlobalId().equals(globalId)) {
			logger.warn("Access denied for user with globalId '{}' on job request ID {}.", globalId, requestId);
			throw new IllegalArgumentException("You do not have the necessary permissions to update this job request.");
		}

		// Update fields of the job request

		existingJobRequest.setJobTitle(updatedJobRequest.getJobTitle());
		existingJobRequest.setJobGrade(updatedJobRequest.getJobGrade());
		existingJobRequest.setYearsOfExperience(updatedJobRequest.getYearsOfExperience());
		existingJobRequest.setJobDescription(updatedJobRequest.getJobDescription());
		DepartmentEntity department = departmentDao.findByDepartmentId(departmentId);
		existingJobRequest.setDepartment(department);
		existingJobRequest.setRequestedProjectNames(projectNames);
		existingJobRequest.setJobLocation(updatedJobRequest.getJobLocation());
		existingJobRequest.setNumberOfPositons(updatedJobRequest.getNumberOfPositions());
		existingJobRequest.setUpdatedBy(globalId);
		existingJobRequest.setUpdatedDateTime(DateTimeUtils.getCurrentUtcDateTime());

		String existingFilePath = existingJobRequest.getFileAttachmentPath();

		if (existingFilePath != null) {
			File existingFile = new File(existingFilePath);
			if (existingFile.exists()) {
				if (existingFile.delete()) {
					logger.info("Deleted existing file: {}", existingFilePath);
				} else {
					logger.warn("Failed to delete existing file: {}", existingFilePath);
					throw new RuntimeException("Failed to delete existing job description file.");
				}
			}
		}

		if (jobDescriptionFile != null && !jobDescriptionFile.isEmpty()) {

			// Save the new file and update the path

			try {
				String fullFilePath = saveJobDescriptionFile(jobDescriptionFile, requestId, globalId);
				existingJobRequest.setFileAttachmentPath(fullFilePath);
			} catch (IOException e) {
				logger.error("Error saving new job description file for request ID {}: {}", requestId, e.getMessage(),
						e);
				throw new RuntimeException("Failed to save job description file.", e);
			}
		} else {
			existingJobRequest.setFileAttachmentPath(null);
		}

		// Save the updated job request

		artJobRequestDao.save(existingJobRequest);

		logger.info("Successfully updated job request ID: {}", requestId);
		return true;
	}

	public List<Map<String, Object>> getDepartmentsOrderedByJobRequests() {
		List<Long> departmentIds = artJobRequestDao.findDepartmentIdsOrderedByJobRequests();
		List<Map<String, Object>> responseList = new ArrayList<>();

		for (Long departmentId : departmentIds) {
			Map<String, Object> jobRequestMap = new HashMap<>();
			String departmentName = departmentDao.findDepartmentNameByDepartmentId(departmentId);
			jobRequestMap.put("departmentName", departmentName);
			jobRequestMap.put("departmentId", departmentId);
			responseList.add(jobRequestMap);
		}

		return responseList;
	}

	public Page<JobRequestSummary> getJobRequestSummaryByDepartment(Long departmentId, int page, int size) {
		Pageable pageable = PaginationUtils.createPageable(size, page, "submissionDate"); // Create a Pageable object

		Page<ArtJobRequestEntity> jobRequestsPage = artJobRequestDao.findByRequestedDepartmetId(departmentId, pageable);

		// Count the number of "In-Process" job requests

		long jobRequestsInProcessCount = jobRequestsPage.stream()
				.filter(jobRequest -> "In-Process".equalsIgnoreCase(jobRequest.getStatus())).count();

		// Map the paginated job requests to JobRequestSummary

		Page<JobRequestSummary> summariesPage = jobRequestsPage.map(jobRequest -> {
			JobRequestSummary summary = new JobRequestSummary();
			summary.setRequestId(jobRequest.getRequestId());
			summary.setJobTitle(jobRequest.getJobTitle());
			summary.setJobGrade(jobRequest.getJobGrade());
			summary.setStatus(jobRequest.getStatus());
			summary.setProjectNames(jobRequest.getRequestedProjectNames());
			summary.setSubmissionDate(jobRequest.getSubmissionDate());
			summary.setSubmissionBy(jobRequest.getArtUser().getFirstName());

			// Count candidates applied

			int candidatesApplied = artCandidateDao.countByRequestId(jobRequest.getRequestId());
			summary.setCandidatesApplied(candidatesApplied);

			// Count candidates in interview process

			int interviewInProcess = artCandidateDao.countByRequestIdAndInterviewStatus(jobRequest.getRequestId(),
					"Interview In-Process");
			summary.setInterviewInProcess(interviewInProcess);

			// Count candidates offered

			int candidatesOffered = artCandidateDao.countByRequestIdAndInterviewStatus(jobRequest.getRequestId(),
					"Offered");
			summary.setCandidatesOffered(candidatesOffered);

			// Set the global "In-Process" job requests count

			summary.setJobRequestsInProcess((int) jobRequestsInProcessCount);

			return summary;
		});

		return summariesPage;
	}

	public Page<JobRequestSummary> searchJobRequests(String query, int page, int size) {
		Pageable pageable = PaginationUtils.createPageable(size, page, "submissionDate");

		// Perform the search

		Page<ArtJobRequestEntity> jobRequestsPage = artJobRequestDao.searchByQuery(query, pageable);

		// Map the paginated job requests to JobRequestSummary
		Page<JobRequestSummary> summariesPage = jobRequestsPage.map(jobRequest -> {

			JobRequestSummary summary = new JobRequestSummary();
			summary.setRequestId(jobRequest.getRequestId());
			summary.setJobTitle(jobRequest.getJobTitle());
			summary.setJobGrade(jobRequest.getJobGrade());
			summary.setStatus(jobRequest.getStatus());
			summary.setProjectNames(jobRequest.getRequestedProjectNames());
			summary.setSubmissionDate(jobRequest.getSubmissionDate());
			summary.setDepartmentName(jobRequest.getDepartment().getDepartmentName());
			summary.setSubmissionBy(jobRequest.getArtUser().getFirstName());

			return summary;
		});

		return summariesPage;
	}

	@Override

	public Map<String, Object> searchJobRequestsInDashboard(String query, int page, int size, String globalId) {
		List<String> userRoles = artUserRoleService.retrieveRolesByGlobalId(globalId);
		boolean isHR = userRoles.stream().anyMatch(role -> "HR".equalsIgnoreCase(role));
		boolean isManager = userRoles.stream().anyMatch(role -> "Manager".equalsIgnoreCase(role));

		Pageable pageable = PaginationUtils.createPageable(size, page, "submissionDate");

		Map<String, Object> departmentWiseResults = new HashMap<>();

		if (isHR) {
			// HR can search across all departments

			List<Long> departmentIds = artJobRequestDao.findDepartmentIdsOrderedByJobRequests();
			for (Long departmentId : departmentIds) {
				Page<ArtJobRequestEntity> jobRequestsPage = artJobRequestDao.searchByQueryAndDepartment(query,
						departmentId, pageable);
				departmentWiseResults.put(departmentDao.findDepartmentNameByDepartmentId(departmentId),
						mapToJobRequestSummaryPage(jobRequestsPage));
			}
		} else if (isManager) {
			// Manager can search only within their department

			Long departmentId = artUserService.getDepartmentIdByGlobalId(globalId);
			Page<ArtJobRequestEntity> jobRequestsPage = artJobRequestDao.searchByQueryAndDepartment(query, departmentId,
					pageable);
			departmentWiseResults.put(departmentDao.findDepartmentNameByDepartmentId(departmentId),
					mapToJobRequestSummaryPage(jobRequestsPage));
		} else {
			throw new IllegalArgumentException("Access denied. You do not have permission to search job requests.");
		}

		return departmentWiseResults;
	}

	private Page<JobRequestSummary> mapToJobRequestSummaryPage(Page<ArtJobRequestEntity> jobRequestsPage) {
		return jobRequestsPage.map(jobRequest -> {
			JobRequestSummary summary = new JobRequestSummary();
			summary.setRequestId(jobRequest.getRequestId());
			summary.setJobTitle(jobRequest.getJobTitle());
			summary.setJobGrade(jobRequest.getJobGrade());
			summary.setStatus(jobRequest.getStatus());
			summary.setProjectNames(jobRequest.getRequestedProjectNames());
			summary.setSubmissionDate(jobRequest.getSubmissionDate());
			summary.setDepartmentName(jobRequest.getDepartment().getDepartmentName());
			summary.setSubmissionBy(jobRequest.getArtUser().getFirstName());
			
			long jobRequestsInProcessCount = jobRequestsPage.stream()
					.filter(jobrequest -> "In-Process".equalsIgnoreCase(jobrequest.getStatus())).count();

			
			int candidatesApplied = artCandidateDao.countByRequestId(jobRequest.getRequestId());
			summary.setCandidatesApplied(candidatesApplied);

			// Count candidates in interview process

			int interviewInProcess = artCandidateDao.countByRequestIdAndInterviewStatus(jobRequest.getRequestId(),
					"Interview In-Process");
			summary.setInterviewInProcess(interviewInProcess);

			// Count candidates offered

			int candidatesOffered = artCandidateDao.countByRequestIdAndInterviewStatus(jobRequest.getRequestId(),
					"Offered");
			summary.setCandidatesOffered(candidatesOffered);

			// Set the global "In-Process" job requests count

			summary.setJobRequestsInProcess((int) jobRequestsInProcessCount);

			
			return summary;
		});
	}

}
