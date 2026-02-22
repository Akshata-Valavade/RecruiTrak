package com.arrow.gc.recruitrak.service.impl;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.arrow.gc.recruitrak.dao.EmailTemplateDao;
import com.arrow.gc.recruitrak.entity.EmailTemplate;
import com.arrow.gc.recruitrak.service.EmailTemplateService;

@Service
public class EmailTemplateServiceImpl implements EmailTemplateService{
	
	@Autowired

	private EmailTemplateDao emailTemplateDao;

	public String getProcessedTemplate(String templateName, Map<String, String> placeholders) {
		EmailTemplate template = emailTemplateDao.findByTemplateName(templateName)
				.orElseThrow(() -> new RuntimeException("Template not found: " + templateName));

		String htmlContent = template.getTemplateBody();

		// Replace placeholders with actual values

		for (Map.Entry<String, String> entry : placeholders.entrySet()) {
			String placeholder = entry.getKey(); // e.g., "requestId"
			String value = entry.getValue(); // e.g., "12345"
			htmlContent = htmlContent.replace("{{" + placeholder + "}}", value);
		}

		return htmlContent;
	}

}
