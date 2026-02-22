package com.arrow.gc.recruitrak.entity;

import jakarta.persistence.*;

@Entity

@Table(name = "email_templates")
public class EmailTemplate {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "template_id")
	private Long templateId;

	@Column(name = "template_name")
	private String templateName;

	@Column(name = "subject")
	private String subject;

	@Column(name = "template_body")
	private String templateBody;

	// Getters and Setters

	public String getTemplateName() {
		return templateName;
	}

	public Long getTemplateId() {
		return templateId;
	}

	public void setTemplateId(Long templateId) {
		this.templateId = templateId;
	}

	public void setTemplateName(String templateName) {
		this.templateName = templateName;
	}

	public String getSubject() {
		return subject;
	}

	public void setSubject(String subject) {
		this.subject = subject;
	}

	public String getTemplateBody() {
		return templateBody;
	}

	public void setTemplateBody(String templateBody) {
		this.templateBody = templateBody;
	}


}
