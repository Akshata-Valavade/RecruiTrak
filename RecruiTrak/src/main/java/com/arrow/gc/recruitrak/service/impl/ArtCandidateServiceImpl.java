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
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.hibernate.exception.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.arrow.gc.recruitrak.constants.Constants;
import com.arrow.gc.recruitrak.dao.ArtCandidateDao;
import com.arrow.gc.recruitrak.dao.ArtJobRequestDao;
import com.arrow.gc.recruitrak.dao.ArtUserDao;
import com.arrow.gc.recruitrak.dao.FeedbackDao;
import com.arrow.gc.recruitrak.entity.ArtCandidateEntity;
import com.arrow.gc.recruitrak.entity.ArtJobRequestEntity;
import com.arrow.gc.recruitrak.entity.ArtUserEntity;
import com.arrow.gc.recruitrak.entity.FeedbackEntity;
import com.arrow.gc.recruitrak.model.ArtCandidate;
import com.arrow.gc.recruitrak.model.Attachments;
import com.arrow.gc.recruitrak.model.CandidateFeedback;
import com.arrow.gc.recruitrak.model.RoundFeedback;
import com.arrow.gc.recruitrak.model.SearchCandidate;
import com.arrow.gc.recruitrak.service.ArtCandidateService;
import com.arrow.gc.recruitrak.util.DateTimeUtils;
import com.arrow.gc.recruitrak.util.PaginationUtils;

@Service

public class ArtCandidateServiceImpl implements ArtCandidateService {

	@Value("${resume.file.path}")
	private String resumeFilePath;

	private final ArtCandidateDao artCandidateDao;
	private final ArtUserDao artUserDao;
	private final ArtJobRequestDao artJobRequestDao;

	private FeedbackDao feedbackDao;

	private static final Logger logger = LoggerFactory.getLogger(ArtCandidateServiceImpl.class);

	public ArtCandidateServiceImpl(ArtCandidateDao artCandidateDao, ArtUserDao artUserDao,
			ArtJobRequestDao artJobRequestDao, FeedbackDao feedbackDao) {
		this.artCandidateDao = artCandidateDao;
		this.artUserDao = artUserDao;
		this.artJobRequestDao = artJobRequestDao;
		this.feedbackDao = feedbackDao;
	}

	@Override

	@Transactional

	public void save(ArtCandidate artCandidate, MultipartFile resumeFile, String globalId) {

		try {
			if (!isValidResumeFile(resumeFile)) {
				String errorMsg = "Invalid file format. Only PDF, DOC, DOCX, TXT, and RTF files are allowed.";
				logger.error(errorMsg);
				throw new IllegalArgumentException(errorMsg);
			}

			// Generate a temporary path for the resume file

			Long requestId = artCandidate.getRequestId();
			String tempResumeFilePath = generateTempResumePath(requestId);

			ArtCandidateEntity candidateEntity = new ArtCandidateEntity();
			candidateEntity.setCandidateName(artCandidate.getCandidateName());
			candidateEntity.setCandidateEmailId(artCandidate.getCandidateEmailId());
			candidateEntity.setSkills(artCandidate.getSkills());
			candidateEntity.setReferralSource(artCandidate.getReferralSource());
			candidateEntity.setAddress(artCandidate.getAddress());
			candidateEntity.setRequestId(requestId);
			candidateEntity.setExperience(artCandidate.getExperience());
			candidateEntity.setInterviewStatus("Applied");
			candidateEntity.setUploadedBy(globalId);
			candidateEntity.setUpdatedBy(globalId);
			LocalDateTime currentUtcDateTime = DateTimeUtils.getCurrentUtcDateTime();
			candidateEntity.setUploadedDate(currentUtcDateTime);
			candidateEntity.setUpdatedDateTime(currentUtcDateTime);
			candidateEntity.setResumePath(tempResumeFilePath);

			try {
				// Save the candidate entity with the temporary resume path

				artCandidateDao.save(candidateEntity);
			} catch (DataIntegrityViolationException ex) {
				// Check for unique constraint violation

				if (ex.getCause() instanceof ConstraintViolationException) {
					String errorMessage = "Candidate already exists with this email ID.";
					logger.error(errorMessage);
					throw new IllegalArgumentException(errorMessage);
				}
				throw ex; // Re-throw other exceptions

			}

			Long candidateId = candidateEntity.getCandidateId();

			// Save the actual resume file and update the path

			String actualResumeFilePath = saveResumeFile(resumeFile, candidateId);
			candidateEntity.setResumePath(actualResumeFilePath);

			// Save the updated candidate entity with the actual resume path

			artCandidateDao.save(candidateEntity);

			logger.info("Candidate saved successfully with ID: {}", candidateId);

		} catch (IllegalArgumentException e) {
			logger.error("Error saving candidate: {}", e.getMessage());
			throw e;
		} catch (Exception e) {
			logger.error("Error saving candidate: {}", e.getMessage());
			throw new RuntimeException("Failed to save candidate", e);
		}
	}

	private String generateTempResumePath(Long requestId) {
		return resumeFilePath + File.separator + requestId + File.separator + "temp_resume";
	}

