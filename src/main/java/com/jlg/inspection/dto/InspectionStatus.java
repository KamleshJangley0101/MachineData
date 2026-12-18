package com.jlg.inspection.dto;


import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "inspection_status", schema = "inspection")
public class InspectionStatus {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@JsonProperty("inspectionStatusId")
	private long inspection_status_id;
	@JsonProperty("inspectionStatusName")
	private String inspection_status_name;
	@JsonProperty("textOCID")
	private String text_ocid;
	@JsonProperty("inspectionStatusCode ")
	private String inspection_status_code ;
	
	public long getInspection_status_id() {
		return inspection_status_id;
	}
	public void setInspection_status_id(long inspection_status_id) {
		this.inspection_status_id = inspection_status_id;
	}
	
	public String getInspection_status_name() {
		return inspection_status_name;
	}
	public void setInspection_status_name(String inspection_status_name) {
		this.inspection_status_name = inspection_status_name;
	}
	public String getText_ocid() {
		return text_ocid;
	}
	public void setText_ocid(String text_ocid) {
		this.text_ocid = text_ocid;
	}
	
	public String getInspection_status_code() {
		return inspection_status_code;
	}
	public void setInspection_status_code(String inspection_status_code) {
		this.inspection_status_code = inspection_status_code;
	}
	public InspectionStatus() {
		super();
	}
	public InspectionStatus(String inspection_status_name, String text_ocid, String inspection_status_code) {
		super();
		this.inspection_status_name = inspection_status_name;
		this.text_ocid = text_ocid;
		this.inspection_status_code = inspection_status_code;
	}
	
}
