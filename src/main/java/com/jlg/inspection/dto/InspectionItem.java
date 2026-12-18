package com.jlg.inspection.dto;


import java.sql.Timestamp;

import org.hibernate.annotations.CreationTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;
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
@Table(name = "inspection_items", schema = "Inspection")
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class InspectionItem {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@JsonProperty("inspectionItemId")
	private long inspection_item_id;
	@JsonProperty("inspectionItemCodes")
	@JsonIgnore
	private String inspection_item_codes = "";
	@JsonProperty("description")
	@NotBlank(message = "description is required")
	private String description;
	@JsonProperty("textOCID")
	@JsonIgnore
	private String text_ocid = "";
	@JsonProperty("isActive")
	private String active_flag;
	@JsonProperty("isInputRequired")
	private String input_required_flag = "N";
	@JsonProperty("isImageRequired")
	private String image_required_flag = "N";
	@CreationTimestamp
	@JsonProperty("createDate")
	private Timestamp create_date;
	
	
	public InspectionItem(String inspection_item_codes, String description, String text_ocid, String active_flag, Timestamp create_date) {
		super();
		this.inspection_item_codes = inspection_item_codes;
		this.description = description;
		this.text_ocid = text_ocid;
		this.active_flag = active_flag;
		this.create_date = create_date;
	}
	public InspectionItem() {
		super();
	}
	
}
