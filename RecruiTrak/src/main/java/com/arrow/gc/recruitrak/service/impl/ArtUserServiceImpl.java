package com.arrow.gc.recruitrak.service.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.arrow.gc.recruitrak.dao.ArtUserDao;
import com.arrow.gc.recruitrak.dao.DepartmentDao;
import com.arrow.gc.recruitrak.entity.ArtUserEntity;
import com.arrow.gc.recruitrak.model.ArtUser;
import com.arrow.gc.recruitrak.model.ArtUserRole;
import com.arrow.gc.recruitrak.service.ArtUserService;

@Service
public class ArtUserServiceImpl implements ArtUserService {

	private static final Logger logger = LoggerFactory.getLogger(ArtUserServiceImpl.class);

	@Autowired
	private ArtUserDao artUserDao;

	@Autowired
	private DepartmentDao departmentDao;

	@Autowired
	private ModelMapper modelMapper;

	@Override
	public boolean authenticate(String globalId, String Password) {
		return artUserDao.existsByGlobalIdAndPassword(globalId, Password);

	}

	@Override

	public ArtUser findUserByGlobalId(String globalId) {
		ArtUserEntity userEntity = artUserDao.findByGlobalId(globalId);
		Set<ArtUserRole> userRoles = userEntity.getUserRoles().stream().map(roleEntity -> {
			ArtUserRole role = modelMapper.map(roleEntity, ArtUserRole.class);
			role.setRoleName(roleEntity.getRoleName());
			return role;
		}).collect(Collectors.toSet());
		ArtUser artUserInfo = modelMapper.map(userEntity, ArtUser.class);
		artUserInfo.setEmailId(userEntity.getEmailId());
		artUserInfo.setFirstName(userEntity.getFirstName());
		artUserInfo.setLastName(userEntity.getLastName());
		artUserInfo.setArtUserRole(userRoles);

		return artUserInfo;
	}

	@Override
	public Long getDepartmentIdByGlobalId(String globalId) {
		return artUserDao.findDepartmentIdByGlobalId(globalId);
	}

	public Map<String, Object> getDepartmentNameByGlobalId(String globalId) {
		ArtUserEntity user = artUserDao.findByGlobalId(globalId);
		Map<String, Object> responseMap = new HashMap<>();

		if (user != null) {

			if (user.getDepartment() != null) {
				responseMap.put("departmentId", user.getDepartment().getDepartmentId());
				responseMap.put("departmentName", user.getDepartment().getDepartmentName());
			} else {
				responseMap.put("department", null); // No department found

			}
		} else {
			responseMap.put("error", "User not found");
		}

		return responseMap;

	}

	@Override
	public List<String> getPanelMemberEmailsByGlobalId(String globalId) {
		// Fetch the departmentId of the user

		Long departmentId = artUserDao.findDepartmentIdByGlobalId(globalId);

		if (departmentId == null) {
			throw new IllegalArgumentException("No department found for the given globalId.");
		}

		// Fetch email IDs of users in the same department with the role "Panel Member"
		return artUserDao.findPanelMemberEmailsByDepartmentId(departmentId);
	}

	@Override
	public List<String> getPanelMemberByDepartmentName(String departmentName) {
		// Fetch the departmentId of the user
		logger.info("Fetching department id from Departments by department name" + departmentName);
		Long departmentId = departmentDao.findDepartmentIdByDepartmentName(departmentName);

		System.out.println(departmentId);

		// Fetch email IDs of users in the same department with the role "Panel Member"
		return artUserDao.findPanelMemberEmailsByDepartmentId(departmentId);
	}

}
