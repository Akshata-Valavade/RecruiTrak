
package com.arrow.gc.recruitrak.service.impl;

import com.arrow.gc.recruitrak.dao.ArtUserDao;
import com.arrow.gc.recruitrak.dao.ArtUserRoleDao;
import com.arrow.gc.recruitrak.dao.SuggestedPanelDao;
import com.arrow.gc.recruitrak.entity.ArtUserEntity;
import com.arrow.gc.recruitrak.entity.ArtUserRoleEntity;
import com.arrow.gc.recruitrak.entity.SuggestedPanelEntity;
import com.arrow.gc.recruitrak.model.SuggestedPanel;
import com.arrow.gc.recruitrak.response.Response;
import com.arrow.gc.recruitrak.service.SuggestedPanelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service

public class SuggestedPanelServiceImpl implements SuggestedPanelService {

	@Autowired

	private SuggestedPanelDao suggestedPanelDao;

	@Autowired

	private ArtUserDao artUserDao;

	@Autowired

	private ArtUserRoleDao artUserRoleDao;

	@Override

	public Response savePanelMembers(Long requestId, SuggestedPanel model) {
		// Validate email IDs

		List<String> validEmailIds = new ArrayList<>();
		Map<String, String> invalidEmailNotifications = new HashMap<>();

		validateEmailIds(model.getEmailIds(), validEmailIds, invalidEmailNotifications);

		if (validEmailIds.isEmpty()) {
			return new Response("error", "No valid panel members found with the 'panel' role.",
					invalidEmailNotifications);
		}

		// Convert valid email IDs to comma-separated string

		String emailIdsString = String.join(",", validEmailIds);

		// Save to the database

		SuggestedPanelEntity entity = new SuggestedPanelEntity();
		entity.setRequestId(requestId);
		entity.setEmailId(emailIdsString);
		SuggestedPanelEntity savedEntity = suggestedPanelDao.save(entity);

		// Convert entity to model for response

		SuggestedPanel responseModel = new SuggestedPanel();
		responseModel.setEmailIds(savedEntity.getEmailId());

		// Include invalid email notifications in the response

		if (!invalidEmailNotifications.isEmpty()) {
			return new Response("partial_success", "Some users are not authorized as panel members.",
					invalidEmailNotifications);
		}

		return new Response("success", "Panel members saved successfully.", responseModel);
	}

	private void validateEmailIds(String emailIds, List<String> validEmailIds,
			Map<String, String> invalidEmailNotifications) {
		// Split the comma-separated email IDs into a list

		List<String> emailIdList = List.of(emailIds.split(","));

		// Filter email IDs based on the 'panel' role

		emailIdList.forEach(emailId -> {
			Optional<ArtUserEntity> user = artUserDao.findByEmailId(emailId.trim());
			if (user.isPresent()) {
				// Fetch roles from ArtUserRoleEntity

				List<ArtUserRoleEntity> userRoles = artUserRoleDao.findByArtUser_GlobalId(user.get().getGlobalId());
				boolean isPanel = userRoles.stream().anyMatch(role -> "panel".equalsIgnoreCase(role.getRoleName()));
				if (isPanel) {
					validEmailIds.add(emailId.trim());
				} else {
					invalidEmailNotifications.put(emailId.trim(), "User does not have the 'panel' role.");
				}
			} else {
				invalidEmailNotifications.put(emailId.trim(), "User not found in the system.");
			}
		});
	}

	@Override

	public SuggestedPanel getPanelMembers(Long requestId) {
		SuggestedPanelEntity entity = suggestedPanelDao.findByRequestId(requestId);
		if (entity == null) {
			return null; // No panel members found for the given requestId

		}

		// Convert entity to model

		SuggestedPanel model = new SuggestedPanel();
		model.setEmailIds(entity.getEmailId());
		return model;
	}

	@Override
	public Response updatePanelMembers(Long requestId, SuggestedPanel model) {
		// Validate email IDs

		List<String> validEmailIds = new ArrayList<>();
		Map<String, String> invalidEmailNotifications = new HashMap<>();

		validateEmailIds(model.getEmailIds(), validEmailIds, invalidEmailNotifications);

		if (validEmailIds.isEmpty()) {
			return new Response("error", "No valid panel members found with the 'panel' role.",
					invalidEmailNotifications);
		}

		// Convert valid email IDs to comma-separated string

		String emailIdsString = String.join(",", validEmailIds);
		System.out.println(emailIdsString);

		// Delete existing panel members for the given requestId

		List<SuggestedPanelEntity> existingPanels = suggestedPanelDao.findPanelsByRequestId(requestId);
		if (!existingPanels.isEmpty()) {
			suggestedPanelDao.deleteAll(existingPanels);
//        logger.info("Deleted existing panel members for requestId: {}", requestId);
		}

		// Save the new panel members

		SuggestedPanelEntity entity = new SuggestedPanelEntity();
		entity.setRequestId(requestId);
		entity.setEmailId(emailIdsString);
		SuggestedPanelEntity updatedEntity = suggestedPanelDao.save(entity);

		// Convert entity to model for response

		SuggestedPanel responseModel = new SuggestedPanel();
		responseModel.setEmailIds(updatedEntity.getEmailId());

		// Include invalid email notifications in the response

		if (!invalidEmailNotifications.isEmpty()) {
			return new Response("partial_success", "Some users are not authorized as panel members.",
					invalidEmailNotifications);
		}

		return new Response("success", "Panel members updated successfully.", responseModel);
	}

}