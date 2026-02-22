package com.arrow.gc.recruitrak.service.impl;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.arrow.gc.recruitrak.dao.ArtUserDao;
import com.arrow.gc.recruitrak.dao.DepartmentDao;
import com.arrow.gc.recruitrak.dao.ProjectsDao;
import com.arrow.gc.recruitrak.service.ProjectService;

@Service
public class ProjectServiceImpl implements ProjectService{
	
	private static final Logger logger = LoggerFactory.getLogger(ProjectServiceImpl.class);
	
	@Autowired
	private ProjectsDao projectsDao;
	
	@Autowired
	private ArtUserDao artUserDao;
	
	@Autowired
	private DepartmentDao departmentDao;
	
	@Override
	public List<String> getProjects(String departmentName) {
		// Fetch the departmentId of the user
		logger.info("Fetching department id from Departments by department name" + departmentName);
		Long departmentId = departmentDao.findDepartmentIdByDepartmentName(departmentName);

//		System.out.println(departmentId);

		// Fetch email IDs of users in the same department with the role "Panel Member"
		return projectsDao.findProjectNamesByDepartmentId(departmentId);
	}
	
	@Override
	public List<String> getProjectsByGlobalId(String globalId) {
		// Fetch the departmentId of the user

		Long departmentId = artUserDao.findDepartmentIdByGlobalId(globalId);

		if (departmentId == null) {
			throw new IllegalArgumentException("No department found for the given globalId.");
		}

		// Fetch email IDs of users in the same department with the role "Panel Member"
		return projectsDao.findProjectNamesByDepartmentId(departmentId);
	}


}
