package com.jlg.inspection.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class InspectionPlanItemByPlanId {

	private Long inspectionPlanItemId;
	private String description;
	private int sequence;
	private Long inspectionItemId;
}
