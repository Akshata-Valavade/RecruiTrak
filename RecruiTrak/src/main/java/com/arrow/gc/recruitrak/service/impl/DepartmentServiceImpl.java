package com.arrow.gc.recruitrak.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.arrow.gc.recruitrak.dao.DepartmentDao;
import com.arrow.gc.recruitrak.entity.DepartmentEntity;
import com.arrow.gc.recruitrak.service.DepartmentService;

@Service
public class DepartmentServiceImpl implements DepartmentService {

	 @Autowired

	    private DepartmentDao departmentDao;

	    // Fetch all departments

	 public List<String> getAllDepartmentNames() {
	        return departmentDao.findAllDepartmentNames();
	    }

}
