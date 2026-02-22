package com.arrow.gc.recruitrak.dao;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.arrow.gc.recruitrak.entity.ScheduleInterviewEntity;
import com.arrow.gc.recruitrak.model.ScheduledInterviewSearch;

public interface ScheduleInterviewDao extends JpaRepository<ScheduleInterviewEntity, Long> {

	@Query("SELECT s FROM ScheduleInterviewEntity s WHERE s.ArtCandidate.candidateId = :candidateId ORDER BY s.interviewId ASC")
	List<ScheduleInterviewEntity> findByCandidateIdOrderByInterviewId(@Param("candidateId") Long candidateId);

	@Query("SELECT i FROM ScheduleInterviewEntity i WHERE i.interviewId = :interviewId AND i.roundType = :roundType")
	Optional<ScheduleInterviewEntity> findByInterviewIdAndRoundType(@Param("interviewId") Long interviewId,
			@Param("roundType") String roundType

	);

	@Query("SELECT s FROM ScheduleInterviewEntity s WHERE s.attendees LIKE %:emailId%")
	Page<ScheduleInterviewEntity> findByAttendeesContaining(@Param("emailId") String emailId, Pageable pageable);

	@Query("SELECT s FROM ScheduleInterviewEntity s " + "WHERE s.requestId = :requestId "
			+ "AND s.interviewId = (SELECT MAX(sub.interviewId) " + "FROM ScheduleInterviewEntity sub "
			+ "WHERE sub.requestId = :requestId " + "AND sub.ArtCandidate.candidateId = s.ArtCandidate.candidateId)")
	Page<ScheduleInterviewEntity> findLatestInterviewsByRequestId(@Param("requestId") Long requestId,
			Pageable pageable);

	@Query("SELECT s FROM ScheduleInterviewEntity s WHERE s.ArtCandidate.candidateId = :candidateId")
	ScheduleInterviewEntity findByCandidateId(@Param("candidateId") Long candidateId);

	ScheduleInterviewEntity findByInterviewId(Long interviewId);

	@Query("SELECT c FROM ScheduleInterviewEntity c " + "JOIN c.ArtUser u " + "JOIN c.ArtCandidate a "
			+ "WHERE (:query IS NULL OR "
			+ "LOWER(TO_CHAR(c.interviewDateTime, 'MON DD, YYYY')) LIKE LOWER(CONCAT('%', :query, '%')) OR "
			+ "CAST(c.interviewId AS string) LIKE CONCAT('%', :query, '%') OR "
			+ "LOWER(c.roundType) LIKE LOWER(CONCAT('%', :query, '%')) OR "
			+ "LOWER(u.firstName) LIKE LOWER(CONCAT('%', :query, '%')) OR "
			+ "LOWER(u.lastName) LIKE LOWER(CONCAT('%', :query, '%')) OR "
			+ "LOWER(c.attendees) LIKE LOWER(CONCAT('%', :query, '%')) OR "
			+ "LOWER(c.status) LIKE LOWER(CONCAT('%', :query, '%')) OR "
			+ "LOWER(a.candidateName) LIKE LOWER(CONCAT('%', :query, '%'))) " + "ORDER BY c.interviewDateTime DESC")
	Page<ScheduleInterviewEntity> searchInterviews(@Param("query") String query, Pageable pageable);

	@Query("SELECT c FROM ScheduleInterviewEntity c " + "JOIN c.ArtUser u " + "JOIN c.ArtCandidate a "
			+ "WHERE c.attendees LIKE CONCAT('%', :emailId, '%') AND " + "(:query IS NULL OR "
			+ "LOWER(TO_CHAR(c.interviewDateTime, 'MON DD, YYYY')) LIKE LOWER(CONCAT('%', :query, '%')) OR "
			+ "CAST(c.interviewId AS string) LIKE CONCAT('%', :query, '%') OR "
			+ "LOWER(c.roundType) LIKE LOWER(CONCAT('%', :query, '%')) OR "
			+ "LOWER(u.firstName) LIKE LOWER(CONCAT('%', :query, '%')) OR "
			+ "LOWER(u.lastName) LIKE LOWER(CONCAT('%', :query, '%')) OR "
			+ "LOWER(c.attendees) LIKE LOWER(CONCAT('%', :query, '%')) OR "
			+ "LOWER(c.status) LIKE LOWER(CONCAT('%', :query, '%')) OR "
			+ "LOWER(a.candidateName) LIKE LOWER(CONCAT('%', :query, '%'))) " + "ORDER BY c.interviewDateTime DESC")
	Page<ScheduleInterviewEntity> searchInterviewsForPanel(@Param("emailId") String emailId,
			@Param("query") String query, Pageable pageable);

	@Query("SELECT s FROM ScheduleInterviewEntity s WHERE s.status = :status AND s.attendees LIKE %:attendee%")
	List<ScheduleInterviewEntity> findByStatusAndAttendee(@Param("status") String status,
			@Param("attendee") String attendee);

	@Query("SELECT s FROM ScheduleInterviewEntity s WHERE s.status = 'Completed' AND s.attendees LIKE %:attendee% AND s.interviewId = (SELECT MAX(s2.interviewId) FROM ScheduleInterviewEntity s2 WHERE s2.status = 'Completed' AND s2.attendees LIKE %:attendee%)")
	ScheduleInterviewEntity findLatestCompletedInterviewByAttendee(@Param("attendee") String attendee);

}
