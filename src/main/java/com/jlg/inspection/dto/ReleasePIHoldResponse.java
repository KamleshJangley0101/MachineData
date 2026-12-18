package com.jlg.inspection.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ReleasePIHoldResponse {
	
	private String sessionId;
	private boolean holdReleased;
	private String errorTitle;
	private String errorDescription;
	public ReleasePIHoldResponse(String sessionId, boolean holdReleased, String errorTitle, String errorDescription) {
		super();
		this.sessionId = sessionId;
		this.holdReleased = holdReleased;
		this.errorTitle = errorTitle;
		this.errorDescription = errorDescription;
	}
	public ReleasePIHoldResponse() {
		super();
	}
	
}
