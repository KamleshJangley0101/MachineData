package com.jlg.inspection.dto;

public class RejectInspectionResponse {
	
	private Long inspectionId;
	private String inspectionStatusName;
	
	public Long getInspectionId() {
		return inspectionId;
	}
	public void setInspectionId(Long inspectionId) {
		this.inspectionId = inspectionId;
	}
	
	public RejectInspectionResponse() {
		super();
	}
	
	public String getInspectionStatusName() {
		return inspectionStatusName;
	}
	public void setInspectionStatusName(String inspectionStatusName) {
		this.inspectionStatusName = inspectionStatusName;
	}
	public RejectInspectionResponse(Long inspectionId, String inspectionStatusName) {
		super();
		this.inspectionId = inspectionId;
		this.inspectionStatusName = inspectionStatusName;
	}
}
