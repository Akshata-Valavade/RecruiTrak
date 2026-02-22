package com.arrow.gc.recruitrak.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import com.arrow.gc.recruitrak.constants.Constants;
import com.arrow.gc.recruitrak.entity.DepartmentEntity;
import com.arrow.gc.recruitrak.response.Response;
import com.arrow.gc.recruitrak.service.DepartmentService;
import com.arrow.gc.recruitrak.util.SessionManager;

@RestController
public class DepartmentContoller {

	private final DepartmentService departmentService;
	private static final Logger logger = LoggerFactory.getLogger(DepartmentContoller.class);

	@Autowired

	public DepartmentContoller(DepartmentService departmentService) {
		this.departmentService = departmentService;

	}

	@GetMapping("/get-departments")
	public ResponseEntity<Response> getAllDepartments(@RequestHeader("Authorization") String token) {

		Response response = new Response();
		try {

			String globalId = SessionManager.getUserByToken(token);
			if (globalId == null) {
				logger.error("Invalid token or user not found. Token: {}", token);
				response.setStatus(Constants.FAILURE);
				response.setMessage("Invalid token or user not found.");
				return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
			}

			List<String> departments = departmentService.getAllDepartmentNames();
			return ResponseEntity
					.ok(new Response(Constants.SUCCESS, "Departments retrieved successfully.", departments));

		} catch (Exception ex) {
			logger.error("Error fetching candidates by requestId", ex);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
		}

	}

}
