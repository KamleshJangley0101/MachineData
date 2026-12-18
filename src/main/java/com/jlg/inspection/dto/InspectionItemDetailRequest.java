package com.jlg.inspection.dto;

import jakarta.validation.constraints.NotNull;

public class InspectionItemDetailRequest {

	@NotNull(message = "inspectionItemDetailId cannot be null")
	private Long inspectionItemDetailId;
	@NotNull(message = "inspectionItemStatusId cannot be null")
	private Long inspectionItemStatusId; 
	private String defectCompositeCode;
	public Long getInspectionItemDetailId() {
		return inspectionItemDetailId;
	}
	public void setInspectionItemDetailId(Long inspectionItemDetailId) {
		this.inspectionItemDetailId = inspectionItemDetailId;
	}
	public Long getInspectionItemStatusId() {
		return inspectionItemStatusId;
	}
	public void setInspectionItemStatusId(Long inspectionItemStatusId) {
		this.inspectionItemStatusId = inspectionItemStatusId;
	}
	public String getDefectCompositeCode() {
		return defectCompositeCode;
	}
	public void setDefectCompositeCode(String defectCompositeCode) {
		this.defectCompositeCode = defectCompositeCode;
	}
	public InspectionItemDetailRequest() {
		super();
	}
}
