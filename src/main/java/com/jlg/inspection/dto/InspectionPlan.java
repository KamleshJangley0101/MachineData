package com.jlg.inspection.dto;


import java.sql.Timestamp;

import org.hibernate.annotations.CreationTimestamp;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Entity
@Table(name = "inspection_plan", schema = "inspection")
@JsonInclude(JsonInclude.Include.NON_NULL)
@Data
public class InspectionPlan {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@JsonProperty("inspectionPlanId")
	private Long inspection_plan_id;
	@JsonProperty("inspectionTypeId")
	private Long inspection_type_id;
	@JsonProperty("name")
	@NotBlank(message = "Name is required")
	private String name;
	@JsonProperty("description")
	@NotBlank(message = "Description is required")
	private String description_ocid;
	@JsonProperty("text")
	private String text_ocid;
	@JsonProperty("isActive")
	private String active_flag;
	@JsonProperty("createDate")
	@CreationTimestamp
	private Timestamp create_date;
	@JsonProperty("createdBy")
	private String created_by = "System";
	
	public InspectionPlan() {
		super();	
	}
	public InspectionPlan(long inspection_type_id, String name, String description_ocid, String text_ocid,
			String active_flag, Timestamp create_date, String created_by) {
		super();
		this.inspection_type_id = inspection_type_id;
		this.name = name;
		this.description_ocid = description_ocid;
		this.text_ocid = text_ocid;
		this.active_flag = active_flag;
		this.create_date = create_date;
		this.created_by = created_by;
	}
	
}