	private String saveResumeFile(MultipartFile resumeFile, Long candidateId) {
		logger.info("Saving resume for candidate ID: {}", candidateId);

		String directory = resumeFilePath + File.separator + candidateId;
		String fileName = resumeFile.getOriginalFilename();

		try {
			Path dirPath = Paths.get(directory);
			if (!Files.exists(dirPath)) {
				Files.createDirectories(dirPath);
			}

			Path filePath = dirPath.resolve(fileName);
			resumeFile.transferTo(filePath.toFile());
			return filePath.toString();
		} catch (IOException e) {
			throw new RuntimeException("Failed to store file", e);
		}
	}

	private boolean isValidResumeFile(MultipartFile resumeFile) {
		String[] allowedExtensions = { "pdf", "doc", "docx", "txt", "rtf" };
		String fileName = resumeFile.getOriginalFilename();
		logger.debug("File name: {}", fileName);
		if (fileName != null && fileName.contains(".")) {
			String fileExtension = fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
			logger.debug("File extension: {}", fileExtension);
			return Arrays.asList(allowedExtensions).contains(fileExtension);
		}
		return false;
	}

	@Override

	@Transactional(readOnly = true)
	public Page<ArtCandidateEntity> getAllCandidates(int pageSize, int pageNumber) {
		logger.debug("Fetching all candidates with pageSize: {}, pageNumber: {}", pageSize, pageNumber);
		Pageable pageable = PaginationUtils.createPageable(pageSize, pageNumber, "uploadedDate");
		Page<ArtCandidateEntity> page = artCandidateDao.findAll(pageable);
		return page;
	}

	@Override

	@Transactional(readOnly = true)
	public Optional<Map<String, Object>> getCandidateWithUserDetailsById(Long candidateId, String globalId) {
		logger.debug("Fetching candidate with ID: {}", candidateId);
		try {
			Optional<ArtCandidateEntity> candidateOptional = artCandidateDao.findById(candidateId);

			if (candidateOptional.isPresent()) {
				ArtCandidateEntity candidate = candidateOptional.get();
				Optional<ArtUserEntity> userOptional = artUserDao.findUserByGlobalId(candidate.getUploadedBy());
				String uploadedByName = userOptional.map(user -> user.getFirstName() + " " + user.getLastName())
						.orElse("Unknown User");

				Map<String, Object> responseData = new HashMap<>();
				responseData.put("candidateId", candidate.getCandidateId());
				responseData.put("candidateName", candidate.getCandidateName());
				responseData.put("emailId", candidate.getCandidateEmailId());
				responseData.put("skills", candidate.getSkills());
				responseData.put("address", candidate.getAddress());
				responseData.put("referralSource", candidate.getReferralSource());
				responseData.put("requestId", candidate.getRequestId());
				responseData.put("uploadedBy", uploadedByName);
				responseData.put("experience", candidate.getExperience());
				responseData.put("uploadedDate", candidate.getUploadedDate());
				responseData.put("interviewStatus", candidate.getInterviewStatus());
				responseData.put("reasonOfRejection", candidate.getReasonOfRejection());

				return Optional.of(responseData);
			}

			return Optional.empty();
		} catch (Exception e) {
			logger.error("Error fetching candidate with ID: {}", candidateId, e);
			throw new RuntimeException("Failed to fetch candidate with ID: " + candidateId, e);
		}
	}

	@Override

