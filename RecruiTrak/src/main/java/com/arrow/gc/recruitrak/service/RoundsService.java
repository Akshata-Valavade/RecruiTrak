package com.arrow.gc.recruitrak.service;

import java.util.List;

public interface RoundsService {

	void saveRounds(Long requestId, List<String> rounds);

	void updateRounds(Long requestId, List<String> rounds);

}
