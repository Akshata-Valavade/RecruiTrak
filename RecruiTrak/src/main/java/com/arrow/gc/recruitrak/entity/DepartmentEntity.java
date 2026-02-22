package com.arrow.gc.recruitrak.entity;


import jakarta.persistence.*; // Use javax.persistence.* if you're using older versions of Spring Boot


@Entity

@Table(name = "Department") // Maps the entity to the "Department" table

public class DepartmentEntity {

    @Id
    @Column(name = "department_id") // Maps the "department_id" column

    private Long departmentId;

    @Column(name = "department_name", nullable = false) // Maps the "department_name" column

    private String departmentName;

    @Column(name = "senior_manager_id") // Maps the "department_manager_id" column

    private String seniorManagerId;
    
   // Getters and Setters

	public Long getDepartmentId() {
		return departmentId;
	}

	public void setDepartmentId(Long departmentId) {
		this.departmentId = departmentId;
	}

	public String getDepartmentName() {
		return departmentName;
	}

	public void setDepartmentName(String departmentName) {
		this.departmentName = departmentName;
	}

	public String getSeniorManagerId() {
		return seniorManagerId;
	}

	public void setSeniorManagerId(String seniorManagerId) {
		this.seniorManagerId = seniorManagerId;
	}

    

    
}
