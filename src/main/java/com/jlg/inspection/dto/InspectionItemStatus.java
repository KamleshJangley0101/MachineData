package com.jlg.inspection.dto;


import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "inspection_item_statuses", schema = "inspection")
public class InspectionItemStatus {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@JsonProperty("inspectionItemStatusId")
	private long inspection_item_status_id;
	@JsonProperty("name")
	private String name;
	@JsonProperty("displayTextOCID")
	private String display_text_ocid;
	@JsonProperty("descriptionOCID")
	private String description_ocid;
	
	public long getInspection_item_status_id() {
		return inspection_item_status_id;
	}
	public void setInspection_item_status_id(long inspection_item_status_id) {
		this.inspection_item_status_id = inspection_item_status_id;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getDisplay_text_ocid() {
		return display_text_ocid;
	}
	public void setDisplay_text_ocid(String display_text_ocid) {
		this.display_text_ocid = display_text_ocid;
	}
	public String getDescription_ocid() {
		return description_ocid;
	}
	public void setDescription_ocid(String description_ocid) {
		this.description_ocid = description_ocid;
	}
	public InspectionItemStatus() {
		super();
	}
	public InspectionItemStatus(String name, String display_text_ocid, String description_ocid) {
		super();
		this.name = name;
		this.display_text_ocid = display_text_ocid;
		this.description_ocid = description_ocid;
	}
}
