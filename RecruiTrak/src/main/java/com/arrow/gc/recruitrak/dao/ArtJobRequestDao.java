package com.arrow.gc.recruitrak.dao;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.arrow.gc.recruitrak.entity.ArtJobRequestEntity;
import com.arrow.gc.recruitrak.entity.DepartmentEntity;

public interface ArtJobRequestDao extends JpaRepository<ArtJobRequestEntity, Long> {

	Optional<ArtJobRequestEntity> findById(Long requestId);

	Page<ArtJobRequestEntity> findAll(Pageable pageable);

	@Query("SELECT jr FROM ArtJobRequestEntity jr WHERE jr.ArtUser.globalId IN :globalId")
	Page<ArtJobRequestEntity> findBySubmittedBy(String globalId, Pageable pageable);

	@Query("SELECT d.departmentId " + "FROM ArtJobRequestEntity j " + "JOIN j.department d "
			+ "GROUP BY d.departmentId " + "ORDER BY COUNT(j.requestId) DESC")
	List<Long> findDepartmentIdsOrderedByJobRequests();

	@Query("SELECT jr FROM ArtJobRequestEntity jr WHERE jr.department.departmentId IN :departmentId")
	Page<ArtJobRequestEntity> findByRequestedDepartmetId(Long departmentId, Pageable pageable);

	@Query(value = "SELECT j FROM ArtJobRequestEntity j " + "JOIN j.ArtUser u " + "JOIN j.department d "
			+ "WHERE (LOWER(TO_CHAR(j.submissionDate, 'MON DD, YYYY')) LIKE LOWER(CONCAT('%', :query, '%')) "
			+ "OR LOWER(d.departmentName) LIKE LOWER(CONCAT('%', :query, '%')) "
			+ "OR CAST(j.requestId AS string) LIKE CONCAT('%', :query, '%') "
			+ "OR LOWER(j.jobTitle) LIKE LOWER(CONCAT('%', :query, '%')) "
			+ "OR LOWER(j.jobGrade) LIKE LOWER(CONCAT('%', :query, '%')) "
			+ "OR LOWER(j.status) LIKE LOWER(CONCAT('%', :query, '%')) "
			+ "OR LOWER(j.requestedProjectNames) LIKE LOWER(CONCAT('%', :query, '%')) "
			+ "OR LOWER(u.firstName) LIKE LOWER(CONCAT('%', :query, '%')) "
			+ "OR LOWER(u.lastName) LIKE LOWER(CONCAT('%', :query, '%')))")
	Page<ArtJobRequestEntity> searchByQuery(@Param("query") String query, Pageable pageable);

	@Query(value = "SELECT j FROM ArtJobRequestEntity j " + "JOIN j.ArtUser u " + "JOIN j.department d "
			+ "WHERE (LOWER(TO_CHAR(j.submissionDate, 'MON DD, YYYY')) LIKE LOWER(CONCAT('%', :query, '%')) "
			+ "OR LOWER(d.departmentName) LIKE LOWER(CONCAT('%', :query, '%')) "
			+ "OR CAST(j.requestId AS string) LIKE CONCAT('%', :query, '%') "
			+ "OR LOWER(j.jobTitle) LIKE LOWER(CONCAT('%', :query, '%')) "
			+ "OR LOWER(j.jobGrade) LIKE LOWER(CONCAT('%', :query, '%')) "
			+ "OR LOWER(j.status) LIKE LOWER(CONCAT('%', :query, '%')) "
			+ "OR LOWER(j.requestedProjectNames) LIKE LOWER(CONCAT('%', :query, '%')) "
			+ "OR LOWER(u.firstName) LIKE LOWER(CONCAT('%', :query, '%')) "
			+ "OR LOWER(u.lastName) LIKE LOWER(CONCAT('%', :query, '%'))) " + "AND d.departmentId = :departmentId")
	Page<ArtJobRequestEntity> searchByQueryAndDepartment(@Param("query") String query,
			@Param("departmentId") Long departmentId, Pageable pageable);

}
