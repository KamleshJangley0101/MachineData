/**
 * 
 */
package com.jlg.machine.dto;

import java.util.Map;

/**
 * @author jhines
 *
 * This object is for updating the machine data.
 */
public class UpdateMachineDataRequest {

	private String customerNumber;
	private String serialNumber;
	private Boolean updateSuccessful;
	private Map<String, Object> machineFieldsMap;
	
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
	public Map<String, Object> getMachineFieldsMap() {
		return machineFieldsMap;
	}
	public void setMachineFieldsMap(Map<String, Object> machineFieldsMap) {
		this.machineFieldsMap = machineFieldsMap;
	}
	
	public Boolean getUpdateSuccessful() {
		return updateSuccessful;
	}
	public void setUpdateSuccessful(Boolean updateSuccessful) {
		this.updateSuccessful = updateSuccessful;
	}
	public UpdateMachineDataRequest(String customerNumber, String serialNumber, Map<String, Object> machineFieldsMap) {
		super();
		this.customerNumber = customerNumber;
		this.serialNumber = serialNumber;
		this.machineFieldsMap = machineFieldsMap;
	}
	public UpdateMachineDataRequest() {
		super();
	}
	
	
}
