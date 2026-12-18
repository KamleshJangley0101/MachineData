package com.jlg.machine.dto;

import java.util.List;

public class GetMachineDetailsRequest {
	private String customerNumber;
	private String serialNumber;
	private boolean unitType = false;
	private boolean returnTime = false;
	private List<String> widgetList;
	private List<String> serialNumbers;
	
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
	public boolean isUnitType() {
		return unitType;
	}
	public void setUnitType(boolean unitType) {
		this.unitType = unitType;
	}
	public boolean isReturnTime() {
		return returnTime;
	}
	public void setReturnTime(boolean returnTime) {
		this.returnTime = returnTime;
	}
	public List<String> getWidgetList() {
		return widgetList;
	}
	public void setWidgetList(List<String> widgetList) {
		this.widgetList = widgetList;
	}
	public GetMachineDetailsRequest() {
		super();
	}
	
	public List<String> getSerialNumbers() {
		return serialNumbers;
	}
	public void setSerialNumbers(List<String> serialNumbers) {
		this.serialNumbers = serialNumbers;
	}
	@Override
	public String toString() {
		return "GetMachineDetailsRequest [customerNumber=" + customerNumber + ", serialNumber=" + serialNumber
				+ ", unitType=" + unitType + ", returnTime=" + returnTime + ", widgetList=" + widgetList
				+ ", serialNumbers=" + serialNumbers + "]";
	}
	
}
