package com.arrow.gc.recruitrak.service;

import java.util.List;

import com.arrow.gc.recruitrak.entity.ArtUserRoleEntity;

public interface ArtUserRoleService {
	List<ArtUserRoleEntity> getRolesByGlobalId(String globalId);
	
	List<String> retrieveRolesByGlobalId(String globalId);
}
