package com.arrow.gc.recruitrak.service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.arrow.gc.recruitrak.entity.ArtUserEntity;
import com.arrow.gc.recruitrak.model.ArtUser;
import com.arrow.gc.recruitrak.response.Response;

public interface ArtUserService {
	

	boolean authenticate(String globalId, String Password);

	public Long getDepartmentIdByGlobalId(String globalId);

	ArtUser findUserByGlobalId(String globalId);

	List<String> getPanelMemberEmailsByGlobalId(String globalId);

	List<String> getPanelMemberByDepartmentName(String departmentName);

	Map<String, Object> getDepartmentNameByGlobalId(String globalId);


}
