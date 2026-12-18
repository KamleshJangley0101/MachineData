package com.jlg.machine.dto;

public class CMCaptureRequest {
	private String equipmentSerialNumber;
	private String equipmentModel;
	private String cmItemNumber;
	private String cmSerialNumber;
	
	
	
	public String getEquipmentSerialNumber() {
		return equipmentSerialNumber;
	}



	public void setEquipmentSerialNumber(String equipmentSerialNumber) {
		this.equipmentSerialNumber = equipmentSerialNumber;
	}



	public String getEquipmentModel() {
		return equipmentModel;
	}



	public void setEquipmentModel(String equipmentModel) {
		this.equipmentModel = equipmentModel;
	}



	public String getCmItemNumber() {
		return cmItemNumber;
	}



	public void setCmItemNumber(String cmItemNumber) {
		this.cmItemNumber = cmItemNumber;
	}



	public String getCmSerialNumber() {
		return cmSerialNumber;
	}



	public void setCmSerialNumber(String cmSerialNumber) {
		this.cmSerialNumber = cmSerialNumber;
	}



	public CMCaptureRequest() {
		super();
	}
	
	
}
