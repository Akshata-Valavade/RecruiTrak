package com.arrow.gc.recruitrak.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.arrow.gc.recruitrak.entity.FeedbackEntity;

public interface FeedbackDao extends JpaRepository<FeedbackEntity, Long>  {

//	Optional<FeedbackEntity> findFirstByCandidateId(Long candidateId);
	
	@Query("SELECT f FROM FeedbackEntity f WHERE f.interviewId = :interviewId")
    List<FeedbackEntity> findByInterviewId(
        @Param("interviewId") Long interviewId);
	


	List<FeedbackEntity> findByCandidateIdAndRequestId(Long candidateId, Long requestId);



	List<FeedbackEntity> findByRequestId(Long requestId);

}
