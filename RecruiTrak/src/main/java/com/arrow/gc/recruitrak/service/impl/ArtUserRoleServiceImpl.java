package com.arrow.gc.recruitrak.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.arrow.gc.recruitrak.dao.ArtUserRoleDao;
import com.arrow.gc.recruitrak.entity.ArtUserRoleEntity;
import com.arrow.gc.recruitrak.service.ArtUserRoleService;

@Service
public class ArtUserRoleServiceImpl implements ArtUserRoleService {
	private final ArtUserRoleDao artUserRoleDao;

    public ArtUserRoleServiceImpl(ArtUserRoleDao artUserRoleDao) {
        this.artUserRoleDao = artUserRoleDao;
    }

    @Override

    @Transactional(readOnly = true)
    public List<ArtUserRoleEntity> getRolesByGlobalId(String globalId) {
        return artUserRoleDao.findByArtUser_GlobalId(globalId);
    }
    
    @Override

    public List<String> retrieveRolesByGlobalId(String globalId) {
        List<ArtUserRoleEntity> userRoles = artUserRoleDao.findByArtUser_GlobalId(globalId);
        return userRoles.stream()
                .map(ArtUserRoleEntity::getRoleName)
                .collect(Collectors.toList());
    }
}
