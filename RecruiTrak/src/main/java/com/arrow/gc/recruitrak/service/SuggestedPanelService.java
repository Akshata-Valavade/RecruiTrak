package com.arrow.gc.recruitrak.service;

import java.util.List;

import com.arrow.gc.recruitrak.model.SuggestedPanel;
import com.arrow.gc.recruitrak.response.Response;

public interface SuggestedPanelService {

	SuggestedPanel getPanelMembers(Long requestId);

	Response savePanelMembers(Long requestId, SuggestedPanel model);

	Response updatePanelMembers(Long requestId, SuggestedPanel model);

}
