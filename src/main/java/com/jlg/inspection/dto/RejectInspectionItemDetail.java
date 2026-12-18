package com.jlg.inspection.dto;

import lombok.Data;

@Data
public class RejectInspectionItemDetail {

	private Long inspectionItemDetailId;
	private String comment;
	
	public RejectInspectionItemDetail() {
		super();
	}
}
