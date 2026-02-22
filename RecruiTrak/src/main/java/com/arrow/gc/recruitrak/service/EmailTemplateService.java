package com.arrow.gc.recruitrak.service;

import java.util.Map;

public interface EmailTemplateService {
	
	 public String getProcessedTemplate(String templateName, Map<String, String> placeholders);

}
