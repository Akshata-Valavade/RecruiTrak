package com.arrow.gc.recruitrak.service;


import com.arrow.gc.recruitrak.model.SkillsToCheckModel;
import com.arrow.gc.recruitrak.model.SuggestedPanel;
import com.arrow.gc.recruitrak.response.Response;

public interface SkillsToCheckService {
	

	SkillsToCheckModel getSkillsToCheck(Long requestId);

	Response saveSkillsToCheck(Long requestId, SkillsToCheckModel model);

	Response updateSkillsToCheck(Long RequestId, SkillsToCheckModel model);

	
}
