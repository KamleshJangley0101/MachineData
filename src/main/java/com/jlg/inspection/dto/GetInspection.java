package com.jlg.inspection.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class GetInspection {
	
	private long inspectionId;
	private String inspectionStatusName;
	private String serialNumber;
	private String customerAssetNumber;
	private String modelName;
	private String makeName;
	private String shipToNumber;
	private String location;
	private String xaStatus;
	private String customerNumber;
	private String customerName;
	private String inspectorUsername;
	private String configuration;
	private String rejectedDate;
	private String rejectedByUsername;
	private String approvedByUsername;
	private String approvedDate;			
	private String inspectionType;
	private GetInspectionTotals inspectionTotals = new GetInspectionTotals();
	
	public GetInspection() {
		super();
	}
}
