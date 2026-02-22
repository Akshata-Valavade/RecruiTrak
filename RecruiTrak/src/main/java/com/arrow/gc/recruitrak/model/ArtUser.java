package com.arrow.gc.recruitrak.model;

import java.util.Set;


public class ArtUser {
	
		
	private String emailId;
	
	private String firstName;
	
	private String lastName;

	private Set<ArtUserRole> artUserRole;
	

	

	public String getEmailId() {
		return emailId;
	}

	public void setEmailId(String emailId) {
		this.emailId = emailId;
	}

	public String getFirstName() {
		return firstName;
	}

	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}

	public String getLastName() {
		return lastName;
	}

	public void setLastName(String lastName) {
		this.lastName = lastName;
	}

	
	public Set<ArtUserRole> getArtUserRole() {
		return artUserRole;
	}

	public void setArtUserRole(Set<ArtUserRole> artUserRole) {
		this.artUserRole = artUserRole;
	}
	
	
	

}
