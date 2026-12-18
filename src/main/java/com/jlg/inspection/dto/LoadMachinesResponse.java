package com.jlg.inspection.dto;

public class LoadMachinesResponse {
	
	private String loadStatus = "Started";
	private String message = "The machine loading process from Boomi has been started.";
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
	public LoadMachinesResponse() {
		super();
	}
	public LoadMachinesResponse(String loadStatus, String message) {
		super();
		this.loadStatus = loadStatus;
		this.message = message;
	}
	
	
}
