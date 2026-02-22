package com.arrow.gc.recruitrak.dao;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.arrow.gc.recruitrak.entity.SkillsToCheckEntity;


public interface SkillsToCheckDao extends JpaRepository<SkillsToCheckEntity, Long> {

    SkillsToCheckEntity findByRequestId(Long request_id);

    @Query("SELECT s FROM SkillsToCheckEntity s WHERE s.requestId = :requestId")
    Optional<SkillsToCheckEntity> findOptionalByRequestId(@Param("requestId") Long requestId);
}
