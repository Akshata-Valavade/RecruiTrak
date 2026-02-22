package com.arrow.gc.recruitrak.entity;

import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name="ART_USER_ROLES")
@Data
public class ArtUserRoleEntity {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "ROLE_ID")
	private int roleId;
	
	@Column(name="ROLE_NAME")
	private String roleName;

	@ManyToOne
	@JoinColumn(name = "GLOBAL_ID", referencedColumnName = "GLOBAL_ID")
    private ArtUserEntity artUser;


	
	public int getRoleId() {
		return roleId;
	}

	public void setRoleId(int roleId) {
		this.roleId = roleId;
	}

	public String getRoleName() {
		return roleName;
	}

	public void setRoleName(String roleName) {
		this.roleName = roleName;
	}

	public ArtUserEntity getArtUser() {
		return artUser;
	}

	public void setArtUser(ArtUserEntity artUser) {
		this.artUser = artUser;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		ArtUserRoleEntity other = (ArtUserRoleEntity) obj;
		return Objects.equals(roleId, other.roleId) && Objects.equals(roleName, other.roleName);
	}

	@Override
	public int hashCode() {
		return Objects.hash(roleId, roleName);
	}
	

}
