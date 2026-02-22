package com.arrow.gc.recruitrak.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.arrow.gc.recruitrak.dao.SkillsToCheckDao;
import com.arrow.gc.recruitrak.entity.SkillsToCheckEntity;
import com.arrow.gc.recruitrak.model.SkillsToCheckModel;
import com.arrow.gc.recruitrak.response.Response;
import com.arrow.gc.recruitrak.service.SkillsToCheckService;

@Service
public class SkillsToCheckServiceImpl implements SkillsToCheckService {
	
	    @Autowired

	    private SkillsToCheckDao skillsToCheckDao;


	    @Override

	    public Response saveSkillsToCheck(Long requestId,SkillsToCheckModel model) {
	        // Validate email IDs


	        String primarySkillsToCheckString = String.join(",", model.getPrimarySkills());
	        
	        String secondarySkillsToCheckString = String.join(",", model.getSecondarySkills());

	        // Save to the database

	        SkillsToCheckEntity entity = new SkillsToCheckEntity();
            entity.setRequestId(requestId);
	        entity.setPrimarySkills(primarySkillsToCheckString);
	        entity.setSecondarySkills(secondarySkillsToCheckString);
	        skillsToCheckDao.save(entity);

	       

	        return new Response("success", "Skill to check saved successfully.");
	    }
	    

	@Override

	public SkillsToCheckModel getSkillsToCheck(Long requestId) {
		SkillsToCheckEntity entity = skillsToCheckDao.findByRequestId(requestId);
	    if (entity == null) {
	        return null; // No panel members found for the given requestId

	    }

	    // Convert entity to model

	    SkillsToCheckModel model = new SkillsToCheckModel();
	    model.setPrimarySkills(entity.getPrimarySkills());
	    model.setSecondarySkills(entity.getSecondarySkills());
	    return model;
	}


	@Override

	public Response updateSkillsToCheck(Long RequestId, SkillsToCheckModel model) {
	   

		String primarySkillsToCheckString = String.join(",", model.getPrimarySkills());
        
        String secondarySkillsToCheckString = String.join(",", model.getSecondarySkills());

	    // Fetch the existing entity from the database

	    SkillsToCheckEntity entity = skillsToCheckDao.findByRequestId(RequestId);
	  
	    

	    entity.setPrimarySkills(primarySkillsToCheckString);
	    entity.setSecondarySkills(secondarySkillsToCheckString);
	    
	    skillsToCheckDao.save(entity);

	    return new Response("success", "Skills updated successfully.");
	}



}
