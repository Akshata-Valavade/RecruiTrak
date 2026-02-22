package com.arrow.gc.recruitrak.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import com.arrow.gc.recruitrak.constants.Constants;
import com.arrow.gc.recruitrak.response.Response;
import com.arrow.gc.recruitrak.service.ProjectService;
import com.arrow.gc.recruitrak.util.SessionManager;

@RestController
public class ProjectsController {

	private static final Logger logger = LoggerFactory.getLogger(ProjectsController.class);

	@Autowired

	private ProjectService projectService;
	
	@GetMapping("/get-projects")
    public ResponseEntity<Response> getProjects(@RequestHeader("Authorization") String token) {
    	Response response = new Response();
    	
    	 try {
    	        
    	        String globalId = SessionManager.getUserByToken(token);
    	        if (globalId == null) {
    	            logger.error("Invalid token or user not found. Token: {}", token);
    	            response.setStatus(Constants.FAILURE);
    	            response.setMessage("Invalid token or user not found.");
    	            return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
    	        }

    	        List<String> projects = projectService.getProjectsByGlobalId(globalId);
    	        

    	        // Respond with success

    	        response.setStatus(Constants.SUCCESS);
    	        response.setMessage("Projects fetched successfully.");
    	        response.setData(projects);
    	        return ResponseEntity.ok(response);

    	    } catch (IllegalArgumentException ex) {
    	        logger.error("IllegalArgumentException in getProjectsByGlobalId", ex.getMessage());
    	        response.setStatus(Constants.FAILURE);
    	        response.setMessage(ex.getMessage());
    	        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);

    	    }catch (RuntimeException ex) {
    	        logger.error("RuntimeException in getProjects", ex);
    	        response.setStatus(Constants.FAILURE);
    	        response.setMessage("A runtime error occurred while processing your request. Please try again later.");
    	        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);

    	    } catch (Exception ex) {
    	        logger.error("Exception in getProjects", ex);
    	        response.setStatus(Constants.FAILURE);
    	        response.setMessage("An unexpected error occurred while processing your request. Please contact support.");
    	        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    	    } 
       
    }

	@GetMapping("/get-projects/{departmentName}")
	public ResponseEntity<Response> getProjectsByDepartmentName(@PathVariable String departmentName) {
		Response response = new Response();
		try {
			// Fetch panel member email IDs
			logger.info("Department name is:", departmentName);

			List<String> projects = projectService.getProjects(departmentName);

			// Return success response

			response.setStatus("Success");
			response.setMessage("Projects retrieved successfully.");
			response.setData(projects);

			return ResponseEntity.ok(response);
		} catch (RuntimeException ex) {
			logger.error("Error fetching projects for department: {}", departmentName, ex);

			// Return failure response

			response.setStatus("Failure");
			response.setMessage(ex.getMessage());
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
		} catch (Exception ex) {
			logger.error("Unexpected error occurred while fetching projects", ex);
			// Return internal server error response
			response.setStatus("Failure");
			response.setMessage("An unexpected error occurred. Please try again later.");
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
		}
	}

}
