package com.jlg.inspection.dto;

import java.sql.Timestamp;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InspectionPlanResponse {
	
	private long inspectionPlanId;
	private String inspectionType;
	private String name;
	private String description;
	private String text;
	private String isActive;
	private Timestamp createDate;
	private String createdBy;
	public InspectionPlanResponse(long inspectionPlanId, String inspectionType, String name, String description,
			String text, String isActive, Timestamp createDate, String createdBy) {
		super();
		this.inspectionPlanId = inspectionPlanId;
		this.inspectionType = inspectionType;
		this.name = name;
		this.description = description;
		this.text = text;
		this.isActive = isActive;
		this.createDate = createDate;
		this.createdBy = createdBy;
	}
}
