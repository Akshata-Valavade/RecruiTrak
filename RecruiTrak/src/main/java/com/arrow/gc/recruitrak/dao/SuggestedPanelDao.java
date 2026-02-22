package com.arrow.gc.recruitrak.dao;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.arrow.gc.recruitrak.entity.SkillsToCheckEntity;
import com.arrow.gc.recruitrak.entity.SuggestedPanelEntity;

public interface SuggestedPanelDao extends JpaRepository<SuggestedPanelEntity, Long> {
	
	 @Query("SELECT s FROM SuggestedPanelEntity s WHERE s.requestId = :requestId")
	 List<SuggestedPanelEntity> findPanelsByRequestId(@Param("requestId") Long requestId);


	SuggestedPanelEntity findByRequestId(Long requestId);
	
	
	@Query("SELECT s FROM SuggestedPanelEntity s WHERE s.requestId = :requestId")
    Optional<SuggestedPanelEntity> findOptionalByRequestId(@Param("requestId") Long requestId);


}
