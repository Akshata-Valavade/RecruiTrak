package com.arrow.gc.recruitrak.service;

import java.util.List;

public interface ProjectService {

	List<String> getProjects(String departmentName);

	List<String> getProjectsByGlobalId(String globalId);

}
