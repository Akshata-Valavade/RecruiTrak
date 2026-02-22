package com.arrow.gc.recruitrak.entity;


import java.util.Objects;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;


@Entity
@Table(name = "ART_USERS")
@Data
public class ArtUserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ART_ID")
    private Long artId;

    @Column(name = "GLOBAL_ID")
    private String globalId;

    @Column(name = "EMAIL_ID")
    private String emailId;

    @Column(name = "ART_PASSWORD")
    private String password;

    @Column(name = "FIRST_NAME")
    private String firstName;

    @Column(name = "LAST_NAME")
    private String lastName;
    
    @ManyToOne
    @JoinColumn(name = "department_id", referencedColumnName = "department_id")
    private DepartmentEntity department;
    
    @Column(name = "manager_id")
    private String managaerId;
   
    @OneToMany(mappedBy = "artUser")
    private Set<ArtUserRoleEntity> userRoles;

	public Long getArtId() {
		return artId;
	}

	public void setArtId(Long artId) {
		this.artId = artId;
	}

	public String getGlobalId() {
		return globalId;
	}

	public void setGlobalId(String globalId) {
		this.globalId = globalId;
	}

	public String getEmailId() {
		return emailId;
	}

	public void setEmailId(String emailId) {
		this.emailId = emailId;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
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

	public DepartmentEntity getDepartment() {
		return department;
	}

	public void setDepartment(DepartmentEntity department) {
		this.department = department;
	}
	

	public String getManagaerId() {
		return managaerId;
	}

	public void setManagaerId(String managaerId) {
		this.managaerId = managaerId;
	}

	public Set<ArtUserRoleEntity> getUserRoles() {
		return userRoles;
	}

	public void setUserRoles(Set<ArtUserRoleEntity> userRoles) {
		this.userRoles = userRoles;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		ArtUserEntity other = (ArtUserEntity) obj;
		return Objects.equals(globalId, other.globalId);
	}

	@Override
	public int hashCode() {
		return Objects.hash(globalId);
	}
   
}
