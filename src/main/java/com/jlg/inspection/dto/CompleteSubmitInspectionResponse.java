package com.jlg.inspection.dto;

public class CompleteSubmitInspectionResponse {
	
	private Long inspectionId;
	private String inspectionStatusName;
	
	public Long getInspectionId() {
		return inspectionId;
	}
	public void setInspectionId(Long inspectionId) {
		this.inspectionId = inspectionId;
	}
	
	public CompleteSubmitInspectionResponse() {
		super();
	}
	
	public String getInspectionStatusName() {
		return inspectionStatusName;
	}
	public void setInspectionStatusName(String inspectionStatusName) {
		this.inspectionStatusName = inspectionStatusName;
	}
	public CompleteSubmitInspectionResponse(Long inspectionId, String inspectionStatusName) {
		super();
		this.inspectionId = inspectionId;
		this.inspectionStatusName = inspectionStatusName;
	}
}
