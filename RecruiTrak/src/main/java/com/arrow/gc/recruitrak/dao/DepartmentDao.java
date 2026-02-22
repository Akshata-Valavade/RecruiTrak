package com.arrow.gc.recruitrak.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.arrow.gc.recruitrak.entity.DepartmentEntity;

public interface DepartmentDao extends JpaRepository<DepartmentEntity,Long>{
	
	 @Query("SELECT d.departmentName FROM DepartmentEntity d")
	 List<String> findAllDepartmentNames();
	 
	 @Query("SELECT d.departmentId FROM DepartmentEntity d WHERE d.departmentName = :departmentName")
	 Long findDepartmentIdByDepartmentName(@Param("departmentName") String departmentName);
	 
	 @Query("SELECT d.departmentName FROM DepartmentEntity d WHERE d.departmentId = :departmentId")
	 String findDepartmentNameByDepartmentId(@Param("departmentId") Long departmentId);

	DepartmentEntity findByDepartmentId(Long departmentId);
	
}
