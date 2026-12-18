package com.jlg.inspection.dto;

import lombok.Data;

@Data
public class CompleteSubmitInspectionRequest {
	private Long inspectionId;
	private String username;
	
	public CompleteSubmitInspectionRequest() {
		super();
	}
	
	

}
