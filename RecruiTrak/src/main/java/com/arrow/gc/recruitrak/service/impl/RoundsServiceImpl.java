package com.arrow.gc.recruitrak.service.impl;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.arrow.gc.recruitrak.dao.RoundsDao;
import com.arrow.gc.recruitrak.entity.RoundsEntity;
import com.arrow.gc.recruitrak.service.RoundsService;

@Service
public class RoundsServiceImpl implements RoundsService{
	
	private static final Logger logger = LoggerFactory.getLogger(RoundsServiceImpl.class);
	
	@Autowired

    private RoundsDao roundsDao;
    
	@Override
    public void saveRounds(Long requestId, List<String> rounds) {
        for (String round : rounds) {
            RoundsEntity roundEntity = new RoundsEntity();
            roundEntity.setRequestId(requestId);
            roundEntity.setRoundType(round);
            roundsDao.save(roundEntity);
        }
    }
    
	@Override
    public void updateRounds(Long requestId, List<String> rounds) {
        // Delete all existing rounds for the given requestId

        List<RoundsEntity> existingRounds = roundsDao.findByRequestId(requestId);
        if (!existingRounds.isEmpty()) {
            roundsDao.deleteAll(existingRounds);
            logger.info("Deleted all existing rounds for requestId: {}", requestId);
        }

        // Save the new rounds

        for (String round : rounds) {
            RoundsEntity roundEntity = new RoundsEntity();
            roundEntity.setRequestId(requestId);
            roundEntity.setRoundType(round);
            roundsDao.save(roundEntity);
        }

        logger.info("Saved new rounds for requestId: {}", requestId);
    }


}
