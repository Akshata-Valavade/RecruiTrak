package com.arrow.gc.recruitrak.service;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import com.arrow.gc.recruitrak.entity.ArtCandidateEntity;
import com.arrow.gc.recruitrak.model.ArtCandidate;
import com.arrow.gc.recruitrak.model.Attachments;
import com.arrow.gc.recruitrak.model.CandidateFeedback;
import com.arrow.gc.recruitrak.model.SearchCandidate;

public interface ArtCandidateService {

	void save(ArtCandidate artCandidate, MultipartFile resumeFile, String globalId);

	Page<ArtCandidateEntity> getAllCandidates(int pageSize, int pageNumber);


	Attachments downloadAttachment(Long candidateId) throws FileNotFoundException, IOException, NoSuchAlgorithmException;

	boolean updateStatus(Long candidateId, String status, String globalId, String reason);

	Optional<Map<String, Object>> getCandidateWithUserDetailsById(Long candidateId, String globalId);

	Page<ArtCandidateEntity> getCandidatesByRequestId(Long requestId, int pageSize, int pageNumber);

	boolean updateCandidate(Long candidateId, ArtCandidate artCandidate, MultipartFile resumeFile, String globalId);

	Page<ArtCandidateEntity> getCandidatesByInterviewStatusAndRequestId(String string, Long requestId, int pageNumber,
			int pageSize);

	List<CandidateFeedback> getCandidatesWithFeedback(Long requestId);

//	Page<SearchCandidate> searchCandidates(String query, Pageable pageable);

	Page<SearchCandidate> searchCandidates(String query, int pageNumber, int pageSize);

}
