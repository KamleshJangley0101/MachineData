package com.jlg.machine.dto;

public class PDIMachineRequest {
	
	private String serialNumber = "";
	private String location = "";
	public String getSerialNumber() {
		return serialNumber;
	}
	public void setSerialNumber(String serialNumber) {
		this.serialNumber = serialNumber;
	}
	public String getLocation() {
		return location;
	}
	public void setLocation(String location) {
		this.location = location;
	}
	public PDIMachineRequest() {
		super();
	}
	public PDIMachineRequest(String serialNumber, String location) {
		super();
		this.serialNumber = serialNumber;
		this.location = location;
	}
	
		
}
