package com.arrow.gc.recruitrak.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.arrow.gc.recruitrak.entity.ProjectsEntity;

public interface ProjectsDao extends JpaRepository<ProjectsEntity, Long> {

	@Query("SELECT p.projectId FROM ProjectsEntity p WHERE p.projectName = :projectName")
	Long findProjectIdByProjectName(@Param("projectName") String projectName);

	@Query("SELECT p.projectName FROM ProjectsEntity p WHERE p.projectId = :projectId")
	String findProjectNameByProjectId(@Param("projectId") Long projectId);
	
	// Custom query to fetch project names by departmentId

    @Query("SELECT p.projectName FROM ProjectsEntity p WHERE p.department.departmentId = :departmentId")
    List<String> findProjectNamesByDepartmentId(@Param("departmentId") Long departmentId);


}
