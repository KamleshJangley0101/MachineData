package com.jlg.machine.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
@JsonInclude(Include.NON_EMPTY)
public class Machine {

	private String modelType;
	private String oemName;
	private String serialNumber;
	private String model;
	private String companyName;
	private String equipmentId;
	private List<MachineDetail> machineDetails;
	
	public String getModelType() {
		return modelType;
	}
	public void setModelType(String modelType) {
		this.modelType = modelType;
	}
	public String getOemName() {
		return oemName;
	}
	public void setOemName(String oemName) {
		this.oemName = oemName;
	}
	public String getSerialNumber() {
		return serialNumber;
	}
	public void setSerialNumber(String serialNumber) {
		this.serialNumber = serialNumber;
	}
	public String getModel() {
		return model;
	}
	public void setModel(String model) {
		this.model = model;
	}
	public String getCompanyName() {
		return companyName;
	}
	public void setCompanyName(String companyName) {
		this.companyName = companyName;
	}
	public String getEquipmentId() {
		return equipmentId;
	}
	public void setEquipmentId(String equipmentId) {
		this.equipmentId = equipmentId;
	}
	
	public List<MachineDetail> getMachineDetails() {
		return machineDetails;
	}
	public void setMachineDetails(List<MachineDetail> machineDetails) {
		this.machineDetails = machineDetails;
	}
	public Machine() {
		super();
	}
	
}
