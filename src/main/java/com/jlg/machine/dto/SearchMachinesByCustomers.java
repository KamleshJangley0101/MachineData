package com.jlg.machine.dto;

import java.util.List;

public class SearchMachinesByCustomers {
	private List<String> customerNumbers;
	private boolean unitType = false;
	private boolean returnTime = false;

	private List<String> widgetList;

	public List<String> getCustomerNumbers() {
		return customerNumbers;
	}

	public void setCustomerNumbers(List<String> customerNumbers) {
		this.customerNumbers = customerNumbers;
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

	@Override
	public String toString() {
		return "SearchMachinesByCustomers [customerNumbers=" + customerNumbers + ", unitType=" + unitType
				+ ", returnTime=" + returnTime + ", widgetList=" + widgetList + "]";
	}
	
	

}
