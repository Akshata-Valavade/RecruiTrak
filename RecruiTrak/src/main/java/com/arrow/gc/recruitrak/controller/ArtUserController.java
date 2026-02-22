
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
import com.arrow.gc.recruitrak.model.ArtUser;
import com.arrow.gc.recruitrak.response.Response;
import com.arrow.gc.recruitrak.service.ArtUserService;
import com.arrow.gc.recruitrak.util.SessionManager;

@RestController
//@CrossOrigin("https://reqbin.com/")
public class ArtUserController {
	
	private static final Logger logger = LoggerFactory.getLogger(ArtUserController.class);

    @Autowired

    private ArtUserService artUserService;
    

    @GetMapping("/user")
    public ResponseEntity<Response> getUserDetails(@RequestHeader("Authorization") String token) {
        Response response = new Response();
        ResponseEntity<Response> responseEntity = null;
        try {
            String globalId = SessionManager.getUserByToken(token);
            if (globalId != null) {
                ArtUser artUser = artUserService.findUserByGlobalId(globalId);
                if (artUser != null) {
                    response.setStatus(Constants.SUCCESS);
                    response.setMessage("User details fetched successfully");
                    response.setData(artUser);
                    responseEntity = new ResponseEntity<>(response, HttpStatus.OK);
                } else {
                    response.setStatus(Constants.FAILURE);
                    response.setMessage("User not found for the given token");
                    responseEntity = new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
                }
            } else {
                response.setStatus(Constants.FAILURE);
                response.setMessage("Invalid or expired token");
                responseEntity = new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
            }
        } catch (Exception ex) {
            response.setStatus(Constants.FAILURE);
            response.setMessage("An error occurred: " + ex.getMessage());
            responseEntity = new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }

        return responseEntity;
    }
    
    @GetMapping("/panel-members-email")
    public ResponseEntity<Response> getPanelMembers(@RequestHeader("Authorization") String token) {
    	Response response = new Response();
    	
    	 try {

    	        
    	        String globalId = SessionManager.getUserByToken(token);
    	        if (globalId == null) {
    	            logger.error("Invalid token or user not found. Token: {}", token);
    	            response.setStatus(Constants.FAILURE);
    	            response.setMessage("Invalid token or user not found.");
    	            return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
    	        }

    	        List<String> panelMemberEmails = artUserService.getPanelMemberEmailsByGlobalId(globalId);
    	        

    	        // Respond with success

    	        response.setStatus(Constants.SUCCESS);
    	        response.setMessage("Panel members fetched successfully.");
    	        response.setData(panelMemberEmails);
    	        return ResponseEntity.ok(response);

    	    } catch (IllegalArgumentException ex) {
    	        logger.error("IllegalArgumentException in getPanelMemberEmailsByGlobalId", ex.getMessage());
    	        response.setStatus(Constants.FAILURE);
    	        response.setMessage(ex.getMessage());
    	        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);

    	    }catch (RuntimeException ex) {
    	        logger.error("RuntimeException in getPanelMembers", ex);
    	        response.setStatus(Constants.FAILURE);
    	        response.setMessage("A runtime error occurred while processing your request. Please try again later.");
    	        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);

    	    } catch (Exception ex) {
    	        logger.error("Exception in getPanelMembers", ex);
    	        response.setStatus(Constants.FAILURE);
    	        response.setMessage("An unexpected error occurred while processing your request. Please contact support.");
    	        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    	    } 
       
    }
    
    @GetMapping("/get-panel-members/{departmentName}")
    public ResponseEntity<Response> getPanelMembersByDepartmentName(@PathVariable String departmentName) {
        Response response = new Response();
        try {
            // Fetch panel member email IDs
        	logger.info("Department name is:",departmentName);

            List<String> panelMemberEmails = artUserService.getPanelMemberByDepartmentName(departmentName);

            // Return success response

            response.setStatus("Success");
            response.setMessage("Panel members retrieved successfully.");
            response.setData(panelMemberEmails);

            return ResponseEntity.ok(response);
        } catch (RuntimeException ex) {
            logger.error("Error fetching panel members for department: {}", departmentName, ex);

            // Return failure response

            response.setStatus("Failure");
            response.setMessage(ex.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        } catch (Exception ex) {
            logger.error("Unexpected error occurred while fetching panel members", ex);

            // Return internal server error response

            response.setStatus("Failure");
            response.setMessage("An unexpected error occurred. Please try again later.");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
}
