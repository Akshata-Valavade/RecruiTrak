package com.arrow.gc.recruitrak.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.arrow.gc.recruitrak.entity.ArtUserRoleEntity;


public interface ArtUserRoleDao extends JpaRepository<ArtUserRoleEntity,Integer>{

	List<ArtUserRoleEntity> findByArtUser_GlobalId(String globalId);
	List<ArtUserRoleEntity> findByRoleName(String role);
	
}
