package com.arrow.gc.recruitrak.dao;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.arrow.gc.recruitrak.entity.ArtCandidateEntity;
import com.arrow.gc.recruitrak.model.SearchCandidate;

public interface ArtCandidateDao extends JpaRepository<ArtCandidateEntity, Long> {
	Page<ArtCandidateEntity> findAll(Pageable pageable);

	Page<ArtCandidateEntity> findByRequestId(Long requestId, Pageable pageable);

	@Query("SELECT c.candidateName FROM ArtCandidateEntity c WHERE c.candidateId = :candidateId")
	String findCandidateNameById(Long candidateId);

	Page<ArtCandidateEntity> findByInterviewStatusAndRequestId(String interviewStatus, Long requestId,
			Pageable pageable);

	int countByRequestId(Long requestId); // Count candidates applied for a job request

	int countByRequestIdAndInterviewStatus(Long requestId, String interviewStatus); // Count candidates by interview
																					// status

	List<ArtCandidateEntity> findByRequestId(Long requestId);

	@Query("SELECT new com.arrow.gc.recruitrak.model.SearchCandidate(c.candidateId, c.candidateName, c.candidateEmailId, c.experience, c.skills, c.uploadedDate, c.interviewStatus) "
			+ "FROM ArtCandidateEntity c " + "WHERE (:query IS NULL OR "
			+ "CAST(c.candidateId AS string) LIKE CONCAT('%', :query, '%') OR "
			+ "LOWER(c.candidateName) LIKE LOWER(CONCAT('%', :query, '%')) OR "
			+ "LOWER(c.candidateEmailId) LIKE LOWER(CONCAT('%', :query, '%')) OR "
			+ "CAST(c.experience AS string) LIKE CONCAT('%', :query, '%') OR "
			+ "LOWER(c.skills) LIKE LOWER(CONCAT('%', :query, '%')) OR "
			+ "LOWER(c.interviewStatus) LIKE LOWER(CONCAT('%', :query, '%')) OR "
			+ "LOWER(TO_CHAR(c.uploadedDate, 'MON DD, YYYY')) LIKE LOWER(CONCAT('%', :query, '%')))")
	Page<SearchCandidate> searchCandidates(@Param("query") String query, Pageable pageable);

	ArtCandidateEntity findByCandidateId(Long candidateId);

}
