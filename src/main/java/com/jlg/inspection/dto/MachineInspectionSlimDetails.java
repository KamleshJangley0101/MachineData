package com.jlg.inspection.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
@JsonInclude(Include.NON_EMPTY)
//@JsonPropertyOrder({"inspectionId", "customerAssetNumber", "shipToNumber", "description", "status", "statusId", "sequence", "imageName", "defectCompositeCode", "defect", "comments"})
public class MachineInspectionSlimDetails {
	
	@JsonProperty("serialNumber")
	private String serial_number;
	@JsonProperty("customerAssetNumber")
	private String customer_asset_number;
	@JsonProperty("shipToNumber")
	private String ship_to_number;
	@JsonProperty("location")
	private String department;
	@JsonProperty("customerNumber")
	private String customer_number;
	@JsonProperty("customerName")
	private String customer_name;
	@JsonProperty("configuration")
	private String configuration;
	@JsonProperty("inspectionId")
	private Long inspection_id;
	@JsonProperty("inspectionStatusId")
	private Long inspection_status_id;
	
	public MachineInspectionSlimDetails() {
		super();
	}
}
