package com.arrow.gc.recruitrak.dao;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.arrow.gc.recruitrak.entity.EmailTemplate;

public interface EmailTemplateDao extends JpaRepository<EmailTemplate, Long>{
	
	 Optional<EmailTemplate> findByTemplateName(String templateName);

}
