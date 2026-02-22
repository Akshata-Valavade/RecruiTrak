
package com.arrow.gc.recruitrak.dao;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.arrow.gc.recruitrak.entity.ArtUserEntity;

public interface ArtUserDao extends JpaRepository<ArtUserEntity, Long> {
	ArtUserEntity findByGlobalId(String globalId);

	boolean existsByGlobalIdAndPassword(String globalId, String password);

	Optional<ArtUserEntity> findUserByGlobalId(String submittedBy);

	Optional<ArtUserEntity> findByEmailId(String emailId);

	@Query("SELECT a.emailId FROM ArtUserEntity a WHERE a.globalId = :globalId")
	String findEmailIdByGlobalId(@Param("globalId") String globalId);

	@Query("SELECT a.department.departmentId FROM ArtUserEntity a WHERE a.globalId = :globalId")
	Long findDepartmentIdByGlobalId(String globalId);

	// Fetch email IDs of users in the same department with the role "Panel Member"
	@Query("SELECT u.emailId FROM ArtUserEntity u JOIN u.userRoles r WHERE u.department.departmentId = :departmentId AND r.roleName = 'panel'")
	List<String> findPanelMemberEmailsByDepartmentId(Long departmentId);

	@Query("SELECT u.globalId FROM ArtUserEntity u WHERE "
			+ "LOWER(u.firstName) LIKE LOWER(CONCAT('%', :name, '%')) OR "
			+ "LOWER(u.lastName) LIKE LOWER(CONCAT('%', :name, '%'))")
	String findGlobalIdByName(@Param("name") String name);

}
