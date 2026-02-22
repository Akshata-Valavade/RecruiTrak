package com.arrow.gc.recruitrak.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.arrow.gc.recruitrak.entity.RoundsEntity;

public interface RoundsDao extends JpaRepository<RoundsEntity, Long>  {
	
	@Query("SELECT r.roundType FROM RoundsEntity r WHERE r.requestId = :requestId ORDER BY r.roundId ASC")
    List<String> findRoundTypesByRequestId(Long requestId);

	List<RoundsEntity> findByRequestId(Long requestId);

}
