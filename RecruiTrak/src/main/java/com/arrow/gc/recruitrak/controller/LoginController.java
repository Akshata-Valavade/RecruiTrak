
package com.arrow.gc.recruitrak.controller;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.arrow.gc.recruitrak.constants.Constants;
import com.arrow.gc.recruitrak.exception.AuthenticationException;
import com.arrow.gc.recruitrak.model.ArtLoginRequest;
import com.arrow.gc.recruitrak.response.Response;
import com.arrow.gc.recruitrak.service.ArtUserService;
import com.arrow.gc.recruitrak.util.SessionManager;

@RestController
//@CrossOrigin("https://reqbin.com/")
public class LoginController {

	@Autowired

	private ArtUserService artUserService;

	@PostMapping("/login")
	public ResponseEntity<Response> login(@RequestBody ArtLoginRequest artLoginRequest) {
		Response response = new Response();
		ResponseEntity<Response> responseEntity = null;

		try {
			String globalId = artLoginRequest.getGlobalId();
			String password = artLoginRequest.getPassword();

			boolean isAuthenticated = artUserService.authenticate(globalId, password);

			if (isAuthenticated) {
				String token = UUID.randomUUID().toString().substring(0, 16);
//                System.out.println(token);

				// Store the token and globalId

				SessionManager.addSession(token, globalId);

				response.setStatus(Constants.SUCCESS);
				response.setMessage("Login Successful");
				Map<String, String> responseData = new HashMap<>();
				responseData.put("token", token);
				response.setData(responseData);
				responseEntity = new ResponseEntity<>(response, HttpStatus.OK);
			} else {
				response.setStatus(Constants.FAILURE);
				response.setMessage("Invalid Credentials");
				responseEntity = new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
			}
		} catch (AuthenticationException ex) {
			response.setStatus(Constants.FORBIDDEN);
			response.setMessage("Authentication error: " + ex.getMessage());
			responseEntity = new ResponseEntity<>(response, HttpStatus.FORBIDDEN);
		} catch (Exception ex) {
			response.setStatus(Constants.INTERNAL_SERVER_ERROR);
			response.setMessage("An error occurred: " + ex.getMessage());
			responseEntity = new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
		}

		return responseEntity;
	}
}
