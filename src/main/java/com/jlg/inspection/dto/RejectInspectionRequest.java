package com.jlg.inspection.dto;

import java.util.List;

import lombok.Data;

@Data
public class RejectInspectionRequest {
	
	private Long inspectionId;
	private String username;
	private List<RejectInspectionItemDetail> rejectInspectionItems;

	public RejectInspectionRequest() {
		super();
	}

}
