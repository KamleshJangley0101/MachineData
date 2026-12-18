package com.jlg.machine.dto;

public class SetAccessRestrictionRequest {
	private String customerNumber;
	private String serialNumber;
	private int accessRestriction;
	
	public String getCustomerNumber() {
		return customerNumber;
	}
	public void setCustomerNumber(String customerNumber) {
		this.customerNumber = customerNumber;
	}
	public String getSerialNumber() {
		return serialNumber;
	}
	public void setSerialNumber(String serialNumber) {
		this.serialNumber = serialNumber;
	}	
	
	
	public int getAccessRestriction() {
		return accessRestriction;
	}
	public void setAccessRestriction(int accessRestriction) {
		this.accessRestriction = accessRestriction;
	}
	public SetAccessRestrictionRequest() {
		super();
	}
	
	
}
