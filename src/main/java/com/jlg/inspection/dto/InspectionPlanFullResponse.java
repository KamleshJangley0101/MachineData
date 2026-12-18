package com.jlg.inspection.dto;

import java.util.ArrayList;
import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InspectionPlanFullResponse {
	
	private InspectionPlanResponse inspectionPlan;
	List<InspectionPlanItemByPlanId> inspectionPlanItems = new ArrayList<>();
	public InspectionPlanFullResponse(InspectionPlanResponse inspectionPlan,
			List<InspectionPlanItemByPlanId> inspectionPlanItems) {
		super();
		this.inspectionPlan = inspectionPlan;
		this.inspectionPlanItems = inspectionPlanItems;
	}
}
