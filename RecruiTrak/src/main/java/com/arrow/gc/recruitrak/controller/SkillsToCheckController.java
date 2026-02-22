package com.arrow.gc.recruitrak.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.arrow.gc.recruitrak.model.SkillsToCheckModel;
import com.arrow.gc.recruitrak.response.Response;
import com.arrow.gc.recruitrak.service.SkillsToCheckService;


@RestController
public class SkillsToCheckController {
	
	 @Autowired

	    private SkillsToCheckService skillsToCheckService;
	 
	 private static final Logger logger = LoggerFactory.getLogger(SkillsToCheckController.class);

	    @PostMapping("/addSkillsToCheck")
	    public ResponseEntity<Response> saveSkillsToCheck(
	            @RequestParam Long requestId,
	            @RequestBody List<String> primarySkills,
	            @RequestBody List<String> secondarySkills

	    ) {
	        if (primarySkills == null || primarySkills.isEmpty()) {
	            return ResponseEntity.badRequest().body(new Response("error", "Invalid request body. 'Skills' cannot be empty.", null));
	        }

	        try {
	            String primarySkillsToCheckString = String.join(",", primarySkills);
		        
		        String secondarySkillsToCheckString = String.join(",", secondarySkills);


	            SkillsToCheckModel model = new SkillsToCheckModel();
	            model.setPrimarySkills(primarySkillsToCheckString);
	            model.setSecondarySkills(secondarySkillsToCheckString);

	            Response response = skillsToCheckService.saveSkillsToCheck(requestId, model);
	            return ResponseEntity.ok(response);
	        } catch (Exception e) {
	            return ResponseEntity.status(500).body(new Response("error", "Failed to save skills.", null));
	        }
	    }
	    

	@GetMapping("/getSkillsToCheck/{requestId}")
	public ResponseEntity<Response> getSkillsToCheck(@PathVariable Long requestId) {
	    try {
	    	SkillsToCheckModel skills = skillsToCheckService.getSkillsToCheck(requestId);
	        if (skills == null) {
//	            return ResponseEntity.ok(new Response("Add Skills", "Add skills to check for interview.", null));
	        	logger.info("Add skills to check for interview.");
	        	
	        }
	        return ResponseEntity.ok(new Response("success", "Skills to check fetched successfully.", skills));
	    } catch (Exception e) {
	        return ResponseEntity.status(500).body(new Response("error", "Failed to fetch panel members.", null));
	    }
	}


	@PatchMapping("/updateSkillsToCheck")
	public ResponseEntity<Response> updateSkillsToCheck(
	        @RequestParam Long requestId, // Keep requestId as a query parameter

	        @RequestBody List<String> primarySkills, // Accept emailIds as a JSON array in the request body
	        @RequestBody List<String> secondarySkills

	) {
	    if (primarySkills == null || primarySkills.isEmpty()) {
	        return ResponseEntity.badRequest().body(new Response("error", "Invalid request body. 'skills' cannot be empty.", null));
	    }

	    try {
	    	SkillsToCheckModel model = new SkillsToCheckModel();
	        model.setPrimarySkills(String.join(",", primarySkills)); // Convert the list to a comma-separated string
	        model.setSecondarySkills(String.join(",", secondarySkills));

	        Response response = skillsToCheckService.updateSkillsToCheck(requestId, model);
	        return ResponseEntity.ok(response);
	    } catch (Exception e) {
	        return ResponseEntity.status(500).body(new Response("error", "Failed to update skills.", null));
	    }
	}


}
