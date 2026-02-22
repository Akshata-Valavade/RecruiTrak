package com.arrow.gc.recruitrak.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import com.arrow.gc.recruitrak.constants.Constants;
import com.arrow.gc.recruitrak.entity.RoundsEntity;
import com.arrow.gc.recruitrak.model.Rounds;
import com.arrow.gc.recruitrak.response.Response;
import com.arrow.gc.recruitrak.service.RoundsService;
import com.arrow.gc.recruitrak.util.SessionManager;

public class RoundsController {
	
	 private static final Logger logger = LoggerFactory.getLogger(RoundsController.class);
	 
	@Autowired

    private RoundsService roundsService;

//    @PostMapping("/addRounds")
//    public ResponseEntity<Response> saveRounds(@RequestBody Rounds rounds,
//    		@RequestHeader("Authorization") String token) {
//        try {
//            // Call the service to save rounds and get the saved data
//        	String globalId = SessionManager.getUserByToken(token);
//            if (globalId == null) {
//                logger.error("Invalid token or user not found. Token: {}", token);
//                
//                return ResponseEntity.ok(new Response("Unauthorized", "Login again"));
//            }
//
//             roundsService.saveRounds(rounds.getRequestId(), rounds.getRounds());
//             
//
//            // Return success response with data
//
//            return ResponseEntity.ok(new Response("success", "Rounds saved successfully."));
//        } catch (Exception e) {
//            // Return error response
//
//            return ResponseEntity.status(500).body(new Response("error", "Error saving rounds: "));
//        }
//    }

}
