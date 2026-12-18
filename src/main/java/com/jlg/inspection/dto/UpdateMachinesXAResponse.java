package com.jlg.inspection.dto;

public class UpdateMachinesXAResponse {
	
	private String loadStatus = "Started";
	private String message = "The updating of machine status and configurations along with sales change check for all machines has been started.";
	public String getLoadStatus() {
		return loadStatus;
	}
	public void setLoadStatus(String loadStatus) {
		this.loadStatus = loadStatus;
	}
	public String getMessage() {
		return message;
	}
	public void setMessage(String message) {
		this.message = message;
	}
	public UpdateMachinesXAResponse() {
		super();
	}
	public UpdateMachinesXAResponse(String loadStatus, String message) {
		super();
		this.loadStatus = loadStatus;
		this.message = message;
	}
	
	
}
