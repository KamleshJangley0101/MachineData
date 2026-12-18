package com.jlg.inspection.dto;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "inspection_type", schema = "inspection")
public class InspectionType {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@JsonProperty("inspectionTypeId")
	private long inspection_type_id;
	@JsonProperty("name")
	@NotBlank(message = "Name is required")
	private String name;
	@JsonProperty("description")
	@NotBlank(message = "Description is required")
	private String description;
	@JsonIgnore	
	private String active_flag;	
	@JsonProperty("isInternal")
	private String internal_inspection;
	@JsonProperty("isCustomer")
	private String customer_inspection;

	public long getInspection_type_id() {
		return inspection_type_id;
	}

	public void setInspection_type_id(long inspection_type_id) {
		this.inspection_type_id = inspection_type_id;
	}

	public String getInternal_inspection() {
		return internal_inspection;
	}

	public void setInternal_inspection(String internal_inspection) {
		this.internal_inspection = internal_inspection;
	}

	public String getCustomer_inspection() {
		return customer_inspection;
	}

	public void setCustomer_inspection(String customer_inspection) {
		this.customer_inspection = customer_inspection;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public InspectionType() {
		
	}

	public String getActive_flag() {
		return active_flag;
	}

	public void setActive_flag(String active_flag) {
		this.active_flag = active_flag;
	}

	public InspectionType(long inspection_type_id, String name, String description, String internal_inspection,
			String customer_inspection) {
		super();
		this.inspection_type_id = inspection_type_id;
		this.name = name;
		this.description = description;
		this.internal_inspection = internal_inspection;
		this.customer_inspection = customer_inspection;
	}
	
	
}