	public Attachments downloadAttachment(Long candidateId) throws IOException {
		Optional<ArtCandidateEntity> optionalArtCandidateEntity = artCandidateDao.findById(candidateId);
		Attachments attachments = new Attachments();

		if (optionalArtCandidateEntity.isPresent()) {
			ArtCandidateEntity artCandidateEntity = optionalArtCandidateEntity.get();
			if (artCandidateEntity.getResumePath() != null) {
				File file = new File(artCandidateEntity.getResumePath());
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

	@Transactional(readOnly = true)
	public Page<ArtCandidateEntity> getCandidatesByRequestId(Long requestId, int pageSize, int pageNumber) {
		Pageable pageable = PaginationUtils.createPageable(pageSize, pageNumber, "uploadedDate");
		Page<ArtCandidateEntity> page = artCandidateDao.findByRequestId(requestId, pageable);
		return page;
	}

	public Page<ArtCandidateEntity> getCandidatesByInterviewStatusAndRequestId(String interviewStatus, Long requestId,
			int pageNumber, int pageSize) {
		// Fetch candidates with the given interview status and requestId
		Pageable pageable = PaginationUtils.createPageable(pageSize, pageNumber, "candidateId");
		Page<ArtCandidateEntity> page = artCandidateDao.findByInterviewStatusAndRequestId(interviewStatus, requestId,
				pageable);
		return page;
	}

	@Override

	public boolean updateStatus(Long candidateId, String status, String globalId, String reason) {
		Optional<ArtCandidateEntity> candidateOptional = artCandidateDao.findById(candidateId);

		if (candidateOptional.isPresent()) {
			ArtCandidateEntity candidate = candidateOptional.get();
			Long requestId = candidate.getRequestId();
			Optional<ArtJobRequestEntity> optionalArtJobRequestEntity = artJobRequestDao.findById(requestId);
			ArtJobRequestEntity request = optionalArtJobRequestEntity.get();
			logger.info(globalId);
			logger.info(request.getArtUser().getGlobalId());
			logger.info(status);

			if ("Shortlisted".equals(status) || "Interviewed".equals(status) || "Rejected".equals(status)
					|| "Scheduled".equals(status) || "Interview In-Process".equals(status) || "Offered".equals(status)
					|| "Rejected".equals(status)) {
				candidate.setInterviewStatus(status);
				candidate.setReasonOfRejection(reason);
				candidate.setUpdatedBy(globalId);
				candidate.setUpdatedDateTime(DateTimeUtils.getCurrentUtcDateTime());
				artCandidateDao.save(candidate);
				return true;
			}
		}
		return false;
	}

	@Override

	@Transactional

	public boolean updateCandidate(Long candidateId, ArtCandidate artCandidate, MultipartFile resumeFile,
			String globalId) {
		Optional<ArtCandidateEntity> candidateOptional = artCandidateDao.findById(candidateId);

		if (candidateOptional.isPresent()) {
			ArtCandidateEntity candidateEntity = candidateOptional.get();
			candidateEntity.setCandidateName(artCandidate.getCandidateName());
			candidateEntity.setCandidateEmailId(artCandidate.getCandidateEmailId());
			candidateEntity.setSkills(artCandidate.getSkills());
			candidateEntity.setAddress(artCandidate.getAddress());
			candidateEntity.setReferralSource(artCandidate.getReferralSource());
			candidateEntity.setExperience(artCandidate.getExperience());
			candidateEntity.setUpdatedBy(globalId);
			candidateEntity.setUpdatedDateTime(DateTimeUtils.getCurrentUtcDateTime());

			if (resumeFile != null && !resumeFile.isEmpty()) {
				String existingFilePath = candidateEntity.getResumePath();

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
				String resumeFilePath = saveResumeFile(resumeFile, candidateId);
				candidateEntity.setResumePath(resumeFilePath);
			}

			artCandidateDao.save(candidateEntity);
			return true;
		}

		return false;
	}

	public List<CandidateFeedback> getCandidatesWithFeedback(Long requestId) {
		// Step 1: Fetch candidates by requestId and filter by interview status

		List<ArtCandidateEntity> candidates = artCandidateDao.findByRequestId(requestId).stream()
				.filter(candidate -> "Interview In-Process".equals(candidate.getInterviewStatus())
						|| "Rejected".equals(candidate.getInterviewStatus())
						|| "Offered".equals(candidate.getInterviewStatus()))
				.collect(Collectors.toList());

		// Step 2: Fetch all feedbacks for the given requestId

		List<FeedbackEntity> allFeedbacks = feedbackDao.findByRequestId(requestId);

		// Step 3: Group feedbacks by candidateId

		Map<Long, List<FeedbackEntity>> feedbacksByCandidate = allFeedbacks.stream()
				.collect(Collectors.groupingBy(FeedbackEntity::getCandidateId));

		// Step 4: Map candidates to their feedback

		return candidates.stream().map(candidate -> {
			// Get feedbacks for the current candidate

			List<FeedbackEntity> candidateFeedbacks = feedbacksByCandidate.getOrDefault(candidate.getCandidateId(),
					List.of());

			// Group feedbacks by roundType

			List<RoundFeedback> roundFeedbacks = candidateFeedbacks.stream()
					.collect(Collectors.groupingBy(FeedbackEntity::getRoundType)) // Group by round type

					.entrySet().stream().map(entry -> new RoundFeedback(entry.getKey(), entry.getValue())) // Map to
																											// RoundFeedback

					.collect(Collectors.toList());

			// Return CandidateFeedback with all round feedbacks grouped together

			return new CandidateFeedback(candidate.getCandidateId(), candidate.getCandidateName(),
					candidate.getInterviewStatus(), candidate.getReasonOfRejection(), roundFeedbacks

			);
		}).collect(Collectors.toList());
	}

	@Override

	public Page<SearchCandidate> searchCandidates(String query, int page, int size) {
		Pageable pageable = PaginationUtils.createPageable(size, page, "uploadedDate");

		Page<SearchCandidate> candidateSearchPage = artCandidateDao.searchCandidates(query, pageable);

		// Map the paginated candidates to SearchCandidate

		Page<SearchCandidate> summariesPage = candidateSearchPage.map(candidateSearch -> {
			SearchCandidate summary = new SearchCandidate();
			summary.setCandidateId(candidateSearch.getCandidateId());
			summary.setCandidateName(candidateSearch.getCandidateName());
			summary.setCandidateEmailId(candidateSearch.getCandidateEmailId());
			summary.setExperience(candidateSearch.getExperience());
			summary.setSkills(candidateSearch.getSkills());
			summary.setInterviewStatus(candidateSearch.getInterviewStatus());
			summary.setUploadedDate(candidateSearch.getUploadedDate());

			return summary;
		});

		return summariesPage;
	}

}
