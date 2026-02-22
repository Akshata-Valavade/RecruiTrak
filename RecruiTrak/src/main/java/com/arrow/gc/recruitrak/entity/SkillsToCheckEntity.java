package com.arrow.gc.recruitrak.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity

@Table(name = "skills_to_check")
public class SkillsToCheckEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "skills_check_id")
    private Long id;

    @Column(name = "primary_skills")
    private String primarySkills; // Comma-separated email IDs
    
    @Column(name = "secondary_skills")
    private String secondarySkills;


    @Column(name = "request_id")
    private Long requestId;


	public Long getId() {
		return id;
	}


	public void setId(Long id) {
		this.id = id;
	}


	public String getPrimarySkills() {
		return primarySkills;
	}


	public void setPrimarySkills(String primarySkills) {
		this.primarySkills = primarySkills;
	}


	public String getSecondarySkills() {
		return secondarySkills;
	}


	public void setSecondarySkills(String secondarySkills) {
		this.secondarySkills = secondarySkills;
	}


	public Long getRequestId() {
		return requestId;
	}


	public void setRequestId(Long requestId) {
		this.requestId = requestId;
	}
    
    
    
}