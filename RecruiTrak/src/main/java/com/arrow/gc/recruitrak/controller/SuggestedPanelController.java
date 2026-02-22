package com.arrow.gc.recruitrak.controller;

import com.arrow.gc.recruitrak.model.SuggestedPanel;
import com.arrow.gc.recruitrak.response.Response;
import com.arrow.gc.recruitrak.service.SuggestedPanelService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController

public class SuggestedPanelController {

	@Autowired

	private SuggestedPanelService suggestedPanelService;

	private static final Logger logger = LoggerFactory.getLogger(SuggestedPanelController.class);

//    @PostMapping("/addPanel")
//    public ResponseEntity<Response> savePanelMembers(
//            @RequestParam Long requestId,
//            @RequestBody List<String> emailIds // Accept an array of email IDs
//
//    ) {
//        if (emailIds == null || emailIds.isEmpty()) {
//            return ResponseEntity.badRequest().body(new Response("error", "Invalid request body. 'emailIds' cannot be empty.", null));
//        }
//
//        try {
//            String emailIdsString = String.join(",", emailIds); // Convert array to comma-separated string
//
//
//            SuggestedPanel model = new SuggestedPanel();
//            
//            model.setEmailIds(emailIdsString);
//
//            Response response = suggestedPanelService.savePanelMembers(model);
//            return ResponseEntity.ok(response);
//        } catch (Exception e) {
//            return ResponseEntity.status(500).body(new Response("error", "Failed to save panel members.", null));
//        }
//    }

	@GetMapping("/getPanelMembers/{requestId}")
	public ResponseEntity<Response> getPanelMembers(@PathVariable Long requestId) {
		try {

			SuggestedPanel panelMembers = suggestedPanelService.getPanelMembers(requestId);
			if (panelMembers == null) {
//            return ResponseEntity.ok(new Response("Suggest", "Suggest panel members for interview.", null));
				logger.info("Suggest panel members for interview");
			}
			return ResponseEntity.ok(new Response("success", "Panel members fetched successfully.", panelMembers));
		} catch (Exception e) {
			return ResponseEntity.status(500).body(new Response("error", "Failed to fetch panel members.", null));
		}
	}

	@PatchMapping("/updatePanelMembers")
	public ResponseEntity<Response> updatePanelMembers(@RequestParam Long requestId, // Keep requestId as a query
																						// parameter

			@RequestBody List<String> emailIds // Accept emailIds as a JSON array in the request body

	) {
		if (emailIds == null || emailIds.isEmpty()) {
			return ResponseEntity.badRequest()
					.body(new Response("error", "Invalid request body. 'emailIds' cannot be empty.", null));
		}

		try {
			SuggestedPanel model = new SuggestedPanel();
			model.setEmailIds(String.join(",", emailIds)); // Convert the list to a comma-separated string

			Response response = suggestedPanelService.updatePanelMembers(requestId, model);
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			return ResponseEntity.status(500).body(new Response("error", "Failed to update panel members.", null));
		}
	}

}
